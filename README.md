# Study Planner (RK2)

A full-stack web application for managing academic subjects and study tasks with filtering, full CRUD operations, validation, and real-time summary statistics by status and subject.

## Team Members & Contributions
* **Abdukhairov Tair** — Database schema and JPA entities (`Subject`, `StudyTask`, `TaskStatus`), Spring Data repositories (`SubjectRepository`, `StudyTaskRepository`), PostgreSQL configuration, and project documentation.
* **Baglanuly Abai** — Service layer business logic (`StudyPlannerService`), REST API controller (`StudyPlannerController`), centralized exception handling (`GlobalExceptionHandler`), and frontend UI (`src/main/resources/static/index.html`).

## Tech Stack
* **Backend:** Java 17, Spring Boot 3.4.0 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
* **Database:** PostgreSQL
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (`fetch` API)
* **Build Tool:** Gradle

## PostgreSQL Setup & Environment Variables
Database credentials are configured via `src/main/resources/application.properties` using environment variables so that no passwords or secrets are committed to the repository.

Set the following environment variables before running the application:
* `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/study_planner`
* `SPRING_DATASOURCE_USERNAME=postgres`
* `SPRING_DATASOURCE_PASSWORD=your_password`

## How to Run
1. Ensure PostgreSQL is running and the target database (`study_planner`) exists.
2. Configure the database environment variables above (or verify `application.properties`).
3. Start the application using the Gradle wrapper or IntelliJ IDEA (`StudyPlannerApplication`):
   ```bash
   ./gradlew bootRun
   ```
   *(On Windows: `gradlew.bat bootRun`)*
4. Open `http://localhost:8080/` in your browser.

## Data Model & Relationships
* **`subjects` (`Subject`):** `id` (Primary Key, auto-generated), `name` (required), `semester` (required).
* **`study_tasks` (`StudyTask`):** `id` (Primary Key, auto-generated), `title` (required), `due_date` (required), `status` (`TODO`, `IN_PROGRESS`, `DONE`), `subject_id` (Foreign Key referencing `subjects.id` via `@ManyToOne`).

## REST API Endpoints & Examples
* `GET /api/subjects` — Retrieve all subjects.
* `POST /api/subjects` — Create a new subject (`201 Created`).
  ```bash
  curl -X POST http://localhost:8080/api/subjects \
    -H "Content-Type: application/json" \
    -d '{"name":"Web Technologies","semester":"Fall 2026"}'
  ```
* `PUT /api/subjects/{id}` — Update an existing subject (`200 OK`).
* `DELETE /api/subjects/{id}` — Delete a subject (`204 No Content`).
* `GET /api/tasks?status=TODO&subjectId=1` — Retrieve study tasks with optional filtering by `status` and/or `subjectId`.
* `POST /api/tasks?subjectId=1` — Create a task linked to a subject (`201 Created`).
  ```bash
  curl -X POST "http://localhost:8080/api/tasks?subjectId=1" \
    -H "Content-Type: application/json" \
    -d '{"title":"Finish RK2","dueDate":"2026-12-10","status":"IN_PROGRESS"}'
  ```
* `PUT /api/tasks/{id}?subjectId=1` — Update a task's title, due date, status, or subject (`200 OK`).
* `DELETE /api/tasks/{id}` — Delete a task (`204 No Content`).
* `GET /api/summary` — Retrieve aggregated task statistics (`totalTasks`, `byStatus`, and `bySubject`).

## Data Processing & Visualization
The frontend queries `GET /api/summary` and renders two visual progress-bar panels with counts and percentages:
* **Summary by Status** — Counts tasks grouped by workflow stage (`TODO`, `IN_PROGRESS`, `DONE`).
* **Summary by Subject** — Counts tasks linked to each academic subject.

## References & AI Usage Disclosure
* Official documentation for Spring Boot, Spring Data JPA, Jakarta Bean Validation, and PostgreSQL.
* Code scaffolding, boilerplate structure, and documentation drafts were assisted by an AI tool and reviewed, adapted, and tested by both team members.