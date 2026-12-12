# AGENTS.md

## Project overview

- Java 25 Spring Boot 4.2 application
- Gradle build using `gradlew.bat` on Windows
- REST API for employee CRUD operations
- H2 in-memory database
- Spring Data JPA and Bean Validation
- JUnit 5 and Mockito tests

## Source layout

- `src/main/java/com/suhail/employee/entity/` - JPA entities
- `src/main/java/com/suhail/employee/repository/` - Spring Data repositories
- `src/main/java/com/suhail/employee/service/` - business logic
- `src/main/java/com/suhail/employee/controller/` - REST controllers
- `src/main/java/com/suhail/employee/exception/` - exceptions and global handling
- `src/main/java/com/suhail/employee/dao/` - additional DAO interface
- `src/test/java/com/suhail/employee/` - unit and MVC tests

## Development conventions

- Keep controllers thin; place business rules in `EmployeeService`.
- Use constructor injection rather than field injection.
- Add Bean Validation constraints to request entities and use `@Valid` in controller methods.
- Map domain exceptions through `GlobalExceptionHandler`.
- Preserve existing package and naming conventions.
- Add or update JUnit and Mockito tests for every CRUD or validation behavior change.

## Commands

Run tests:

```powershell
.\gradlew.bat test
```

Run the application:

```powershell
.\gradlew.bat bootRun
```

The API is available at `http://localhost:8080` by default.
