# TaskFlow — Task Management REST API

A backend REST API built with **Java 17 + Spring Boot 3**, demonstrating:
- OOP design (Entity, Service, Repository, Controller layers)
- Java Collections Framework (HashMap, ConcurrentHashMap, ArrayList, LinkedHashMap, EnumMap)
- Multithreading (ExecutorService, Future, ConcurrentHashMap for thread-safe cache)
- Exception Handling (custom exceptions, @RestControllerAdvice global handler)
- REST API best practices (proper HTTP methods, status codes, validation)
- JPA / SQL integration (Spring Data JPA + H2 / MySQL)

---

## How to Run

```bash
# Clone and run
cd taskflow
mvn spring-boot:run

# App starts at http://localhost:8080
# H2 Console at http://localhost:8080/h2-console
```

---

## API Endpoints

| Method | Endpoint                  | Description                        |
|--------|---------------------------|------------------------------------|
| POST   | /api/tasks                | Create a new task                  |
| GET    | /api/tasks                | Get all tasks (sorted by priority) |
| GET    | /api/tasks/{id}           | Get task by ID                     |
| PUT    | /api/tasks/{id}           | Update a task                      |
| DELETE | /api/tasks/{id}           | Delete a task                      |
| GET    | /api/tasks/filter?status= | Filter by status or priority       |
| GET    | /api/tasks/summary        | Stats grouped by status & priority |
| POST   | /api/tasks/bulk-done      | Bulk mark tasks DONE (threaded)    |

---

## Sample Requests

### Create Task
```json
POST /api/tasks
{
  "title": "Fix login bug",
  "description": "Session token expires too early",
  "priority": "HIGH",
  "assignedTo": "Gayathri"
}
```

### Bulk Mark Done (uses Multithreading internally)
```json
POST /api/tasks/bulk-done
[1, 2, 3]
```

### Summary Response (HashMap aggregation)
```json
GET /api/tasks/summary
{
  "totalTasks": 5,
  "byStatus": { "TODO": 2, "IN_PROGRESS": 2, "DONE": 1 },
  "byPriority": { "LOW": 1, "MEDIUM": 2, "HIGH": 2 },
  "cachedPriorities": 5
}
```

---

## Key Technical Highlights

### Multithreading
- `ExecutorService` with a fixed thread pool of 4 processes bulk updates concurrently
- `ConcurrentHashMap` used as a thread-safe priority cache for O(1) lookups
- `Future<T>` used to collect results from async threads

### Collections Framework
- `ArrayList` for task lists with custom `Comparator` chaining for sorting
- `ConcurrentHashMap` for thread-safe cache
- `LinkedHashMap` for ordered summary responses
- `EnumMap` for priority grouping (memory-efficient)

### Exception Handling
- Custom `TaskNotFoundException` for clean error semantics
- `@RestControllerAdvice` global handler catches all exception types
- Validation errors from `@Valid` are caught and returned with clear messages

---

## Tech Stack
- Java 17
- Spring Boot 3.2
- Spring Data JPA
- H2 (in-memory, swappable to MySQL)
- Maven
