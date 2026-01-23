# Testing Guide

This project has both V1 (in-memory) and V2 (PostgreSQL/JWT) flows. The tests cover:

## Unit + service tests
- `SurveyServiceTests` exercises the V1 service layer (survey items, survey state, instance lifecycle).
- `SurveyV2ServiceTests` exercises the V2 service layer (teacher auth, survey creation, session join, answering).
- `SurveyModelTests`, `SurveyInstanceModelTests`, `SurveyItemInstanceModelTests` cover model state machines and error branches.
- `JwtServiceTests` validates JWT generation/claims parsing.
- `InMemoryRepositoryTests` validates repository storage, stats, and delete behavior.

## API/controller regression tests
- `SurveyControllerTests` covers core V1 endpoints and stats.
- `SurveyItemControllerEdgeTests`, `SurveyControllerEdgeTests`, `SurveyAnalyticsControllerTests`, and
  `ApiRootControllerTests` cover error handling, bad inputs, and root/analytics endpoints.
- `SurveyV2ControllerTests` exercises the V2 REST flow end-to-end:
  - teacher register/login
  - survey creation + add question
  - session creation + student join
  - student session load + answer
  - teacher participants lookup

## How to run
```bash
./gradlew test
```

## Coverage report
```bash
./gradlew test jacocoTestReport
```
Open `build/reports/jacoco/test/html/index.html`.

## Notes
- V2 tests use an in-memory H2 database (PostgreSQL compatibility mode) and **do not** run Flyway.
- JWT secret is overridden for tests.

## Troubleshooting builds
- If you see a Gradle wrapper `.lck` access error, close any running Gradle/IDE builds and delete the lock file:
  - `C:\Users\<you>\.gradle\wrapper\dists\gradle-8.10-bin\...\gradle-8.10-bin.zip.lck`
