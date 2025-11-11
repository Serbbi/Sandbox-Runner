# Sandbox Runner

This readme will describe the details of the Sandbox Runner system: the architecture and all components, the implementation details, the infrastructure and its details, and, of course, how to run it yourself.

> A sandbox is a fancy term for a container. The Sandbox Runner system is a system that allows users to run code in a container and see the output of the code in real-time.


## Architecture

The Sandbox Runner system is composed of six main components:

1. Backend
2. Frontend
3. Orchestrator
4. RabbitMQ
5. MongoDB
6. Redis

### Backend

The backend is a REST API that is responsible for all CRUD operations related to the system, and hosts a Websocket server. It publishes messages to the RabbitMQ once a new request is in to create a new sandbox. It also listens to the RabbitMQ for any messages coming in from the Orchestrator to update the logs of the sandbox.
Once a new LogMessage is received, the backend does three things:

1. Publish the message to the Websocket server to update the frontend.
2. Update the logs cache in Redis.
3. Update the logs in MongoDB.

### Frontend

The frontend is a React application that is responsible for:

1. Taking the user input and sending it to the backend.
2. Displaying the logs of the sandbox in real-time.
3. Displaying all the sandboxes that are currently running or have run in the past.

The update of the logs in real time is done using WebSockets. The frontend connects to the Websocket server in the backend and listens for any new messages, there are two types of messages that the frontend can receive:

1. A new sandbox has been created.
2. A new log message has been received.

The frontend subscribes to the logs of the sandbox that the user is currently viewing, and unsubscribes when the user changes the sandbox. And it subscribes to the list of all sandboxes that are currently running or have run in the past.

### Orchestrator

The orchestrator is a Python application that listens to the RabbitMQ for any new messages coming in. Once a new message is received, the orchestrator creates a new Docker container with the user input and starts the container. It then listens to the logs of the container and sends the logs to the backend.
The orchestrator was written in Python because it is easier to interact with Docker using the Docker SDK for Python. Having our code decoupled the way it is, allows us to use any language we want for any component, as long as it can interact with the other components.

> Note that the orchestrator can do this once at a time, so if there are multiple requests coming in at the same time, the orchestrator can't handle them all at once. And that is why the RabbitMQ is used, to queue the requests. And this is a reason to scale the orchestrator in the future :wink: :wink:.

### RabbitMQ

The RabbitMQ is used as a message broker between the backend and the orchestrator. The backend publishes a message to the RabbitMQ once a new request is in to create a new sandbox. The orchestrator listens to the RabbitMQ for any new messages coming in to create a new sandbox.

Then the orchestrator publishes a message to the RabbitMQ once a new log message is received. The backend listens to the RabbitMQ for any new messages coming in to update the logs of the sandbox. This is done through having two queues in the RabbitMQ, one for the requests and one for the logs.

> Note: The orchestrator acknowledges a message once they are executed and finished successfully. Otherwise, the message will be requeued and executed again.

### MongoDB

The MongoDB is used to store the logs of the sandboxes. The backend updates the logs of the sandbox in MongoDB once a new log message is received. The frontend fetches the logs of the sandbox from MongoDB to display them to the user. Unless the logs are already in the cache in Redis, then the backend servers the logs from Redis.

### Redis

The Redis is used to cache the logs of the sandboxes. The backend updates the logs of the sandbox in Redis once a new log message is received. The frontend fetches the logs of the sandbox from Redis to display them to the user. The reason for using Redis is to have a faster access to the logs, as Redis is an in-memory data store.


## Design Diagram

The design diagram of the Sandbox Runner system is as follows:

![Design Diagram](./images/design-diagram.png)

## How To Run The Application

For this barebones version, only the some components are running in Docker to save you the trouble of installing three database systems on your machine. The app, as is, will probably run on both Windows and Linux, but it is recommend to run in Linux or WSL. To get the app up-and-running, you will need to have installed the following tools:

1. Git - [Installation Guide](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git)
2. Docker - [Installation Guide](https://docs.docker.com/get-docker/)
3. Docker Compose - [Installation Guide](https://docs.docker.com/compose/install/)
4. Node Version Manager (nvm) - [Installation Guide](https://github.com/nvm-sh/nvm) (install version 20.16.0)
5. Java 17 - [Installation Guide](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) (can also be installed using your IntelliJ IDEA)
6. Python 3.12.4 - [Installation Guide](https://www.python.org/downloads/) (consider using a virtual environment)
7. IntelliJ IDEA - [Installation Guide](https://www.jetbrains.com/idea/download/) (optional, but recommended)


### Steps

1. Clone the repository:

>  You should ideally use SSH to clone the repository, but HTTPS is also fine.

2. Change directory to the root of the project:

3. Start MongoDB, Redis, RabbitMQ, frontend, backend and orchestrator:

```bash
docker compose up -d
```

The `-d` flag is used to run the containers in the background. This should download the images and start the containers.

The backend should now be running on `http://<ip_address>:8080` in production and `http://<ip_address>:3009` in development. The port is configurable in the [`.env`](.env).
(this is where all of your env variables should be stored)

The frontend should now be running on `http://<ip_address>`.

The `<ip_address>` should be changed to your private? ip address. 


#### Run in production

In your [`.env`](.env), specify the **TARGET** to `production`, the **REACT_APP_BACKEND_URL** to `<ip_address>/api` and the **BACKEND_PORT** to `8080`.

#### Run in development

In your [`.env`](.env), specify the **TARGET** to `development`, the **REACT_APP_BACKEND_URL** to `<ip_address>:3009` and the **BACKEND_PORT** to `3009`.

## Docker Criteria Met:

1. We have met the criteria. We ensured that after cloning the repository and setting up the .env file, running docker compose up -d successfully started all services, including dependencies, while docker compose down terminated them without removing data. Additionally, docker compose down -v removed the database data as expected.

2. We have met the criteria. Each component of the application (frontend, backend, orchestrator) has its own dedicated Dockerfile, with unnecessary files excluded through .dockerignore. We used multi-stage builds where appropriate, optimized the order of operations to reduce build time, and ensured that compilation happens during the image build, leading to faster startup times without further compilation needed at runtime.

3. We have met the criteria.We created a .env template file and ensured that all configurable settings such as server addresses, ports, and passwords are defined in this file. These environment variables are not hardcoded in the Dockerfiles but instead passed as runtime settings, adhering to best practices. The .env file is not included in version control to protect sensitive information.

4. We have met the criteria. All services communicate over our ***internal*** Docker network, allowing seamless inter-service communication without exposing ports unnecessarily. This ensures security and keeps the internal architecture clean. The services were tested to confirm they can reach each other via their service names within the network.

5. We have met the criteria. We ensured that any database-related data is persisted in Docker volumes. These volumes are automatically reused when running docker compose up, and testing confirmed that the database state is retained between container restarts. We also verified that running docker compose down -v removes both containers and database data as expected. 

6. We have met the criteria. We set up a GitLab CI/CD pipeline that automatically builds the Docker images and pushes them to the GitLab container registry. Each push to the repository triggers the pipeline, ensuring the latest code is always available as Docker images. This can be found in our  [.gitlab-ci.yml](./.gitlab-ci.yml) file.

7. We have met the criteria. In addition to building images, the GitLab pipeline also includes automated dependency and vulnerability scanning. The results of these scans are integrated into the GitLab Merge Request (MR) view, providing developers with insights into potential security issues. This can be found in our  [.gitlab-ci.yml](./.gitlab-ci.yml) file.
 
8. We have met the criteria. We created a flexible Docker setup that supports both development and production modes. In development, we avoided image rebuilds for code changes by mounting the source code directly into the containers, enabling fast iteration. In production, we optimized the setup by excluding debugging artifacts and other non-essential files from the final image, ensuring a lean and secure deployment. 

9. We have (partially) met the criteria. We reviewed the existing health checks and partially implemented them in docker-compose.yaml, specifically for orchestrator, to allow Docker to inspect the health of the services. The health checks ping specific endpoints to verify that services are running as expected, but we are still in the process of fully integrating and testing them for Kubernetes readiness.