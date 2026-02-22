# Devices API
RESTful API for managing devices with Spring Boot 3.3, Hibernate, PostgreSQL, and JWT authentication.

## Features

- CRUD operations for devices
- Business rules:
    - Creation time is immutable
    - Name and brand cannot be updated when device is `IN_USE`
    - Devices in `IN_USE` state cannot be deleted
- JWT-based authentication
- Swagger UI / OpenAPI documentation
- Actuator health & metrics endpoints
- Containerized with Docker & Docker Compose

## Tech Stack

- Java 21
- Spring Boot 3.3.4
- Spring Data JPA + Hibernate
- PostgreSQL (via Docker)
- Gradle (build tool)
- JWT (jwt)
- Springdoc OpenAPI (Swagger UI)
- H2 (for tests)

## Requirements

- Java 21+
- Gradle 8+
- Docker & Docker Compose
- Git

## Setup & Running Locally
### 1. Build the project

```bash
./gradlew clean build
```

### 3. Run with Docker Compose (recommended – includes PostgreSQL)

```bash
docker compose up --build -d
```

- App available at: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Actuator health: http://localhost:8080/actuator/health

Stop everything:

```bash
docker compose down
```

### 4. Run locally without Docker (requires PostgreSQL running locally)

Start PostgreSQL (e.g. via Docker single container):

```bash
docker run -d --name local-postgres \
  -e POSTGRES_DB=devices_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  postgres:16-alpine
```

Then run the app:

```bash
./gradlew bootRun
```

Or from IDE: run `DevicesApplication` main class.

### 5. Authentication (JWT)

1. Obtain token:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"adminpass"}'
```

→ Response: JWT token (e.g. `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`)

2. Use token in requests:

```bash
TOKEN="paste-your-token-here"

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/devices
```

## Endpoints

| Method | Path                        | Description                        | Auth required |
|--------|-----------------------------|------------------------------------|---------------|
| POST   | `/api/auth/login`           | Obtain JWT token                   | No            |
| POST   | `/api/devices`              | Create device                      | Yes           |
| PUT    | `/api/devices/{id}`         | Update device (partial/full)       | Yes           |
| GET    | `/api/devices/{id}`         | Get single device                  | Yes           |
| GET    | `/api/devices/brand/{brand}`| Get by brand                       | Yes           |
| GET    | `/api/devices/state/{state}`| Get by state (AVAILABLE/IN_USE/INACTIVE) | Yes     |
| DELETE | `/api/devices/{id}`         | Delete device                      | Yes           |

## Swagger UI
http://localhost:8080/swagger-ui.html

- Authorize with Bearer token obtained from `/api/auth/login`

## Running Tests
```bash
./gradlew test
```
- Uses H2 in-memory database

## Future Improvements

- Add refresh tokens
- Implement role-based access control
- Pagination & filtering
- Rate limiting
- Caching provider
- Audit logging & soft deletes
- CI/CD with GitHub Actions

## Known Limitations

- Single hardcoded user (`admin`)
- No refresh token support yet
- Basic error responses (ProblemDetail used)
- Tests use H2 (not real PostgreSQL) – consider Testcontainers for full integration