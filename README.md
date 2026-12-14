# Recruiting Service

This Spring Boot service manages the recruiting workflow in Recruiter App. It runs on port `8083` by default.

## What it does

- Manages vacancies, job applications, categories, and reports.
- Exposes REST endpoints under `/api/v1/vacancies`, `/api/v1/applications`, `/api/v1/categories`, and `/api/v1/report-system`.
- Publishes notification and chat-creation events through Kafka using an outbox worker.
- Receives chat-creation results and updates the application as part of the chat-creation saga.

## Dependencies

Java 21, PostgreSQL, Kafka, Schema Registry, Keycloak, and Consul. The service calls the user and CV services and uses the `recruiter-event-contract` Maven library for Kafka events. Install that library locally before building this service if it is not available from a Maven repository.

## Run locally

Start the required infrastructure and dependent services, then run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

For macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

Shared settings and topic names are in [application.yml](src/main/resources/application.yml). Connection settings are in [application-local.yml](src/main/resources/application-local.yml); [application-dev.yml](src/main/resources/application-dev.yml) uses environment variables for deployment.
