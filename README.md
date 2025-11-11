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

### Terraform Version

These are the steps to run the app using Terraform. On top of the Docker and Kubernetes requirements, you will need to have installed the following tools:

1. Terraform - [Installation Guide](https://developer.hashicorp.com/terraform/install)

#### Set up the infrastructure
- Update the `locals.auto.tfvars.json` and `secrets.auto.tfvars.json` files to include your credentials. Example files can be used as a starting point
- Run `terraform init`
- Run `terraform plan -lock=false`
- Run `terraform apply`


Alternatively, by pushing any changes to the repository, the GitLab pipeline will do this process automatically, provisioning any new changes in infrastructure and also deploying the Kubernetes cluster inside of it.

There are 3 different `*config.yaml` for our master0, master and worker nodes in order to configure each node accordingly. 

## Terraform Criteria Met:

1. We have met the criteria. We have used Terrraform in order to deploy Ubuntu-22.04 operating system on the VMs. Currently all the VMs have the same 'flavor', but this can be easily changed by modifying the desired instance type(worker, master, master master(aka master0)).

2. We have met the criteria. The Kubernetes cluster is automatically deployed on the VMs using K3S. This allowed us to write one command in the cloud-init configuration files for each VM type(worker, master, master0) in order to initialize master and worker nodes.

3. We have met the criteria. We have 1 master0 node, 2 master nodes and 4 worker nodes. This setup allows us to have maximum redundancy. Whether a worker node or master node decides to leave this realm, there are other nodes that can take its place.

4. We have met the criteria. We have created a persistent volume for our Kubernetes cluster using Cinder in OpenStack.

5. We have met the criteria. In the master0 node we deploy the application using Helmfile, which automatically deploys all the charts. This is done in the GitLab pipeline.

6. We have met the criteria. We store our terraform state in GitLab. This was easily done by setting the url address of the state file and the lock in the `backend.tf` file. These URLs were taken from GitLab Terraform States page. This allows us to have a common state for all the people working on the project, while providing a way to lock the state if somebody is making changes to it.

7. We have met the criteria. No secrets to be found in the repo. For secret management, we are using the GitLab environment variables where we store all kinds of secrets. From the previous iteration we have changed how the secrets are stored, not needing SealedSecrets no more and creating the `secret.yaml` files for the helm charts in the GitLab pipeline.

8. We have NOT met the criteria.

9. We have met the criteria. Through GitLab CI/CD we automate the deployment of Terraform. Here we also set up the `secret.yaml` files for the helm charts which are going to be set up by the GitLab agent. The pipeline also presents a manual stage that can trigger the Terraform infrastructure to destroy itself.

10. We have met the criteria. Through GitLab agent we automate the deployment of the Kubernetes cluster in the Terraform infrastructure.

