# Lendly: Backend API

Spring Boot REST API for the Lendly library management system: JWT authentication, loans and reviews, member to admin messaging, and admin tools. Live behind CloudFront at https://d1xkx3ojykrl9.cloudfront.net/api.

Frontend: [library-app-frontend](https://github.com/mmj05/library-app-frontend). See the [top-level README](https://github.com/mmj05/library-app) for the full architecture.

> **Payments are simulated.** `payment-complete` clears a member's fees without charging anything, and no payment provider is integrated.

## Tech

Java 17, Spring Boot 3.3, Spring Security (JWT, BCrypt), Spring Data JPA, PostgreSQL 16, Flyway, Lombok, Maven. Tests use JUnit 5, Mockito, MockMvc and Testcontainers.

## Run locally

Prerequisites: JDK 17+ (tested on 21), Docker.

```bash
docker run -d --name lendly-pg -p 5432:5432 \
  -e POSTGRES_DB=library_db -e POSTGRES_USER=library -e POSTGRES_PASSWORD=localpass \
  postgres:16-alpine

export DB_URL=jdbc:postgresql://localhost:5432/library_db
export DB_USERNAME=library
export DB_PASSWORD=localpass
export JWT_SECRET=local-dev-secret-at-least-32-bytes-long-123456
export SEED_ADMIN_EMAIL=admin@test.com
export SEED_ADMIN_PASSWORD=AdminPass123!
export SEED_DEMO_USER_EMAIL=user@test.com
export SEED_DEMO_USER_PASSWORD=UserPass123!

./mvnw spring-boot:run
```

Flyway creates the schema and loads the sample books on startup. Hibernate only validates the schema (`ddl-auto=validate`).

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection | required |
| `JWT_SECRET` | JWT signing key, at least 32 bytes | required |
| `JWT_EXPIRATION` | Token lifetime in ms | `86400000` |
| `SERVER_PORT` | HTTP port | `8080` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins | `http://localhost:3000` |
| `SEED_ADMIN_EMAIL`, `SEED_ADMIN_PASSWORD` | Creates an admin account on startup if it does not exist yet | unset (no admin) |
| `SEED_DEMO_USER_EMAIL`, `SEED_DEMO_USER_PASSWORD` | Creates a regular demo member | unset (no demo user) |

There is no public admin signup. Admin and demo accounts exist only when their `SEED_*` variables are set.

## API

Everything under `/secure/` needs `Authorization: Bearer <jwt>`. Everything under `/api/admin/` also needs the `ADMIN` role.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me` |
| Catalog (public) | `GET /api/books`, `GET /api/books/{id}`, search by title or category |
| Loans | `GET /api/books/secure/currentloans`, `/currentloans/count`, `/ischeckedout/byuser`; `PUT /checkout`, `/return`, `/renew/loan` |
| Reviews | `GET /api/reviews/search/findByBookId`, `GET /api/reviews/secure/user/book`, `POST /api/reviews/secure` |
| Messages | `GET /api/messages/secure/mine`, `POST /add/message`, `GET /unread-count`, `PUT /mark-read`, `PUT /admin/message` (admin reply) |
| History and fees | `GET /api/histories/secure/mine`, `GET /api/payment/secure/fees`, `PUT /api/payment/secure/payment-complete` |
| Admin | `POST /api/admin/secure/add/book`, `PUT /increase/book/quantity`, `PUT /decrease/book/quantity`, `DELETE /delete/book`, `GET /messages/open`, `GET /messages/unread-count`, `PUT /messages/mark-read` |
| Health | `GET /actuator/health`, `GET /actuator/info` |

## Business rules

- At most 5 books on loan per member
- Optimistic locking on books, so concurrent checkouts can't take the same last copy
- Overdue loans can't be renewed; late fees accrue per overdue day
- A book with copies on loan can't be deleted

## Tests

```bash
./mvnw verify
```

27 tests, and Docker must be running because integration tests start a real PostgreSQL with Testcontainers:
loan rules (unit), security regressions (no public admin signup, no leaked hashes, forged JWTs rejected), a 10-thread checkout race where exactly one wins, the unread-message flow, and Flyway migrations on a real database.

CI runs `./mvnw verify` on every push and pull request.

## Project structure

```
src/main/java/com/jobayer/springbootlibrary/
├── config/          # Security, CORS, JWT filter, seed data
├── controller/      # REST endpoints
├── service/         # Business logic
├── dao/             # Spring Data repositories
├── entity/          # JPA entities
├── exception/       # Error handling
├── requestmodels/   # Validated request DTOs
├── responsemodels/  # Response DTOs
└── utils/           # JWT utility
src/main/resources/db/migration/   # Flyway migrations (V1 to V4)
```

## Docker

```bash
docker build -t library-app-backend .
```

The image is multi-arch (amd64 and arm64), runs as a non-root user, and expects the environment variables above.
