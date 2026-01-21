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

### 2. Create Survey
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

### 3. Add Survey Item to Survey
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

### 4. Get All Surveys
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

### 5. Get Survey with Items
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

### 6. Create Survey Instance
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

### 7. Answer Survey Item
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

### 8. Get Survey Instances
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

### 9. Get Survey Instance with Items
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

### 10. Delete Survey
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

## Status Codes Summary
- `200 OK` - Successful GET, PUT, DELETE
- `201 Created` - Successful POST
- `400 Bad Request` - Invalid input or state
- `404 Not Found` - Resource not found
- `405 Method Not Allowed` - HTTP verb not supported