# Survey REST API Documentation

## Base URL
http://localhost:8080/api

## Endpoints

### 1. Create Survey Item
**Endpoint:** `POST /survey-items`  
**Description:** Creates new MCSA question  
**Request Body:**
```json
{
  "questionStem": "What is the capital of France?",
  "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
  "correctAnswer": 2
}
```
**Response:** `201 Created`
```json
{
  "id": "abc-123",
  "questionStem": "What is the capital of France?",
  "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
  "correctAnswer": 2,
  "_links": {
    "self": "/api/survey-items/abc-123"
  }
}
```
**Error Responses:**
- `400 Bad Request` - Invalid correct answer index or missing fields

---

### 2. Get All Survey Items
**Endpoint:** `GET /survey-items`  
**Description:** Retrieves all survey items  
**Response:** `200 OK`
```json
{
  "items": [
    {
      "id": "abc-123",
      "questionStem": "What is the capital of France?",
      "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
      "correctAnswer": 2
    }
  ],
  "total": 1,
  "_links": {
    "self": "/api/survey-items"
  }
}
```

---

### 3. Get Survey Item
**Endpoint:** `GET /survey-items/{itemId}`  
**Description:** Retrieves a specific survey item  
**Response:** `200 OK`
```json
{
  "id": "abc-123",
  "questionStem": "What is the capital of France?",
  "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
  "correctAnswer": 2,
  "_links": {
    "self": "/api/survey-items/abc-123"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey item doesn't exist

---

### 4. Create Survey
**Endpoint:** `POST /surveys`  
**Description:** Creates a new survey in CREATED state  
**Request Body:**
```json
{
  "name": "Geography Quiz"
}
```
**Response:** `201 Created`
```json
{
  "id": "survey-456",
  "name": "Geography Quiz",
  "state": "CREATED",
  "surveyItemIds": [],
  "_links": {
    "self": "/api/surveys/survey-456",
    "items": "/api/surveys/survey-456/items"
  }
}
```
**Error Responses:**
- `400 Bad Request` - Empty or missing name

---

### 5. Add Survey Item to Survey
**Endpoint:** `PUT /surveys/{surveyId}/items/{itemId}`  
**Description:** Adds existing item to survey (survey must be in CREATED state)  
**Request Body:** None  
**Response:** `200 OK`
```json
{
  "id": "survey-456",
  "name": "Geography Quiz",
  "state": "CREATED",
  "surveyItemIds": ["abc-123"],
  "_links": {
    "self": "/api/surveys/survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey or item doesn't exist
- `400 Bad Request` - Survey not in CREATED state or max items reached

---

### 6. Get All Surveys
**Endpoint:** `GET /surveys`  
**Description:** Retrieves all surveys  
**Response:** `200 OK`
```json
{
  "surveys": [
    {
      "id": "survey-456",
      "name": "Geography Quiz",
      "state": "COMPLETED",
      "surveyItemIds": ["item1", "item2"]
    }
  ],
  "total": 2,
  "_links": {
    "self": "/api/surveys"
  }
}
```

---

### 7. Get Survey with Items
**Endpoint:** `GET /surveys/{surveyId}`  
**Description:** Retrieves specific survey with all its items  
**Response:** `200 OK`
```json
{
  "id": "survey-456",
  "name": "Geography Quiz",
  "state": "COMPLETED",
  "items": [
    {
      "id": "item-1",
      "questionStem": "What is the capital of France?",
      "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
      "correctAnswer": 2
    }
  ],
  "_links": {
    "self": "/api/surveys/survey-456",
    "instances": "/api/survey-instances?surveyId=survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey doesn't exist

---

### 8. Create Survey Instance
**Endpoint:** `POST /survey-instances`  
**Description:** Creates instance of COMPLETED survey for a user  
**Request Body:**
```json
{
  "surveyId": "survey-456",
  "userName": "John Doe"
}
```
**Response:** `201 Created`
```json
{
  "id": "instance-789",
  "surveyId": "survey-456",
  "userName": "John Doe",
  "state": "CREATED",
  "surveyItemInstanceIds": ["item-inst-1", "item-inst-2"],
  "_links": {
    "self": "/api/survey-instances/instance-789",
    "survey": "/api/surveys/survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey doesn't exist
- `400 Bad Request` - Survey not in COMPLETED state

---

### 9. Answer Survey Item
**Endpoint:** `PUT /survey-instances/{instanceId}/items/{itemInstanceId}/answer`  
**Description:** Submit answer for a survey item instance  
**Request Body:**
```json
{
  "answerChoice": 2
}
```
**Response:** `200 OK`
```json
{
  "id": "item-inst-1",
  "surveyItemId": "item-1",
  "state": "COMPLETED",
  "answerChoice": 2,
  "isCorrect": true,
  "_links": {
    "self": "/api/survey-instances/instance-789/items/item-inst-1"
  }
}
```
**Error Responses:**
- `404 Not Found` - Instance or item not found
- `400 Bad Request` - Invalid answer choice or already answered

---

### 10. Get Survey Instances
**Endpoint:** `GET /survey-instances?state={state}`  
**Description:** Get all instances, optionally filtered by state  
**Query Parameters:**
- `state` (optional): CREATED, IN_PROGRESS, or COMPLETED
**Response:** `200 OK`
```json
{
  "instances": [
    {
      "id": "instance-789",
      "surveyId": "survey-456",
      "userName": "John Doe",
      "state": "IN_PROGRESS"
    }
  ],
  "total": 1,
  "_links": {
    "self": "/api/survey-instances?state=IN_PROGRESS"
  }
}
```
**Error Responses:**
- `400 Bad Request` - Invalid state value

---

### 11. Get Survey Instance with Items
**Endpoint:** `GET /survey-instances/{instanceId}`  
**Description:** Get specific instance with all item instances  
**Response:** `200 OK`
```json
{
  "id": "instance-789",
  "surveyId": "survey-456",
  "userName": "John Doe",
  "state": "IN_PROGRESS",
  "items": [
    {
      "id": "item-inst-1",
      "questionStem": "What is the capital of France?",
      "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
      "correctAnswer": 2,
      "answerChoice": null,
      "state": "NOT_COMPLETED"
    }
  ],
  "_links": {
    "self": "/api/survey-instances/instance-789",
    "survey": "/api/surveys/survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Instance doesn't exist

---

### 12. Delete Survey
**Endpoint:** `DELETE /surveys/{surveyId}`  
**Description:** Soft delete - marks survey as DELETED  
**Response:** `200 OK`
```json
{
  "message": "Survey deleted successfully",
  "surveyId": "survey-456"
}
```
**Error Responses:**
- `404 Not Found` - Survey doesn't exist

---

### 13. Complete Survey
**Endpoint:** `PUT /surveys/{surveyId}/complete`  
**Description:** Marks survey completed so instances can be created  
**Response:** `200 OK`
```json
{
  "id": "survey-456",
  "name": "Geography Quiz",
  "state": "COMPLETED",
  "surveyItemIds": ["abc-123"],
  "_links": {
    "self": "/api/surveys/survey-456",
    "create-instance": "/api/survey-instances"
  }
}
```
**Error Responses:**
- `400 Bad Request` - Survey not in CREATED state
- `404 Not Found` - Survey doesn't exist

---

### 14. Get Survey Instances by Survey
**Endpoint:** `GET /surveys/{surveyId}/instances`  
**Description:** Retrieves survey instances for a specific survey  
**Response:** `200 OK`
```json
{
  "instances": [
    {
      "id": "instance-789",
      "surveyId": "survey-456",
      "userName": "John Doe",
      "state": "IN_PROGRESS"
    }
  ],
  "total": 1,
  "_links": {
    "self": "/api/surveys/survey-456/instances",
    "survey": "/api/surveys/survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey doesn't exist

---

### 15. Get Survey Stats
**Endpoint:** `GET /stats`  
**Description:** Returns inventory counts and state breakdowns  
**Response:** `200 OK`
```json
{
  "surveyItems": 5,
  "surveys": 2,
  "surveyInstances": 1,
  "surveyItemInstances": 3,
  "surveyStates": {
    "CREATED": 0,
    "COMPLETED": 2,
    "DELETED": 0
  },
  "instanceStates": {
    "CREATED": 1,
    "IN_PROGRESS": 0,
    "COMPLETED": 0
  },
  "_links": {
    "self": "/api/stats",
    "surveys": "/api/surveys",
    "survey-items": "/api/survey-items"
  }
}
```

---

### 16. Get Survey Items by Survey
**Endpoint:** `GET /surveys/{surveyId}/items`  
**Description:** Retrieves only the items for a specific survey  
**Response:** `200 OK`
```json
{
  "items": [
    {
      "id": "item-1",
      "questionStem": "What is the capital of France?",
      "possibleAnswers": ["London", "Berlin", "Paris", "Madrid"],
      "correctAnswer": 2
    }
  ],
  "total": 1,
  "_links": {
    "self": "/api/surveys/survey-456/items",
    "survey": "/api/surveys/survey-456"
  }
}
```
**Error Responses:**
- `404 Not Found` - Survey doesn't exist

## Status Codes Summary
- `200 OK` - Successful GET, PUT, DELETE
- `201 Created` - Successful POST
- `400 Bad Request` - Invalid input or state
- `404 Not Found` - Resource not found
- `405 Method Not Allowed` - HTTP verb not supported

---

# V2 Admin/Student Workflow (PostgreSQL + JWT)

All V2 endpoints are under `/api/v2` and require JWT, except login/register and join.

## Teacher + Student Quickstart
1. Teacher login: `POST /api/v2/admin/login` → copy `token`.
2. Create survey: `POST /api/v2/surveys` with `Authorization: Bearer <JWT>`.
3. Add questions: `POST /api/v2/surveys/{surveyId}/questions`.
4. Create session: `POST /api/v2/sessions` → share `joinCode` + password.
5. Student join: `POST /api/v2/sessions/join` → copy student `token`.
6. Student load: `GET /api/v2/student/session`.
7. Student answers: `PUT /api/v2/student/answers/{questionId}`.

If “Create Session” fails, it usually means the teacher JWT is missing or invalid.

## Admin Auth

### Register Admin
**Endpoint:** `POST /api/v2/admin/register`  
**Request Body:**
```json
{
  "name": "Prof. Ada",
  "email": "ada@example.com",
  "password": "strong-password"
}
```
**Response:** `200 OK`
```json
{
  "token": "jwt-token",
  "role": "TEACHER",
  "id": "teacher-id"
}
```

### Login Admin
**Endpoint:** `POST /api/v2/admin/login`  
**Request Body:**
```json
{
  "email": "ada@example.com",
  "password": "strong-password"
}
```

---

## Survey Authoring (Admin)

### Create Survey
**Endpoint:** `POST /api/v2/surveys`  
**Headers:** `Authorization: Bearer <JWT>`  
**Request Body:**
```json
{
  "title": "Geography Quiz",
  "description": "World capitals"
}
```

### Add Question
**Endpoint:** `POST /api/v2/surveys/{surveyId}/questions`  
**Headers:** `Authorization: Bearer <JWT>`  
**Request Body:**
```json
{
  "questionStem": "Capital of India?",
  "possibleAnswers": ["Lucknow", "Delhi", "Mumbai", "Jaipur"],
  "correctAnswer": 1
}
```

---

## Sessions (Admin)

### Create Session
**Endpoint:** `POST /api/v2/sessions`  
**Headers:** `Authorization: Bearer <JWT>`  
**Request Body:**
```json
{
  "surveyId": "survey-id",
  "joinPassword": "student-pass"
}
```
**Response:** join code + join URL.

### List Participants
**Endpoint:** `GET /api/v2/sessions/{sessionId}/participants`  
**Headers:** `Authorization: Bearer <JWT>`  
**Response:** join time, answered count, score, and completion time.

---

## Student Flow

### Join Session
**Endpoint:** `POST /api/v2/sessions/join`  
**Request Body:**
```json
{
  "joinCode": "123456",
  "password": "student-pass",
  "studentName": "Riya"
}
```
**Response:** student JWT + participantId.

### Get Session (Student)
**Endpoint:** `GET /api/v2/student/session`  
**Headers:** `Authorization: Bearer <JWT>`  
**Response:** questions without correct answers.

### Answer Question (Student)
**Endpoint:** `PUT /api/v2/student/answers/{questionId}`  
**Headers:** `Authorization: Bearer <JWT>`  
**Request Body:**
```json
{
  "answerChoice": 0
}
```
