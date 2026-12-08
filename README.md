# Task Tracker REST API

A Java 17 + Spring Boot backend service for managing tasks with file attachments stored in AWS S3 and metadata stored in MySQL.

## Features
- Create, view, update, and delete tasks
- Filter tasks by status and priority
- Sort tasks by priority (HIGH > MEDIUM > LOW)
- Upload task attachments to AWS S3
- Store attachment metadata in MySQL
- Input validation, global exception handling, and logging
- Unit tests with JUnit and Mockito

## Tech Stack
- Java 17
- Spring Boot 3 (Web, Data JPA, Validation)
- MySQL
- AWS S3 (AWS SDK v2)
- Maven
- SLF4J / Logback
- JUnit 5 + Mockito

## Project Structure
```text
src/main/java/com/pranay/tasktracker
├── controller
├── service
│   └── impl
├── repository
├── entity
├── dto
├── exception
└── config
```

## Setup and Run Locally

### Prerequisites
- Java 17+
- Maven
- MySQL
- AWS account + S3 bucket (for attachment upload)

### 1. Create database
```sql
CREATE DATABASE task_tracker_db;
```

### 2. Configure environment variables
The app reads config from environment variables (with defaults in `application.properties`).

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
export SERVER_PORT=8080
export AWS_REGION=us-east-1
export AWS_S3_BUCKET=your-task-tracker-bucket-name
```

### 3. Configure AWS credentials (for S3 uploads)
Use one of:
```bash
aws configure
```
or environment variables:
```bash
export AWS_ACCESS_KEY_ID=YOUR_KEY
export AWS_SECRET_ACCESS_KEY=YOUR_SECRET
```

### 4. Run the app
```bash
mvn spring-boot:run
```

App URL: `http://localhost:8080`

### 5. Run tests
```bash
mvn test
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Get all tasks (optional `status`, `priority` filters) |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| POST | `/api/tasks/{id}/attachments` | Upload attachment to S3 (multipart `file`) |
| GET | `/api/tasks/{id}/attachments` | Get task attachments |

## Swagger / OpenAPI
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Sample Create Task Request
```json
{
  "title": "Fix login bug",
  "description": "Login fails on timeout",
  "priority": "HIGH",
  "assignedTo": "pranay"
}
```

## Attachment Upload (Postman)
- Method: `POST`
- URL: `http://localhost:8080/api/tasks/1/attachments`
- Body: `form-data`
- Key: `file` (type File)
- Value: select a `.png`, `.jpg`, or `.pdf` (max 5 MB)

## S3 Upload Flow
1. API receives multipart file.
2. Validates task exists, file type, and file size.
3. Generates a unique S3 key (`tasks/{taskId}/{uuid}-{filename}`).
4. Uploads file to S3 using AWS SDK v2.
5. Saves metadata (`task_id`, `file_name`, `s3_key`, `file_type`, `file_size`) in MySQL.
6. Returns upload response.

## CI
GitHub Actions workflow (`.github/workflows/ci.yml`) runs `mvn clean test` on pushes and pull requests.

## Notes
- Task CRUD APIs work without S3 setup.
- S3 attachment upload requires valid AWS credentials and an existing S3 bucket.
- Do not hardcode AWS credentials in source code.
