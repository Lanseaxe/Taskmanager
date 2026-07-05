# Task Manager Backend

Spring Boot backend for task management with JWT authentication, PostgreSQL, Spring Data JPA, Kafka events, and audit logs.

## Features

- User registration and login.
- JWT authentication.
- CRUD operations for the current user's tasks.
- Task statuses: `TO_DO`, `DOING`, `DONE`.
- Kafka events in the `task-events` topic.
- Kafka consumer that stores audit logs in PostgreSQL.
- Users can view and modify only their own tasks.

## Tech Stack

- Java 17
- Spring Boot 4.1
- Spring Security
- Spring Data JPA
- PostgreSQL
- Apache Kafka
- Docker Compose
- Maven Wrapper

## Run Infrastructure

Start PostgreSQL and Kafka:

```bash
docker compose up -d
```

Docker Compose starts:

- PostgreSQL: `localhost:5432`
- Kafka: `localhost:9092`

Default local database settings:

```text
database: task_manager
username: postgres
password: postgres
```

You can override local values with a `.env` file. Use `.env.example` as a template.

## Run Application

JDK 17 is required.

On Windows:

```bash
mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

## Run Tests

```bash
mvnw.cmd test
```

On Linux/macOS:

```bash
./mvnw test
```

## Auth API

### Register

`POST /api/auth/register`

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

Response:

```json
{
  "token": "jwt-token",
  "tokenType": "Bearer"
}
```

### Login

`POST /api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

Protected endpoints require:

```http
Authorization: Bearer jwt-token
```

## Task API

### Get Current User Tasks

`GET /api/tasks`

### Get Tasks By Status

`GET /api/tasks?status=TO_DO`

Available statuses:

- `TO_DO`
- `DOING`
- `DONE`

### Create Task

`POST /api/tasks`

```json
{
  "title": "Prepare release",
  "description": "Check tests and publish build"
}
```

New tasks are created with status `TO_DO`.

### Update Task

`PUT /api/tasks/{id}`

```json
{
  "title": "Prepare release",
  "description": "Run tests, build image and publish",
  "status": "DOING"
}
```

### Update Task Status

`PATCH /api/tasks/{id}/status`

```json
{
  "status": "DONE"
}
```

### Delete Task

`DELETE /api/tasks/{id}`

## Audit Logs

`GET /api/audit-logs`

Returns audit logs for the current user. Logs are created by the Kafka consumer after task events:

- `TASK_CREATED`
- `TASK_UPDATED`
- `TASK_STATUS_CHANGED`
- `TASK_DELETED`
- `TASK_COMPLETED`

Example audit message:

```text
Task 5 moved from TO_DO to DOING by user@example.com
```

## Configuration

Main configuration is in `src/main/resources/application.yml`.

Environment variables:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`

## Local Verification

The project has been verified with:

```bash
docker compose up -d
mvnw.cmd test
```

The main HTTP flow was also smoke-tested against real PostgreSQL and Kafka: register, login, create task, update task, change status, read audit logs, and delete task.
