# Laboratory Work No. 12 — Testing Spring Applications

## Student Information

- Student: Mautkan Nurbolat
- Group: 2405IS
- University: International Information Technology University
- Course: RWPSF 3305 — Web Application Development with Spring Framework
- Lecturer: Yemberdiyeva Aknur
- Date: November 26, 2026

## Project Description

A Spring Boot REST API for task management, demonstrating unit testing, Mockito, MVC slice testing, persistence testing, HTTP-level testing, PostgreSQL integration testing, and code coverage analysis.

## Technologies

- Java 25
- Spring Boot 3.5.16
- Maven Wrapper
- Spring Data JPA
- H2 Database
- PostgreSQL 16
- JUnit 5
- Mockito
- MockMvc
- TestRestTemplate
- Testcontainers
- Docker Desktop
- JaCoCo 0.8.14

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/tasks | Create a task |
| GET | /api/tasks | Retrieve all tasks |
| GET | /api/tasks/{id} | Retrieve a task by ID |
| PATCH | /api/tasks/{id} | Update completion status |
| DELETE | /api/tasks/{id} | Delete a task |
| GET | /api/tasks?page=0&size=10 | Retrieve paginated tasks |

Pagination supports sorting by id, title, completed, and createdAt in ascending or descending order.

## Running the Application

```powershell
.\mvnw.cmd spring-boot:run
```

The application is available at http://localhost:8080/api/tasks.

## Running Tests

Start Docker Desktop before running the complete test suite.

### All Tests

```powershell
.\mvnw.cmd clean test
```

### Unit Tests and Mockito

```powershell
.\mvnw.cmd test "-Dtest=TaskServiceTest"
```

### MVC Slice Tests

```powershell
.\mvnw.cmd test "-Dtest=TaskControllerTest"
```

### Persistence Slice Tests

```powershell
.\mvnw.cmd test "-Dtest=TaskRepositoryTest"
```

### HTTP-Level Tests

```powershell
.\mvnw.cmd test "-Dtest=TaskHttpTest"
```

### PostgreSQL Integration Tests

```powershell
.\mvnw.cmd test "-Dtest=TaskIntegrationTest"
```

### Pagination and Sorting Tests

```powershell
.\mvnw.cmd test "-Dtest=TaskPaginationTest"
```

## HTTP Testing Compatibility

Spring Boot 3.5 uses Spring Framework 6.2, which does not provide RestTestClient. Therefore, TestRestTemplate is used to perform real HTTP requests against an embedded server running on a random port.

## Code Coverage

Generate the JaCoCo report:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd jacoco:report
```

Report location: `target/site/jacoco/index.html`

## Final Results

| Metric | Result |
|---|---:|
| Total tests | 40 |
| Passed | 40 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Instruction coverage | 98% |
| Line coverage | 97.62% |
| Branch coverage | 100% |
| TaskService coverage | 100% |
| TaskController coverage | 100% |

## Conclusion

All nine laboratory tasks and the additional pagination and sorting challenge were implemented successfully. The complete test suite passed without failures or errors. PostgreSQL integration tests run in Docker containers independently of a locally installed PostgreSQL database. JaCoCo demonstrates high code coverage and complete coverage of the application's conditional branches.