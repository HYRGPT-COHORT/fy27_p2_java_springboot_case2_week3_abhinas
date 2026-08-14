# Issue Tracking System (ITS)

## 1. Project Title
Issue Tracking System (ITS)

---

## 2. Candidate Information

**Name:** Abhinand S

**Email:** abhinas@deloitte.com

**Assessment Batch:** Deloitte Engineering Bootcamp Week 3

---

## 3. Project Overview

This application is a microservices-based system for managing users, projects, and issues.

### Key Features

- User registration and login.
- BCrypt password hashing.
- Role management for project owners and assignees.
- Project creation, retrieval, updating, and deletion.
- Issue creation, retrieval, updating, and deletion.
- Issue filtering by project, owner, assignee, username, and project name.
- Service-to-service communication using OpenFeign.
- Service discovery using Eureka.
- API routing through an API Gateway.
- Request validation and centralized exception handling.
- Swagger/OpenAPI documentation.
- Separate databases for users, projects, and issues.

### Main Services

- **User Service:** Manages users, roles, authentication, and user-related data.
- **Project Service:** Manages projects and project ownership.
- **Issue Service:** Manages issues, assignments, priorities, statuses, and issue types.
- **API Gateway:** Provides a single entry point and routes requests to the appropriate service.
- **Eureka Server:** Provides service registration and discovery.

---

## 4. Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Cloud

### Microservices

- Spring Cloud Gateway
- Netflix Eureka
- Spring Cloud OpenFeign
- Load-balanced RestTemplate

### Database

- MySQL
- JDBC

### Security and Documentation

- BCrypt password encoder
- Jakarta Bean Validation
- Springdoc OpenAPI
- Swagger UI

### Build Tools

- Apache Maven
- Lombok
- JUnit
- Spring Boot Test

---

## 5. Setup Instructions

### Prerequisites

Install the following:

- Java Development Kit 21
- Apache Maven
- MySQL Server
- Git
- An IDE such as IntelliJ IDEA, Eclipse, or Spring Tool Suite

### Installation Steps

1. Clone the repository.
2. Create the required MySQL databases:
   - `user_db`
   - `project_db`
   - `issue_db`
3. Configure database URLs, usernames, and passwords in each service.
4. Start the Eureka Server.
5. Start the API Gateway.
6. Start the User Service.
7. Start the Project Service.
8. Start the Issue Service.
9. Verify that all services are registered in Eureka.
10. Test the APIs through the API Gateway, Swagger UI, or Postman.

### Suggested Testing Sequence

1. Register a user.
2. Log in with the registered credentials.
3. Create a project.
4. Create an issue for the project.
5. Assign the issue to a user.
6. Retrieve issues by project or assignee.
7. Update the issue.
8. Delete the project and verify that its issues are removed.

---

## 6. Assumptions

- Eureka Server and MySQL are available before the services start.
- Each microservice owns its own database.
- The API Gateway is the main entry point for clients.
- Service names are registered consistently with Eureka.
- Passwords are stored as BCrypt hashes.
- Project, user, assignee, and creator references are stored as IDs.
- JWT-based authentication is not currently implemented.
- Database schema updates are handled automatically during development.

---

## 7. Known Limitations

- Username lookup is not reliable because usernames are not unique. The current `findByName` implementation expects a single matching user and may fail when duplicates exist.
- Project-name lookup is ambiguous because project names are not unique. The current implementation uses the first matching project and may return issues for the wrong project.
- ID-based lookup should be preferred for users and projects, or the APIs should return results for all matching names.
- JWT authorization, password reset, email notifications, pagination, and sorting are not implemented.
- Project deletion and issue deletion are separate operations and are not part of one distributed transaction.
- Cross-service failures may result in incomplete responses or generic server errors.
- Database credentials should be moved to environment variables or a secrets manager before production deployment.
- `spring.jpa.hibernate.ddl-auto=update` is intended for development and should be replaced with controlled database migrations in production.
