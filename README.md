# Survey REST :: Cloud-Native Survey Management

Survey REST is a cloud-ready survey platform built with Spring Boot. It supports two modes:

- V1 (in-memory): fast, demo-friendly REST API with in-memory storage.
- V2 (PostgreSQL + JWT): production-style flow with teachers, students, sessions, and secured APIs.

The app ships with a terminal-style UI at `/` and a full OpenAPI/Swagger spec at `/swagger-ui.html`.

---

## 1) What this product does

Use this system to:
- Create reusable survey items (questions).
- Assemble surveys from items.
- Launch survey instances for users.
- Collect answers and compute scores.
- Run teacher/student sessions with join codes (V2).

---

## 2) Architecture (high level)

V1 flow (in-memory):
- Controllers -> Service -> InMemoryRepository -> Models/DTOs

V2 flow (Postgres + JWT):
- Controllers -> Service -> JPA Repositories -> PostgreSQL
- JWT filter secures teacher/student routes

UI:
- Static HTML/CSS/JS served by Spring Boot at `/`
- UI calls V1 or V2 API endpoints via REST

---

## 3) Security model (V2)

- Teacher/Admin:
  - Register / login
  - Gets JWT with role `TEACHER`
  - Can create surveys, add questions, start sessions, view participants

- Student:
  - Joins with join code + password
  - Gets JWT with role `STUDENT`
  - Can load session and submit answers

Student APIs never expose correct answers.

---

## 4) Use cases

- Instructor builds a quiz from reusable questions.
- Instructor starts a session and shares join code/password.
- Students join and answer in real time.
- Instructor checks participant status, scores, and completion.

---

## 5) Tech stack

- Java 17
- Spring Boot 3.3.x
- Spring Web (REST)
- Spring Data JPA
- Spring Security + JWT
- Flyway (DB migrations)
- PostgreSQL (V2)
- OpenAPI / Swagger UI
- Docker + Docker Compose
- HTML/CSS/JS UI

---

## 6) Domain model (V1)

- SurveyItem: immutable multiple-choice question
- Survey: list of item IDs (max 5), state machine
- SurveyInstance: user attempt of a survey
- SurveyItemInstance: answer state for each item

States:
- Survey: `CREATED`, `COMPLETED`, `DELETED`
- SurveyInstance: `CREATED`, `IN_PROGRESS`, `COMPLETED`
- SurveyItemInstance: `NOT_COMPLETED`, `COMPLETED`

---

## 7) DTOs and controllers

V1 Controllers:
- `SurveyItemController` -> create/list/get survey items
- `SurveyController` -> surveys, instances, answer items
- `SurveyAnalyticsController` -> stats
- `ApiRootController` -> `/api` metadata

V1 DTOs:
- `CreateSurveyItemRequest`, `CreateSurveyRequest`, `CreateSurveyInstanceRequest`
- `SurveyItemResponse`, `SurveyResponse`, `SurveyInstanceResponse`
- `SurveyItemsListResponse`, `SurveyListResponse`, `SurveyInstancesListResponse`
- `SurveyWithItemsResponse`, `SurveyInstanceWithItemsResponse`, `SurveyStatsResponse`

V2 Controllers:
- `AdminAuthController` -> teacher register/login
- `SurveyAdminController` -> create survey + add questions
- `SessionController` -> create session + participants + join
- `StudentController` -> student session + answers

V2 DTOs:
- Auth: `AdminAuthRequest`, `AuthResponse`
- Surveys: `CreateSurveyRequestV2`, `SurveyResponseV2`, `SurveyDetailResponseV2`
- Questions: `AddQuestionRequestV2`, `SurveyQuestionResponseV2`
- Sessions: `CreateSessionRequestV2`, `SessionResponseV2`, `JoinSessionRequest`, `JoinSessionResponse`
- Students: `StudentSessionResponse`, `StudentQuestionResponse`
- Answers: `AnswerQuestionRequestV2`, `AnswerResultResponseV2`

---

## 8) API + UI

Base URLs:
- V1 API: `http://localhost:8080/api`
- V2 API: `http://localhost:8080/api/v2`
- Swagger: `http://localhost:8080/swagger-ui.html`
- UI: `http://localhost:8080/`

Docs:
- API docs: `docs/API_Documentation.md`
- Deployment: `docs/DEPLOYMENT.md`
- Tests: `docs/TESTING.md`

---

## 9) Quickstart (local)

```bash
./gradlew build
./gradlew bootRun
```

Open:
- UI: http://localhost:8080/
- API: http://localhost:8080/api

---

## 10) V2 Quickstart (Postgres + JWT)

```bash
SPRING_PROFILES_ACTIVE=v2 \
DB_URL=jdbc:postgresql://localhost:5432/survey_rest \
DB_USER=survey_user \
DB_PASSWORD=survey_pass \
JWT_SECRET=change-this-secret-change-this-secret \
./gradlew bootRun
```

### Demo seed data (V2)
- Teacher login: `demo@school.edu` / `demo1234`
- Session join code: `123456`
- Session join password: `classroom`

---

## 11) Docker Compose (V2 stack)

```bash
docker compose up --build
```

Then open:
- UI: http://localhost:8080/
- V2 API: http://localhost:8080/api/v2

---

## 12) Testing + coverage

```bash
./gradlew test
./gradlew test jacocoTestReport
```

Coverage report:
`build/reports/jacoco/test/html/index.html`

See `docs/TESTING.md` for test intent and suite breakdown.

---

## 13) Deployment

See `docs/DEPLOYMENT.md` for Docker, Render, Netlify, and IBM Cloud steps.

---

## 14) License

This project is licensed under the MIT License. See `LICENSE`.
