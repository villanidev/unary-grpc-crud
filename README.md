# Unary gRPC CRUD Demo

Java 21 / Spring Boot 3 unary gRPC CRUD example with a small Maven multi-module setup.

## Modules

- `common-proto`: shared protobuf definitions and generated gRPC stubs
- `server`: Spring Boot gRPC server with H2/JPA CRUD and centralized gRPC error handling
- `client`: Spring Boot REST client that calls the gRPC server using unary RPCs and exposes HTTP endpoints

## Requirements

- JDK 21+
- Maven 3.9+

## Build

```bash
mvn clean package
```

## Run

Start the gRPC server (HTTP 8080, gRPC 9090):

```bash
mvn -pl server spring-boot:run
```

Start the REST client (HTTP 8081):

```bash
mvn -pl client spring-boot:run
```

## REST Endpoints (client)

All endpoints are synchronous and internally use unary gRPC calls.

Basic CRUD:

- `POST   /api/users` – create user
- `GET    /api/users/{id}` – get user by id
- `PUT    /api/users/{id}` – update user
- `DELETE /api/users/{id}` – delete user
- `GET    /api/users` – list all users

Pagination and search:

- `GET /api/users/paged?page=0&size=10` – paginated list
- `GET /api/users/search?q=text` – filter by name or email (contains, case-insensitive)

Example create request:

```bash
curl -X POST http://localhost:8081/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","email":"alice@example.com"}'
```

## Error handling

The server uses `@GrpcAdvice` to map domain exceptions to gRPC status codes with trailer metadata (e.g. `USER_NOT_FOUND`, `INVALID_USER`).

The client has a global `@RestControllerAdvice` that converts `StatusRuntimeException` into HTTP responses, roughly:

- `INVALID_ARGUMENT` → `400 Bad Request`
- `NOT_FOUND` → `404 Not Found`
- `DEADLINE_EXCEEDED` → `504 Gateway Timeout`
- others → `5xx` codes

Each error response has a simple JSON body: `{ "code": string, "message": string }`.

## gRPC deadlines

The REST client applies a default deadline to all gRPC calls, so slow or unreachable gRPC calls fail fast with `DEADLINE_EXCEEDED`, which is exposed as HTTP 504.

## Swagger / OpenAPI

Springdoc is enabled in the client. Once the client is running, you can explore and test the HTTP API via Swagger UI:

- `http://localhost:8081/swagger-ui.html`

## Design notes

This project follows KISS, DRY, and YAGNI by keeping the layering minimal (proto → server → client), avoiding unnecessary abstractions, and sharing types only through the generated gRPC stubs.
