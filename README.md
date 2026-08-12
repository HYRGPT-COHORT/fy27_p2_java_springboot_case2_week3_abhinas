# Issue Tracking System (ITS) — Spring Boot Microservices

A microservices-based Issue Tracking System built with Spring Boot, Spring Cloud
(Netflix Eureka + Spring Cloud Gateway + OpenFeign), and MySQL. Each service owns
its own database, reflecting the microservices principles of **loose coupling**
and **high cohesion** — no service reads another service's tables; they
communicate over HTTP, resolved by service name through the Eureka registry.

---

## Architecture

```
                              Eureka Service Registry (8761)
   ┌───────────────────────────────────────────────────────────────────────┐
   │                                                                         │
   │   REST        ┌───────────┐                                             │
   │  Client  ───► │    API    │ ──/api/users/**──►  User Service (8081) ─► User DB   │
   │  (8080)       │  GATEWAY  │ ──/api/projects/**► Project Service (8082)─►Project DB│
   │               │  (8080)   │ ──/api/issues/**──► Issue Service (8083) ─► Issue DB  │
   │               └───────────┘                                             │
   │                                                                         │
   │   Inter-service calls (by service name, load-balanced via Eureka):      │
   │     • User Service  ──Feign──►  Issue Service     (/users/{id}/issues)  │
   │     • Project Service ─Feign──► Issue Service     (/projects/{id}/issues)│
   │     • User Service  ──RestTemplate─► Project Service (/users/{id}/projects)│
   │     • Issue Service ──Feign──► User & Project Svc (enriched filters)     │
   └───────────────────────────────────────────────────────────────────────┘
```

A single client request enters at `localhost:8080`; the Gateway routes it by path
through Eureka to the owning service; that service talks only to its own MySQL
database and, when needed, reaches sibling services via **Feign** or a
**load-balanced RestTemplate** — every hop resolved by service name.

---

## Services

| Service | Port | Eureka name | Database | Responsibility |
|---|---|---|---|---|
| Eureka Server | 8761 | — | — | Service registry / discovery |
| API Gateway | 8080 | `API-GATEWAY` | — | Single entry point, `lb://` routing |
| User Service | 8081 | `USER-SERVICE` | `user_db` | Users, authentication (login) |
| Project Service | 8082 | `PROJECT-SERVICE` | `project_db` | Projects |
| Issue Service | 8083 | `ISSUE-SERVICE` | `issue_db` | Issues, filters, enrichment |

---

## Tech stack

- **Java 17**, **Spring Boot 3.2.x**
- **Spring Cloud 2023.0.x** — Eureka Client/Server, Spring Cloud Gateway (reactive), OpenFeign
- **Spring Data JPA** + **MySQL 8**
- **springdoc-openapi 2.5.0** (Swagger UI)
- **Lombok**, **Bean Validation**
- **Maven**

---

## Database structure

Each service manages its own schema. There are **no cross-database foreign keys** —
the columns below (`project_owner`, `assignee`, `created_by`, `project`) are logical
links resolved at runtime by service calls.

### `user_db.user`
| Column | Type | Notes |
|---|---|---|
| `user_id` | INT (PK) | auto-increment |
| `name` | VARCHAR(255) | |
| `email` | VARCHAR(255) | unique |
| `password` | VARCHAR(255) | BCrypt-hashed |
| `role` | TINYINT | 1 = lead/admin, 2 = member |
| `profile` | VARCHAR(255) | |

### `project_db.project`
| Column | Type | Notes |
|---|---|---|
| `id` | INT (PK) | auto-increment |
| `project_name` | VARCHAR(255) | |
| `project_owner` | INT | → `user_db.user_id` (logical) |
| `start_date` | DATE | |
| `end_date` | DATE | |

### `issue_db.issue`
| Column | Type | Notes |
|---|---|---|
| `id` | INT (PK) | auto-increment |
| `summary` | VARCHAR(255) | |
| `description` | VARCHAR(255) | |
| `project` | INT | → `project_db.id` (logical) |
| `assignee` | INT | → `user_db.user_id` (logical) |
| `created_by` | INT | → `user_db.user_id` (logical) |
| `priority` | ENUM | e.g. LOW / MEDIUM / HIGH |
| `status` | ENUM | e.g. OPEN / IN_PROGRESS / DONE |
| `type` | ENUM | e.g. BUG / STORY / TASK |
| `sprint` | VARCHAR(255) | |
| `story_point` | INT | |
| `tags` | VARCHAR(255) | |
| `created_on` | DATE | server-set |
| `last_updated` | DATE | server-set |

---

## Prerequisites

- JDK 17+
- Maven 3.9+
- MySQL 8 running on `localhost:3306`

Create the three empty databases (tables are created by JPA `ddl-auto`):
```sql
CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS project_db;
CREATE DATABASE IF NOT EXISTS issue_db;
```

---

## Configuration

**Do not commit real DB credentials.** Each service's `application.properties`
is committed with placeholders; provide real values via a git-ignored
`application-local.properties` or environment variables.

Committed (`application.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_db
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASS:}
spring.jpa.hibernate.ddl-auto=update
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
```

Local override (`application-local.properties`, git-ignored):
```properties
DB_USER=root
DB_PASS=your_real_password
```
Run with the profile: `-Dspring-boot.run.profiles=local`, or export
`DB_USER` / `DB_PASS` as environment variables.

---

## Running the system

**Start order matters** — Eureka first, Gateway last, so services register before
the Gateway needs to discover them.

```bash
# 1. Eureka registry
cd eureka-server   && mvn spring-boot:run

# 2. Business services (new terminal each)
cd issue-service   && mvn spring-boot:run
cd project-service && mvn spring-boot:run
cd user-service    && mvn spring-boot:run

# 3. Gateway (last)
cd api-gateway     && mvn spring-boot:run
```

Then open the Eureka dashboard at **http://localhost:8761** and confirm **five**
applications are `UP`: API-GATEWAY, USER-SERVICE, PROJECT-SERVICE, ISSUE-SERVICE.
Give registrations ~30 seconds to propagate before testing through the Gateway.

---

## API documentation (Swagger UI)

Swagger is served per service (on the direct ports, not through the Gateway):

| Service | Swagger UI |
|---|---|
| User | http://localhost:8081/swagger-ui.html |
| Project | http://localhost:8082/swagger-ui.html |
| Issue | http://localhost:8083/swagger-ui.html |

---

## Key endpoints (all reachable via the Gateway on `:8080`)

### User Service — `/api/users`
| Method | Path | Status | Description |
|---|---|---|---|
| POST | `/api/users` | 201 | Create user (password BCrypt-hashed) |
| GET | `/api/users` | 200 | List all users |
| GET | `/api/users/{userId}` | 200/404 | Get user by ID |
| POST | `/api/users/login` | 200/401 | Authenticate |
| GET | `/api/users/{userId}/issues` | 200 | *(Feign → Issue)* issues assigned to user |
| GET | `/api/users/username/{username}/issues` | 200 | *(Feign → Issue)* by username |
| GET | `/api/users/{userId}/projects` | 200 | *(RestTemplate → Project)* user's projects |

### Project Service — `/api/projects`
| Method | Path | Status | Description |
|---|---|---|---|
| POST | `/api/projects` | 201 | Create project |
| GET | `/api/projects` | 200 | List all |
| GET | `/api/projects/{projectId}` | 200/404 | Get by ID |
| PUT | `/api/projects/{projectId}` | 200/404 | Update |
| DELETE | `/api/projects/{projectId}` | 204 | Delete |
| GET | `/api/projects/owner/{ownerId}` | 200 | Projects by owner |
| GET | `/api/projects/{projectId}/issues` | 200 | *(Feign → Issue)* project's issues |
| GET | `/api/projects/projectName/{name}/issues` | 200 | *(Feign → Issue)* by name |

### Issue Service — `/api/issues`
| Method | Path | Status | Description |
|---|---|---|---|
| POST | `/api/issues` | 201 | Create issue |
| GET | `/api/issues` | 200 | List all |
| GET | `/api/issues/{id}` | 200/404 | Get by ID |
| PUT | `/api/issues/{id}` | 200/404 | Update |
| GET | `/api/issues/project/{projectId}` | 200 | *(Feign → Project)* issues + project detail |
| GET | `/api/issues/owner/{ownerId}` | 200 | *(Feign → User)* issues + owner detail |
| GET | `/api/issues/assignee/{assigneeId}` | 200 | *(Feign → User)* issues + assignee detail |

**Global status codes:** 400 on validation failure, 404 on not-found, 409 on
duplicate email, 401 on bad login — all handled centrally by each service's
`@RestControllerAdvice`.

---

## Quick smoke test (through the Gateway)

```bash
# Create a user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"alice","email":"alice@its.com","password":"Password@123","role":1,"profile":"Lead"}'

# Login
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@its.com","password":"Password@123"}'

# Create a project owned by user 1
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"projectName":"Apollo","projectOwner":1,"startDate":"2026-01-05","endDate":"2026-06-30"}'

# Create an issue in project 1, assigned to user 1
curl -X POST http://localhost:8080/api/issues \
  -H "Content-Type: application/json" \
  -d '{"summary":"Login 500","description":"NPE on blank email","project":1,"assignee":1,"createdBy":1,"priority":"HIGH","status":"OPEN","type":"BUG","sprint":"Sprint 1","storyPoint":5,"tags":"auth"}'

# Enriched inter-service call
curl http://localhost:8080/api/issues/project/1
```

---

## Project structure

```
its-project/
├── eureka-server/        # Netflix Eureka registry (8761)
├── api-gateway/          # Spring Cloud Gateway, lb:// routes (8080)
├── user-service/         # Users + auth, user_db (8081)
├── project-service/      # Projects, project_db (8082)
├── issue-service/        # Issues + enrichment, issue_db (8083)
├── .gitignore
└── README.md
```

---

## Troubleshooting

| Symptom | Fix |
|---|---|
| `503` through Gateway | Target not registered yet / name mismatch in `lb://`. Check Eureka dashboard. |
| Gateway won't start (`web-application-type` conflict) | `spring-boot-starter-web` was added to the reactive Gateway — remove it. |
| Login always `401` | Password was seeded as plaintext via SQL. Create users via `POST /api/users` so BCrypt hashes it. |
| `Data truncated for column 'priority'` | Enum value doesn't match your enum constants. Use exact names. |
| Blank Swagger page / 500 on `/v3/api-docs` | springdoc↔Spring Boot version mismatch. Use springdoc 2.5.0 with Boot 3.2.x. |
| Duplicate-key on API POST after SQL seeding | Auto-increment didn't advance. `ALTER TABLE ... AUTO_INCREMENT = 100;` |

---

## Notes

- Code generated for learning and experimentation purposes.
- Each service is independently deployable and owns its schema — no shared database.