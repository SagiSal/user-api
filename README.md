# User API

A simple Spring Boot CRUD demo for user management.

## Overview

This project exposes a REST API for creating, reading, updating, and deleting users.
It uses Spring Boot, Spring Data JPA, validation, and an in-memory H2 database.

## Features

- Create user with unique email
- Get user by ID
- Update user
- Delete user
- Paginated user list
- Global exception handling with structured error responses
- Validation for request payloads

## Technologies

- Java 21
- Spring Boot 4.0.5
- Spring Web
- Spring Data JPA
- Spring Validation
- H2 in-memory database
- JUnit 5 + Mockito for tests
- Lombok for boilerplate reduction

## Running locally

```bash
./mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

## API Endpoints

- `POST /api/users` - create a user
- `GET /api/users/{id}` - get user by ID
- `PUT /api/users/{id}` - update user
- `DELETE /api/users/{id}` - delete user
- `GET /api/users` - list users with pagination

## Example requests

Create a user:

```json
{
  "name": "John Doe",
  "email": "john@example.com"
}
```

## H2 Console

Access the database console at:

```
http://localhost:8080/h2-console
```

JDBC URL: `jdbc:h2:mem:usersdb`

## Swagger UI

Add Swagger support by including SpringDoc in the project. After startup, open:

```
http://localhost:8080/swagger-ui/index.html
```

The OpenAPI JSON is available at:

```
http://localhost:8080/v3/api-docs
```

## Tests

Run all tests with:

```bash
./mvnw.cmd test
```

## Notes

- This demo uses `spring.jpa.hibernate.ddl-auto=update` to automatically create the schema.
- The project is intended for learning and demonstration purposes.
