# Orchestrator

The orchestrator is python application that is responsible for managing the execution of the code blocks. It consumes messages from RabbitMQ and therefore depends on the RabbitMQ server to be running. This app consumes one message at a time and executes strictly one code block at a time.

The orchestrator is responsible for the following tasks:
- Receive a message from RabbitMQ
- Start a docker container with the code block
- Attach to the container's output stream
    - On every output "frame" received, the orchestrator sends a message to the RabbitMQ server with the content
- When the container finishes executing, close the container and delete it.

The orchestrator is written in Python and uses the `docker` library to interact with the Docker daemon. The `pika` library is used to interact with RabbitMQ. All requirements are listed in the [`requirements.txt`](./requirements.txt) file. The python version used is in [`.pyenvrc`](./.pyenvrc).

In the [messaging](./messaging) directory, there are the files responsible for the communication with RabbitMQ. The [consumer.py](./messaging/consumer/consumer.py) file is responsible for consuming messages from RabbitMQ. The [producer.py](./messaging/producer/producer.py) file is responsible for sending messages to RabbitMQ.

In the [message_handler.py](./message_handler.py) file, there is the logic to handle the messages received from RabbitMQ. This file is responsible for starting the docker container, attaching to the container's output stream, and sending the messages to RabbitMQ.

In the [rabbit_config.pu](./rabbit_config.py) file, there are the configurations to connect to RabbitMQ. Everything is done through environment variables found in the [`.env`](./.env) file.
