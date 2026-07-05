# Task Manager Backend

Java Spring Boot backend для управления задачами с JWT authentication, PostgreSQL, Spring Data JPA и Kafka audit log.

## Возможности

- Регистрация и логин пользователей.
- JWT authentication.
- CRUD для задач текущего пользователя.
- Статусы задач: `TO_DO`, `DOING`, `DONE`.
- Kafka events в topic `task-events`.
- Kafka consumer сохраняет audit logs в PostgreSQL.
- Пользователь видит и изменяет только свои задачи.

## Запуск PostgreSQL и Kafka

```bash
docker compose up -d
```

Docker Compose поднимает:

- PostgreSQL: `localhost:5432`
- Kafka: `localhost:9092`

База по умолчанию:

```text
database: task_manager
username: postgres
password: postgres
```

## Запуск приложения

Нужен JDK 17.

```bash
./mvnw spring-boot:run
```

На Windows:

```bash
mvnw.cmd spring-boot:run
```

Приложение стартует на `http://localhost:8080`.

## Auth endpoints

### Register

`POST /api/auth/register`

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

Ответ:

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

Для защищенных endpoints передавай JWT:

```http
Authorization: Bearer jwt-token
```

## Task endpoints

### Получить все задачи текущего пользователя

`GET /api/tasks`

### Получить задачи по статусу

`GET /api/tasks?status=TO_DO`

Доступные статусы:

- `TO_DO`
- `DOING`
- `DONE`

### Создать задачу

`POST /api/tasks`

```json
{
  "title": "Prepare release",
  "description": "Check tests and publish build"
}
```

Новая задача создается со статусом `TO_DO`.

### Обновить задачу

`PUT /api/tasks/{id}`

```json
{
  "title": "Prepare release",
  "description": "Run tests, build image and publish",
  "status": "DOING"
}
```

### Изменить только статус

`PATCH /api/tasks/{id}/status`

```json
{
  "status": "DONE"
}
```

### Удалить задачу

`DELETE /api/tasks/{id}`

## Audit logs

`GET /api/audit-logs`

Возвращает audit logs текущего пользователя. Логи создаются Kafka consumer после событий:

- `TASK_CREATED`
- `TASK_UPDATED`
- `TASK_STATUS_CHANGED`
- `TASK_DELETED`
- `TASK_COMPLETED`

Проверка Kafka через audit logs:

1. Запусти `docker compose up -d`.
2. Запусти Spring Boot приложение.
3. Зарегистрируйся или войди.
4. Создай задачу через `POST /api/tasks`.
5. Измени статус через `PATCH /api/tasks/{id}/status`.
6. Вызови `GET /api/audit-logs`.

Пример audit message:

```text
Task 5 moved from TO_DO to DOING by user@example.com
```

## Конфигурация

Основные настройки находятся в `src/main/resources/application.yml`.

Можно переопределить через переменные окружения:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`
