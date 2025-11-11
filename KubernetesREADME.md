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

### Docker Version

These are the steps to run the app using Docker. The app, as is, will probably run on both Windows and Linux, but it is recommend to run in Linux or WSL. To get the app up-and-running, you will need to have installed the following tools:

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


### Kubernetes Version

These are the steps to run the app using Kubernetes. On top of the Docker requirements, you will need to have installed the following tools:

1. Kubernetes - [Installation Guide](https://kubernetes.io/docs/setup/)

2. Helm - [Installation Guide](https://helm.sh/docs/intro/quickstart/)

3. Helmfile - [Github Page](https://github.com/helmfile/helmfile)

4. Sealed Secrets - [Github Page](https://github.com/bitnami-labs/sealed-secrets)

#### Run the cluster

Go in the **kubernetes** folder and run the script `start.sh`.
```bash
 ./start.sh
```
This script is going to firstly create secrets for the Mongo and RabbitMQ bitnami charts. Then it is going to run `helmfile apply` which is going to install all the helm charts.


## Kubernetes Criteria Met:

1. We have met the criteria. The app can be deployed and does also ran successfully on the Kubernetes cluster.

2. We have met the criteria. We created appropiate Deployments to create a desired state for each component in the app. We have also used Secrets in order to store all the sensitive data in a safe manner in the cluster.

3. We have met the criteria. We have used Services in order to provide a way of communication between the different pods in the cluster. We have also used Ingress in order to open a portal from the cluster to the outside world in order to make the app accesible from the browser(both for frontend and backend).

4. We have met the criteria. We have organized every component of our application into a separate Helm chart. We have created custom Helm charts for the Frontend, Backend and Orchestrator and used pre-existing Helm charts for the RabbitMQ, Redis and MongoDB. We have also made use of Helm templating in order to keep the project as scalable as possible.

5. We have met the criteria. We actually use a Helmfile for this, more details in criteria No. 8.

6. We have met the criteria. All the aplication components and dependencies run in Kubernetes.

7. We have met the criteria. For hiding the secrets we use Sealed Secrets which encrypts the secrets of helm chart. This way we can leave them in our repository as they are safe. Sealed secrets does the decrypting before running the deployments on its own without needing our input.

8. We have met the criteria. In order to deploy all the Helm charts to the cluster from one command we use the Helmfile. 

9. We have met the criteria. We just added the run configuration in `.gitlab-ci.yaml` as well as installed the gitlab agent to make sure it has access and can depoly our project locally. We wanted to push this further and see the dashboard in the Gitlab UI, however we don't have that level of access within the organization (We need to be at least Developers which is what we are doing for free ???)

10. We have NOT met the criteria.

11. We have NOT met the criteria. Mo failed us.

12. We have NOT met the criteria. 

