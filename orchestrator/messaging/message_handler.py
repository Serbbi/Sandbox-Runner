import docker
import logging
import time
import threading
import sys
import os
import signal
from .consumer import NewCodeBlockMessage, MessageConsumer
from .producer import MessageProducer, LogMessage, MetaData
from .rabbit_config import RabbitConfig

logger = logging.getLogger(__name__)


def get_current_time():
    # do time.time() * 1000 and get rid of the decimal point
    return int(time.time() * 1000)

class MessageService:
    def __init__(self, docker_client: docker.DockerClient, message_producer: MessageProducer):
        self.docker_client = docker_client
        self.message_producer = message_producer
        # read from env
        self.timeout = int(os.getenv("TIMEOUT", 600))
        signal.signal(signal.SIGTERM, self.sigterm_handler)
        signal.signal(signal.SIGINT, self.sigterm_handler)
        signal.signal(signal.SIGQUIT, self.sigterm_handler)
    

    def send_update_message(self, message, content, start_time, status, exit_code):
        metadata = MetaData(
            id=message.id,
            code=message.code,
            start=start_time,
            end=get_current_time(),
            duration=int(get_current_time() - start_time),
            status=status,
            exitCode=exit_code
        )
        log_message = LogMessage(id=message.id, content=content, metadata=metadata)
        self.message_producer.send_message(log_message)

    def _run_code_in_container(self, container, code, message, start_time, ch, delivery_tag):
        try:
            # Execute the code inside the container
            exec_id = self.docker_client.api.exec_create(
                container.id, cmd=['bash', '-c', code],
                stdout=True, stderr=True
            )['Id']

            logger.debug(f"Executing the code sent in the container: {exec_id}")

            # Start execution and handle output in real-time
            exec_start = self.docker_client.api.exec_start(exec_id, stream=True)
            
            self.send_update_message(message, '', start_time, "RUNNING", None)
            logger.info("Should have sent the running message")

            for output in exec_start:
                part_output = output.decode('utf-8')
                self.send_update_message(message, output, start_time, "RUNNING", None)
                
            # Inspect the exec instance to get the exit code
            exec_inspect = self.docker_client.api.exec_inspect(exec_id)
            exit_code = exec_inspect['ExitCode']

            logger.debug(f"Execution completed with exit code: {exit_code}")
            self.send_update_message(message, '', start_time, "SUCCESS" if exit_code == 0 else "FAILURE", exit_code)
            ch.basic_ack(delivery_tag=delivery_tag)
        except Exception as e:
            logger.error(f"Error executing code in container: {e}")
        finally:
            # Ensure the container is stopped and removed
            container.stop()
            container.remove()
            logger.info("Container stopped and removed successfully.")


    def sigterm_handler(self, _signo, _stack_frame):
        # Handle the SIGTERM signal by killing the container
        logger.info("Received SIGTERM signal. Killing the container.")
        self.container.kill()
        logger.info("Container killed and removed successfully.")
        sys.exit(0)

    def handle_in_docker(self, message: NewCodeBlockMessage, ch, delivery_tag):
        container = None

        logger.debug(f"Handling message in docker: {message.id}, {message.code}")

        # Pull the Ubuntu 22.04 image
        logger.debug("Pulling the container image")
        self.docker_client.images.pull('ubuntu:22.04')

        # Create a container from the Ubuntu 22.04 image
        self.container = self.docker_client.containers.create('ubuntu:22.04', tty=True)
        # Start the container
        self.container.start()
        logger.debug(f"Started container. Job ID: {message.id}, Container ID: {self.container.id}")
        
        # If message code does not start with #!/bin/bash add it
        code = message.code
        if not message.code.startswith("#!/bin/bash"):
            code = "#!/bin/bash\n" + code

        # Start time
        start_time = get_current_time()

        # Run the code in a separate thread
        self.exec_thread = threading.Thread(target=self._run_code_in_container, args=(self.container, code, message, start_time, ch, delivery_tag))
        self.exec_thread.start()

        # Wait for the thread to finish or timeout after 10 minutes (600 seconds)
        self.exec_thread.join(timeout=self.timeout)

        if self.exec_thread.is_alive():
            logger.warning(f"Execution exceeded timeout. Killing container {self.container.id}")
            self.container.kill()  # Force kill the container if it's still running
            self.send_update_message(message, '', start_time, "TIMEOUT", -1)
            logger.info("Container killed and removed due to timeout.")
            ch.basic_ack(delivery_tag=delivery_tag)

    def handle(self, message: NewCodeBlockMessage, ch, delivery_tag):
        logger.info(f"Handling message: {message}")
        self.handle_in_docker(message, ch, delivery_tag)

def setup_docker_client():
    logger.info("Successfully connected to the docker client")
    return docker.from_env()

def start_handling_messages():
    docker_client = setup_docker_client()
    config = RabbitConfig()

    message_producer = MessageProducer(config)
    logger.info("Successfully done the message producer")

    message_service = MessageService(docker_client, message_producer)
    logger.info("Successfully done the message service")

    message_consumer = MessageConsumer(config, message_service)
    logger.info("Successfully done the message consumer, starting to consume messages")
    message_consumer.start_consuming()
