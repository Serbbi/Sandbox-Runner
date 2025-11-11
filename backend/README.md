# Backend

This is the backend of the project. It is a Spring Boot application, written in Java, that connects to two data sources.
A MongoDB database and a Redis cache, along with a WebSocket server that it creates to send messages to the frontend.

The backend is responsible for the following tasks:
1. Handle any incoming requests, such as code block, logs, hello
2. Produce messages to RabbitMQ with the code block needed to be executed
3. Consume messages from RabbitMQ with the logs of the executed code blocks
4. Once the message is consumed:
    - Publish the data through WebSockets 
    - Cache the data in Redis
    - Store the data in MongoDB

> The backend exposes a /hello endpoint that returns a simple message, to indicate that the backend is running or ready.

The connection env variables are store in the [`application.properties`](./src/main/resources/application.properties). These vars are needed and are read by the code found in [config package](./src/main/java/nl/rug/cc/config/). But obviously, you can define any environment variable to in the `application.properties` file and read it in the code using the `@Value` annotation, see [RedisConfig.java](./src/main/java/nl/rug/cc/config/RedisConfig.java#L16).

Along the configuration for the data sources, the config package also contains the configuration for the WebSockets and the WebServer. In file [WebConfig.java](./src/main/java/nl/rug/cc/config/WebConfig.java) we define a CORS policy to allow the frontend to connect to the backend. In this case, we allow all origins, methods, and headers. This is not recommended for production, but for development, it is fine.

The [WebSocketConfig.java](./src/main/java/nl/rug/cc/config/WebSocketConfig.java) file contains the configuration for the WebSockets. We define a simple in-memory message broker to handle the messages. This is not recommended for production, but for development, it is fine. We say that the endpoint for the WebSockets is `/ws` and that the frontend can connect to it. So `ws://localhost:8080/ws` is the endpoint for the WebSockets. And that following:

```Java
@Override
public void configureMessageBroker(MessageBrokerRegistry config) {
    config.enableSimpleBroker("/topic");
}
```

We say that the messages are sent to the `/topic` destination. This means that the frontend should subscribe to the `/topic` destination to receive the messages.

In the [controllers package](./src/main/java/nl/rug/cc/controllers/) we have the controllers for the REST API. The controllers are annotated with `@RestController` and the methods with `@GetMapping`, `@PostMapping`, `@PutMapping`, and `@DeleteMapping`. We have :

1. [CodeBlockController.java](./src/main/java/nl/rug/cc/controllers/CodeBlockController.java) that handles the requests for the code blocks.
2. [HelloController.java](./src/main/java/nl/rug/cc/controllers/HelloController.java) that returns a simple message, to indicate that the backend is running or ready.
3. [LogsController.java](./src/main/java/nl/rug/cc/controllers/LogsController.java) that handles the requests for the logs of the executed codeblocks.


In the [dtos package](./src/main/java/nl/rug/cc/dtos/) we have the Data Transfer Objects. These are the objects that are sent to the requester or received from the them.

In the [managers package](./src/main/java/nl/rug/cc/managers/) we have the managers for the data sources. These managers are responsible for any communication in between the backend and the data sources.

In the [messaging package](./src/main/java/nl/rug/cc/messaging/) we have the classes that handle the messaging between the backend and RabbitMQ. We have the [handler](./src/main/java/nl/rug/cc/messaging/MessageHandler.java), the [consumer](./src/main/java/nl/rug/cc/messaging/consumer/) and the [producer](./src/main/java/nl/rug/cc/messaging/producer/).

In the [persistence package](./src/main/java/nl/rug/cc/persistence/) we have the entities and the repositories for the MongoDB database. These are the objects that are stored in the database and the classes that handle the communication with the database, respectively.

In the [services package](./src/main/java/nl/rug/cc/services/) we have the services for the REST API. These services are responsible for the business logic of the application.

Finally, the [Backend.java](./src/main/java/nl/rug/cc/Backend.java) file is the entry point of the application. It contains the `main` method that starts the Spring Boot application.

To be able to add or remove dependencies, you need to modify the [build.gradle](./build.gradle) file. This file contains the dependencies for the project.

[gradlew](./gradlew) is the Gradle wrapper. It is a script that downloads and runs the specified version of Gradle. It is used to build the project without having to install Gradle.

[gradlew.bat](./gradlew.bat) is the Windows version of the Gradle wrapper.

[settings.gradle](./settings.gradle) is the settings file for the Gradle build. It is used to define the modules of the project.

[.gitignore](./.gitignore) is the file that contains the files and directories that are ignored by Git.