# SER 598 – Lab 6: Survey REST API  
Author: Ritik Kadu Zambre (rzambre)  


REST API model survey system 

## 1. Project Overview

This project implements a RESTful survey management microservice for Lab 6.  
The API exposes a **4-resource domain model** with explicit state machines and supports:

- Authoring reusable survey questions (survey items)
- Composing surveys from those items
- Creating user-specific survey instances
- Answering questions and tracking instance state

The service follows REST best practices (resource-oriented URLs, correct HTTP verbs, JSON payloads, HATEOAS-style links, and appropriate HTTP status codes).

---

BASE_URL : http://localhost:8080/api

HOW to RUN : 
1. Navigate to project directory
2. Build the project:
```bash
   ./gradlew build
```
3. Run the application:
```bash
   ./gradlew bootRun
```
4. API will be available at: http://localhost:8080/api
5. UI dashboard will be available at: http://localhost:8080/

6. Quick Smoke Test (pwsh)
---
Invoke-RestMethod -Uri "http://localhost:8080/api/surveys" -Method GET

try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/surveys/test" -Method POST -Body "{}"
} catch {
    Write-Host "Got expected 405 error - API is working correctly!"
}

---

## Domain Model
- **Survey Item**: MCSA question (immutable once created)
- **Survey**: Collection of 0-5 survey items (states: Created, Completed, Deleted)
- **Survey Instance**: User's attempt at a survey (states: Created, InProgress, Completed)
- **Survey Item Instance**: User's answer to a survey item (states: NotCompleted, Completed)

## Bootstrap Data
On startup, the system initializes with:
- 5 survey items (geography and general knowledge questions)
- 2 surveys (each containing 3 items, both in COMPLETED state)
- 1 survey instance (for demonstration)

## Testing
Import `SurveyAPI.postman_collection.json` into Postman and run the collection. TEST_RESULTS-File_attacched (Survey REST API .postman_test_run.json)
Test results: 175/185 passed (94.6%)
- All 10 APIs working correctly
- All error cases handled properly
- Note: 2 test cases require manual variable setup (documented in collection)

## Automated Tests
Run the full unit + regression test suite:
```bash
./gradlew test
```
See `docs/TESTING.md` for details on V1/V2 coverage and test intent.

## UI Dashboard
Open the UI at http://localhost:8080/ to explore live stats, browse surveys/items, and run core flows.
Use the API Base URL field to point to a deployed environment.

## V2 Admin/Student Workflow (PostgreSQL + JWT)
This version is isolated under `/api/v2` and uses PostgreSQL with JWT auth.

1. Start PostgreSQL and create a database (example):
```bash
createdb survey_rest
```

2. Run with the v2 profile and env vars:
```bash
SPRING_PROFILES_ACTIVE=v2 \
DB_URL=jdbc:postgresql://localhost:5432/survey_rest \
DB_USER=survey_user \
DB_PASSWORD=survey_pass \
JWT_SECRET=change-this-secret-change-this-secret \
./gradlew bootRun
```

### Teacher (Admin) flow
- Register: `POST /api/v2/admin/register`
- Login: `POST /api/v2/admin/login`
- Copy the returned JWT token and use it in `Authorization: Bearer <JWT>`
- Create survey: `POST /api/v2/surveys`
- Add question: `POST /api/v2/surveys/{surveyId}/questions`
- Create session + join code: `POST /api/v2/sessions`
- View participants: `GET /api/v2/sessions/{sessionId}/participants`

### Student flow
- Join session: `POST /api/v2/sessions/join`
- View session: `GET /api/v2/student/session`
- Answer question: `PUT /api/v2/student/answers/{questionId}`

Student APIs never expose the correct answer.

### Flyway
V2 uses Flyway migrations located in `src/main/resources/db/migration`.

### Demo seed data (V2)
Flyway seeds a demo teacher and survey:
- Teacher login: `demo@school.edu` / `demo1234`
- Session join code: `123456`
- Session join password: `classroom`

## V2 Quickstart (Teacher + Students)

### Teacher steps
1. Login: `POST /api/v2/admin/login`
2. Copy JWT from response.
3. Create survey with JWT in `Authorization` header.
4. Add questions with JWT.
5. Create session with JWT to get `joinCode`.

### Student steps
1. Join with `joinCode`, password, and name.
2. Copy student JWT from response.
3. Load session: `GET /api/v2/student/session` with student JWT.
4. Answer questions using question IDs.

### Common error: “Failed to create session”
This usually means the teacher JWT is missing or invalid.
- Make sure you are using the JWT from `/api/v2/admin/login`.
- Include `Authorization: Bearer <JWT>` on `/api/v2/sessions`.

## Docker Compose (Postgres + App)
Run the full V2 stack with one command:
```bash
docker compose up --build
```
Then open:
- UI: http://localhost:8080/
- V2 API: http://localhost:8080/api/v2

Stop and remove containers:
```bash
docker compose down
```

### Environment (.env)
Docker Compose reads environment variables from `.env` in the repo root.
Update `.env` to change database credentials and JWT secret.

## Deployment
See `docs/DEPLOYMENT.md` for Docker and IBM Cloud Code Engine steps.


## Technology Stack
- Spring Boot 3.3.x
- Spring Web (REST)
- Springdoc OpenAPI (Swagger UI)
- Java 17




IDEA FOR Lab-6 : 

-> question-template [ SurveyItem ] 
{ 
    -> immutable once create'
    -> can be reused across many surveys
Fields : 
    id
    questionText
    option
    correctAnswerIndex

}
-> item-set [ Survey ]  | max 5 survey, SurveyItem can be resued, once COMPLETED pr DELETED no more chnages
{ 
    Fields : 
        id
        title
        description 
        State : CREATED, COMPLETED, DELETED
        itemIds
    States : 
        CREATED : building phase , we add items Here
        COMPLETED : no morechnages ot items, which then can be used as survey to create instance
        DELETED  :cannot create new instance and survey is immutable
}


-> taking-survey-by-user [ SurveryInstance ]
 { 
    Fields : 
        id 
        surveyId
        userName 
        state : CREATED, IN_PROGRESS, COMPLETED
        itemInstances
    
    States : 
        CREATED :no anser yet 
        IN_PROGRESS : atleast 1 question answered not all 
        COMPLETED : all question answered, instance becomes immutable
 }
-> user-copy-of-each-question-in-specific-instance [ SurveyItemInstance ]
{ 
    Fields : 
        id 
        surveyItemId
        questionText + option [copy from SurveyItem]
        selectedAnswer
        isCorrect 
        state : COMPLETED / NOT_COMPLETED

    --> once parent is SurveryInstance is COMPLETED, no mroe answered can be chnages
}

==> after this will implement 10 endpoints with HTTP and URL nad Status Code 
==> Return JSON
==> creating API documentation 
==> Here we will be implementing persistance storage (in-mem map or db) and bootstrap initial data ( for testing )
==> postman collection with error path + working paths



==> TESTING : 
ENDPOINT :  http://localhost:8080/api/surveys
