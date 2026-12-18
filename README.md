# Student Management System

A Spring Boot REST API for managing students and academic operations. The application provides endpoints for user and role management, lesson and education-term planning, student grades, teacher-student meetings, and contact messages.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Setup and Run](#setup-and-run)
- [First Startup and Admin Account](#first-startup-and-admin-account)
- [API and Authentication](#api-and-authentication)
- [API Endpoints](#api-endpoints)
- [Project Structure](#project-structure)
- [Tests](#tests)
- [Configuration Notes](#configuration-notes)

## Features

- Role-based access control for administrators, managers, assistant managers, teachers, and students
- JWT login and password updates
- Student, teacher, and user profile management
- Teacher advisor assignment and student-advisor relationships
- Lesson, education-term, and lesson-program management
- Student enrollment in lesson programs and teacher assignment to programs
- Student grade information and teacher-student meeting management
- Contact message submission, listing, and search
- Pagination, sorting, and search
- OpenAPI/Swagger interface

## Technology Stack

| Area | Technology |
| --- | --- |
| Language and runtime | Java 21 |
| Application framework | Spring Boot 3.5.16 |
| REST API | Spring Web |
| Data access | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Authentication and authorization | Spring Security, JWT (JJWT) |
| Request validation | Jakarta Bean Validation |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Object mapping | MapStruct |
| Build | Maven Wrapper |

## Prerequisites

- Java 21 or later
- PostgreSQL
- A Bash-compatible terminal (macOS/Linux) or Windows terminal

The Maven Wrapper is included, so a separate Maven installation is not required.

## Setup and Run

1. Clone the repository and enter the project directory:

   ```bash
   git clone https://github.com/hanbugra82/student-management.git
   cd student-management
   ```

2. Create a PostgreSQL database named `student_management`. Configure the database connection through environment variables:

   ```bash
   export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/student_management
   export SPRING_DATASOURCE_USERNAME=postgres
   export SPRING_DATASOURCE_PASSWORD=your-database-password
   export JWT_SECRET="$(openssl rand -base64 48)"
   ```

   `JWT_SECRET` must be a strong, private value for each environment. Do not commit real secrets to source control or shared files.

3. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows:

   ```bat
   mvnw.cmd spring-boot:run
   ```

   By default, the API runs at `http://localhost:8080`. To build a packaged JAR:

   ```bash
   ./mvnw clean package
   ```

## First Startup and Admin Account

If no roles exist in the database, the application creates the `ADMIN`, `MANAGER`, `ASSISTANT_MANAGER`, `STUDENT`, and `TEACHER` roles. If the database has no administrator, the application also creates one using the fixed development account defined in the startup code (`StudentManagementApplication`).

This account is **for local development only**. Disable it in production or replace it with a secure provisioning process. Never leave its password at the default value.

## API and Authentication

To log in, send a username and password to `POST /auth/login`:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"Admin","password":"<your-admin-password>"}'
```

The response includes user details and a JWT in the `token` field. Send the token in this header when calling protected endpoints:

```http
Authorization: Bearer <JWT_TOKEN>
```

The default token lifetime is 24 hours. The application enforces role checks at the endpoint level; the endpoint table below summarizes the roles permitted for each operation. Except for login, Swagger/OpenAPI resources, and public contact-message submission, requests require authentication.

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## API Endpoints

All paths are relative to `http://localhost:8080`. Endpoints that accept a request body expect JSON. The application validates request DTOs; required fields and formats are defined in the corresponding request models.

### Authentication and Users

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Log in with username and password; receive a JWT | Public |
| `PATCH` | `/auth/updatePassword` | Change the authenticated user's password | All roles |
| `POST` | `/users/{userRole}` | Create a user with the specified role | Admin |
| `GET` | `/users/{userRole}/page` | Get a paginated list of users by role | Admin |
| `GET` | `/users/{userId}` | Get user details | Admin, Manager |
| `PUT` | `/users/{userId}` | Update user information | Admin, Manager, Assistant Manager |
| `DELETE` | `/users/{id}` | Delete a user | Admin, Manager, Assistant Manager |
| `PATCH` | `/users/me` | Update the authenticated user's profile | All roles |
| `GET` | `/users/search?name={name}&page=0&size=10` | Search users by name | Admin, Manager, Assistant Manager |

### Students and Teachers

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/students` | Create a student | Admin, Manager, Assistant Manager |
| `PATCH` | `/students/me` | Update the student's own profile | Student |
| `PUT` | `/students/{userId}` | Update student information | Admin, Manager, Assistant Manager |
| `POST` | `/students/choose-lesson` | Enroll a student in a lesson program | Student |
| `PATCH` | `/students/{id}/status?status={true\|false}` | Change a student's status | Admin, Manager, Assistant Manager |
| `POST` | `/teachers` | Create a teacher | Admin |
| `GET` | `/teachers/advisor/students` | Get the authenticated teacher's advisees | Teacher |
| `PUT` | `/teachers/{userId}` | Update teacher information | Admin, Manager, Assistant Manager |
| `PATCH` | `/teachers/{teacherId}/advisor` | Assign a teacher as an advisor | Admin, Manager, Assistant Manager |
| `DELETE` | `/teachers/{id}/advisor` | Remove an advisor assignment | Admin, Manager, Assistant Manager |
| `GET` | `/teachers/advisors` | List advisor teachers | Admin, Manager, Assistant Manager |
| `POST` | `/teachers/addLessonProgramToTeacher` | Assign a lesson program to a teacher | Admin, Manager, Assistant Manager |

### Lessons, Terms, and Lesson Programs

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/lessons` | Create a lesson | Admin, Manager, Assistant Manager |
| `GET` | `/lessons/search?name={name}` | Search lessons by name | Admin, Manager, Assistant Manager |
| `GET` | `/lessons/page?page=0&size=10` | Get paginated lessons | Admin, Manager, Assistant Manager |
| `GET` | `/lessons/by-ids?lessonIds={id}` | Get lessons matching the provided IDs | Admin, Manager, Assistant Manager |
| `PUT` | `/lessons/{lessonId}` | Update a lesson | Admin, Manager, Assistant Manager |
| `DELETE` | `/lessons/{id}` | Delete a lesson | Admin, Manager, Assistant Manager |
| `POST` | `/education-terms` | Create an education term | Admin, Manager |
| `GET` | `/education-terms/{id}` | Get education-term details | Admin, Manager, Assistant Manager, Teacher |
| `GET` | `/education-terms/all` | List education terms | All roles |
| `GET` | `/education-terms/search?page=0&size=10` | Get paginated education terms | Admin, Manager, Assistant Manager, Teacher |
| `PUT` | `/education-terms/{id}` | Update an education term | Admin, Manager |
| `DELETE` | `/education-terms/{id}` | Delete an education term | Admin, Manager, Assistant Manager |
| `POST` | `/lesson-programs` | Create a lesson program | Admin, Manager, Assistant Manager |
| `GET` | `/lesson-programs/all` | List all lesson programs | Admin, Manager, Assistant Manager |
| `GET` | `/lesson-programs/{id}` | Get lesson-program details | Admin, Manager, Assistant Manager |
| `GET` | `/lesson-programs/assigned` | List assigned lesson programs | All roles |
| `GET` | `/lesson-programs/unassigned` | List unassigned lesson programs | All roles |
| `GET` | `/lesson-programs/page?page=0&size=10` | Get paginated lesson programs | All roles |
| `GET` | `/lesson-programs/me` | Get programs for the authenticated user | Teacher, Student |
| `DELETE` | `/lesson-programs/{id}` | Delete a lesson program | Admin, Manager, Assistant Manager |

### Grades, Meetings, and Contact Messages

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/studentInfo/save` | Create student grade/information record | Teacher |
| `PUT` | `/studentInfo/update/{studentInfoId}` | Update a student record | Admin, Teacher |
| `DELETE` | `/studentInfo/delete/{studentInfoId}` | Delete a student record | Admin, Teacher |
| `GET` | `/studentInfo/getAllForTeacher?page=0&size=10` | Get paginated student records for a teacher | Teacher |
| `GET` | `/studentInfo/getAllForStudent?page=0&size=10` | Get the student's own paginated records | Student |
| `GET` | `/studentInfo/getAllStudentInfoByPage?page=0&size=10` | Get paginated student records | Admin, Manager, Assistant Manager |
| `POST` | `/meets` | Create a meeting | Teacher |
| `GET` | `/meets/{meetId}` | Get meeting details | Admin |
| `GET` | `/meets/page?page=0&size=10` | Get paginated meetings | Admin |
| `GET` | `/meets/me/teacher/page?page=0&size=10` | Get the teacher's paginated meetings | Teacher |
| `GET` | `/meets/me/student` | List the student's meetings | Student |
| `PUT` | `/meets/{meetId}` | Update a meeting | Admin, Teacher |
| `DELETE` | `/meets/{meetId}` | Delete a meeting | Admin, Teacher |
| `POST` | `/contact-messages` | Submit a contact message | Public |
| `GET` | `/contact-messages` | Get paginated messages, sorted by date | Admin, Manager, Assistant Manager |
| `GET` | `/contact-messages/search/email?email={email}` | Search messages by email | Admin, Manager, Assistant Manager |
| `GET` | `/contact-messages/search/subject?subject={subject}` | Search messages by subject | Admin, Manager, Assistant Manager |
| `GET` | `/contact-messages/search/date-between?beginDate={date}&endDate={date}` | Search messages within a date range | Admin, Manager, Assistant Manager |
| `GET` | `/contact-messages/{id}` | Get message details | Admin, Manager, Assistant Manager |
| `DELETE` | `/contact-messages/{id}` | Delete a message | Admin, Manager, Assistant Manager |

Paginated endpoints generally use `page`, `size`, `sort`, and `type` query parameters. The default page number is `0`, and the default page size is `10`. Supported sort fields vary by endpoint.

## Project Structure

```text
src/
├── main/
│   ├── java/com/hanbugra/
│   │   ├── config/             # OpenAPI configuration
│   │   ├── contactmessage/    # Contact-message module
│   │   ├── controller/        # REST controllers
│   │   ├── entity/            # JPA entities and enums
│   │   ├── exception/         # Application exceptions
│   │   ├── payload/           # Request/response DTOs and mappers
│   │   ├── repository/        # Data-access layer
│   │   ├── security/          # JWT and Spring Security
│   │   └── service/           # Business logic and validators
│   └── resources/
│       └── application.properties
└── test/                      # Application tests
```

The main domain entities are `User`, `UserRole`, `Lesson`, `EducationTerm`, `LessonProgram`, `StudentInfo`, and `Meet`.

## Tests

Run the tests with the Maven Wrapper:

```bash
./mvnw test
```

The existing Spring Boot test checks that the application context loads. No separate test database profile is configured, so ensure the configured PostgreSQL database is reachable before running the tests.

## Configuration Notes

The primary settings are in `src/main/resources/application.properties` and can be overridden with Spring Boot environment variables:

| Setting | Default / description |
| --- | --- |
| `server.port` | `8080` |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/student_management` |
| `spring.datasource.username` / `spring.datasource.password` | Replace the development defaults in `application.properties` with your PostgreSQL credentials, or override them with environment variables |
| `backendapi.app.jwtSecret` | Read from the `JWT_SECRET` environment variable |
| `backendapi.app.jwtExpirationMs` | `86400000` ms (24 hours) |
| `midterm.exam.impact.percentage` | `0.40` |
| `final.exam.impact.percentage` | `0.60` |
| `spring.jpa.hibernate.ddl-auto` | `update` |

At startup, Hibernate may update the database schema. SQL output is enabled, and application logs are written to `log/studentmanagementapp.log`. For production, securely configure database credentials, the JWT secret, and allowed CORS origins; do not use fixed development defaults.
