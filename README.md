# COMP301 – gRPC Product Service

**Student:** Gurkan Kerim Sezer

**Student Number:** 20232905061

## Technology baseline

- Java 21
- Maven 3.9.x (or a compatible later Maven 3.x release)
- gRPC Java `1.86.0`
- Protocol Buffers Java / `protoc` `3.25.9`
- `protobuf-maven-plugin` `0.6.1`
- `os-maven-plugin` `1.7.1`

The gRPC and Protobuf versions are pinned in `pom.xml` so all students build against the same dependency set. The gRPC version and Maven code-generation configuration follow the gRPC Java project's published Maven example. See the official references linked below.

## Before you start

1. Install a JDK 21 distribution.
2. Install Maven 3.9.x and check `java -version` and `mvn -version`.
3. Open this directory as a Maven project in IntelliJ IDEA or another Java IDE.
4. Read the assignment handout.

## Implementation order

1. Complete `src/main/proto/product.proto`.
   - Declare `syntax = "proto3"`.
   - Choose the protobuf package and Java package options. Use `com.example.product` as the Java package so the provided source skeletons match.
   - Enable separate Java files for generated messages.
   - Define `Product`, `ProductRequest`, `ProductListRequest` and `ProductListResponse`.
   - Define `ProductService` with `GetProduct`, `GetAvailableProducts` and server-streaming `StreamProducts`.
   - Choose appropriate field types and unique field numbers based on the handout.
2. Implement `ProductRepository`.
3. Update `ProductServiceImpl` to extend the generated service base class and implement all RPC methods.
4. Implement `ProductServer` on port `9090`.
5. Implement `ProductClient` and test all required calls.
6. Complete serialization and schema-evolution tasks from the handout.

## Build and generate Java sources

After completing the `.proto` contract, run:

```bash
mvn clean compile
```

The Maven lifecycle runs the Protobuf compiler and gRPC Java code generator. Generated files are placed under `target/generated-sources/`; do not edit or commit them. If you change the `.proto` contract, rerun `mvn clean compile`.

## Run the application

Open two terminals in the project root. After implementing the main classes:

**Terminal 1 – server**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

**Terminal 2 – client**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

The client should connect to `localhost:9090`. If you change the host or port, update both the code and this README.

## Serialization output (Task 5.1)

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.SerializationDemo"
```

```
Serialized ProductRequest(productId=150): 08 96 01
Byte count: 3
Decoded productId: 150
Round trip OK: true
```

## Incomplete features

None.

## Useful Maven commands

```bash
mvn clean                 # Remove generated/compiled build output
mvn generate-sources      # Generate Protobuf and gRPC sources
mvn clean compile         # Generate sources and compile the application
mvn package               # Build the project JAR
```

## Notes
- No database, Spring Boot or Docker is required for this laboratory.
- Do not edit generated Java source files manually.

## Official technical references

- [gRPC Java – official repository and Maven code-generation example](https://github.com/grpc/grpc-java)
- [gRPC Java – generated code guide](https://grpc.io/docs/languages/java/generated-code/)
- [Protocol Buffers – proto3 language guide](https://protobuf.dev/programming-guides/proto3/)