# DevConnect — Spring Boot Lab 1

## Overview
DevConnect is a Spring Boot REST API application that manages developers and projects. This project was completed as part of Spring Boot Lab 1.

## Modules

### 1. Developer Module
- Create a developer
- Retrieve all developers
- Retrieve a developer by ID
- Update developer details (PUT)
- Partially update developer details (PATCH)
- Search developers by skills

### 2. Project Module
- Create a project
- Retrieve all projects
- Retrieve a project by ID
- Update project details (PUT)
- Partially update project details (PATCH)
- Search projects by skills
- Retrieve projects associated with a developer

## Tech Stack
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven

## Project Architecture
The application follows a layered architecture:

- **Controller:** Handles HTTP requests and responses.
- **DTO:** Defines API request and response structures.
- **Service:** Contains business logic.
- **Repository:** Handles database operations.
- **Model:** Defines application entities and relationships.

## Database Configuration

The application uses PostgreSQL.

Configure these environment variables before running:

- `DB_USERNAME` — PostgreSQL username
- `DB_PASSWORD` — PostgreSQL password

Update the database URL in `application.properties` if required.

## Running the Application

1. Clone this repository.
2. Configure PostgreSQL and create the required database.
3. Set the database environment variables.
4. Run the application using:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on:

`http://localhost:8080`

## API Testing
The REST APIs can be tested using Postman or any HTTP client.

Test coverage includes CRUD operations, PUT and PATCH updates, skill-based searches, developer-project relationships, and missing-resource scenarios.

## Author
Completed as part of Spring Boot Lab 1.
