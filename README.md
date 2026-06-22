# University Grade Management System

A web-based grade management platform for universities.

## Tech Stack

- **Backend**: Spring Boot 3.2, Spring Data JPA, MySQL
- **Frontend**: Vue 3, Element Plus, Pinia, Axios
- **Containerization**: Docker, Docker Compose

## Features

- Role-based access control (Admin, Teacher, Student)
- Course management
- Grade entry and management
- Student grade queries
- Statistical reports

## How to Run with Docker

```bash
docker-compose up -d
```

Access the application at `http://localhost:80`.

## Default Accounts

| Role    | Username    | Password  |
|---------|-------------|-----------|
| Admin   | admin       | admin123  |
| Teacher | teacher001  | 123456    |
| Student | student001  | 123456    |

## API Documentation

Once the backend is running, API docs are available at `http://localhost:8080/swagger-ui.html` (if Swagger is integrated).
