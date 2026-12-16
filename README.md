# DevConnect — Spring Boot Lab 1

## Overview

DevConnect is a Spring Boot REST API application for managing developers and projects. It was developed as part of Spring Boot Lab 1.

**Group:** Group A  
**Starter repository:** https://github.com/ayushsharmasst/DevConnect-2  
**Technology:** Java 17, Spring Boot, Spring Data JPA, Hibernate and PostgreSQL.

## Modules and Features

### 1. Developer Module

- Create a developer.
- Retrieve all developers.
- Retrieve a developer by ID.
- Fully update developer details using PUT.
- Partially update developer details using PATCH.
- Search developers by skill.

### 2. Project Module

- Create a project.
- Retrieve all projects.
- Retrieve a project by ID.
- Fully update project details using PUT.
- Partially update project details using PATCH.
- Search projects by skill.
- Retrieve projects associated with a developer, including projects they own or participate in.

## Technology Stack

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
- **DTO:** Defines request and response structures.
- **Service:** Contains application business logic and entity-to-DTO mapping.
- **Repository:** Handles database operations using Spring Data JPA and custom queries.
- **Model:** Defines entities and their relationships.

## Database Configuration

The application uses PostgreSQL.

Create a PostgreSQL database named `devconnecta` (or update the database URL to match your database).

Configure the following environment variables:

- `DB_USERNAME` — PostgreSQL username.
- `DB_PASSWORD` — PostgreSQL password.

The database connection is configured in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnecta
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Do not commit database passwords or other credentials to the repository.

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/sarikacoder-art/DevConnect-SpringBoot-Lab1.git
cd DevConnect-SpringBoot-Lab1
```

2. Configure PostgreSQL and create the database.

3. Set the `DB_USERNAME` and `DB_PASSWORD` environment variables.

4. Run the application.

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The application runs at:

`http://localhost:8080`

## API Endpoints

All endpoints use the base URL:

`http://localhost:8080`

### Developer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | Retrieve all developers |
| GET | `/api/v1/developers/{id}` | Retrieve a developer by ID |
| PUT | `/api/v1/developers/{id}` | Fully update a developer |
| PATCH | `/api/v1/developers/{id}` | Partially update a developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |

### Project APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | Retrieve all projects |
| GET | `/api/v1/projects/{id}` | Retrieve a project by ID |
| PUT | `/api/v1/projects/{id}` | Fully update a project |
| PATCH | `/api/v1/projects/{id}` | Partially update a project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developers/{id}` | Retrieve projects associated with a developer |

## Request DTO Fields

### Developer

**CreateDeveloperRequestDTO**

- `name` — Developer name.
- `email` — Email address.
- `phoneNumber` — Phone number in international format.
- `bio` — Developer biography.
- `githubUrl` — GitHub profile URL.
- `linkedInUrl` — LinkedIn profile URL.
- `yearsOfExperience` — Years of experience.
- `skillIds` — List of existing skill IDs.

**UpdateDeveloperRequestDTO**

Uses the same fields as the create request. The main developer details are required for PUT.

**PatchDeveloperRequestDTO**

Uses the same fields, but all are optional. Only supplied, non-null values are updated.

### Project

**CreateProjectRequestDTO**

- `projectTitle` — Project title.
- `description` — Project description.
- `ownerId` — ID of the developer who owns the project.
- `githubUrl` — Project GitHub URL.
- `techStackSkillIds` — List of existing skill IDs.

**UpdateProjectRequestDTO**

- `projectTitle` — Project title.
- `description` — Project description.
- `githubUrl` — Project GitHub URL.
- `techStackSkillIds` — List of skill IDs.

The project owner is not changed through PUT.

**PatchProjectRequestDTO**

Uses the same fields as the project update request, but all fields are optional.

## Response DTO Fields

### DeveloperResponseDTO

- `id`
- `name`
- `email`
- `bio`
- `yearsOfExperience`
- `githubUrl`
- `linkedinUrl`
- `skills` — List of skill names.
- `activeProjectCount` — Computed project count exposed by the developer model.
- `createdAt`
- `updatedAt`

### ProjectResponseDTO

- `id`
- `projectTitle`
- `description`
- `githubUrl`
- `ownerId`
- `ownerName`
- `techStack` — List of technology/skill names.
- `memberCount`
- `createdAt`

Generated IDs and creation timestamps are managed by the server. Related developers and skills are represented using IDs or summary fields rather than nested entity objects.

## PUT and PATCH Behavior

- **PUT:** Updates the main resource fields using the supplied request. Required fields must be provided.
- **PATCH:** Updates only fields supplied with non-null values. Other fields remain unchanged.
- For both update operations, an omitted or null skill ID list leaves the existing skills unchanged.
- An empty `skillIds` or `techStackSkillIds` list clears the associated skills.
- Explicit JSON `null` is treated the same as an omitted field by the current DTO implementation.
- Existing resource IDs, creation timestamps and project ownership are preserved during updates.

## HTTP Status Handling

The APIs use appropriate HTTP status codes:

- `200 OK` — Successful retrieval or update.
- `201 Created` — Successful resource creation.
- `404 Not Found` — Requested resource or referenced developer/skill does not exist.
- `409 Conflict` — Duplicate developer details or applicable conflict.

Collection endpoints return `200 OK` with an empty list when no records match.

## API Verification

The APIs were tested using HTTP requests from PowerShell.

Verification included:

- Creating and retrieving developers and projects.
- Retrieving all records.
- Updating resources using PUT.
- Partially updating resources using PATCH.
- Confirming that fields not included in PATCH remain unchanged.
- Searching for matching and non-matching skills.
- Retrieving projects associated with a developer.
- Checking unknown developer and project IDs.
- Checking duplicate developer details.
- Checking invalid skill and owner IDs.
- Restarting the application and confirming that database records persist.

## Author

Completed as part of Spring Boot Lab 1.