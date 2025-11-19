Testcontainers Demo with Spring Boot and RabbitMQ

Overview
- This project is a minimal Spring Boot application demonstrating how to:
  - Produce messages to RabbitMQ from a REST endpoint.
  - Run RabbitMQ locally via Docker Compose for manual testing.
  - Run integration tests using Testcontainers so tests are fully isolated and do not depend on local services.

What’s inside
- REST endpoint: POST /api/messages accepts a JSON body and publishes to a RabbitMQ topic exchange.
- RabbitMQ topology:
  - Exchange: demo.topic (type: topic)
  - Queue: demo.queue
  - Binding: routing pattern demo.#
- Integration test: Spins up a RabbitMQ container using Testcontainers and verifies message routing end-to-end.

Prerequisites
- Java 17+
- Maven 3.9+ (or use the included mvnw/mvnw.cmd wrapper)
- Docker Desktop (for Docker Compose and Testcontainers)

Run RabbitMQ locally (for manual testing)
1) From the project root, start RabbitMQ via Docker Compose:
   - Terminal: docker compose up -d
2) Management UI (optional): http://localhost:15672
   - Username: appuser
   - Password: apppass

Application configuration
- src/main/resources/application.yml contains the default RabbitMQ connection details matching the compose file:
  - Host: localhost
  - Port: 5672
  - Username: appuser
  - Password: apppass

Run the Spring Boot app
- Using Maven Wrapper (Windows): .\mvnw.cmd spring-boot:run
- Using Maven Wrapper (macOS/Linux): ./mvnw spring-boot:run

Use the API
- Endpoint: POST http://localhost:8080/api/messages
- Body (JSON):
  {
    "routingKey": "demo.test",
    "payload": "hello-topic"
  }
- Example with curl:
  curl -X POST http://localhost:8080/api/messages \
       -H "Content-Type: application/json" \
       -d '{"routingKey":"demo.test","payload":"hello-topic"}'

How it works
- The controller accepts the request and uses RabbitTemplate to publish to the exchange demo.topic.
- Messages with routing keys matching demo.# are routed to the queue demo.queue.
- You can observe the queue and messages via the RabbitMQ Management UI at http://localhost:15672.

Run tests (uses Testcontainers)
- The integration test starts its own RabbitMQ container; you do NOT need docker-compose for tests.
- Run all tests:
  - Windows: .\mvnw.cmd test
  - macOS/Linux: ./mvnw test

Useful links
- Spring Boot Reference Documentation: https://docs.spring.io/spring-boot/docs/current/reference/html/
- Testcontainers Documentation: https://testcontainers.com/
- Testcontainers Java (RabbitMQ module): https://java.testcontainers.org/modules/rabbitmq/
- RabbitMQ (official): https://www.rabbitmq.com/

Notes
- The application.yml enables using docker-compose for local development but tests override properties dynamically through Testcontainers, ensuring consistent CI behavior.
