# 📝 TaskManager — Spring Boot REST API

TaskManager is a modern REST API built with **Spring Boot**, designed to manage tasks with a clean, secure, and well‑tested architecture.  
This project also serves as a learning platform to review and practice:

- Professional REST API design  
- Security with **Spring Security + JWT (access + refresh tokens)**  
- Observability (Actuator, logs, metrics, tracing)  
- Unit tests, MockMvc tests, and security tests  
- Builder design pattern  
- Clean code & Spring best practices  

---

# 🚀 Main Features

### ✔ Full Task Management (CRUD)
- `GET /tasks`  
- `GET /tasks/{id}`  
- `POST /tasks`  
- `PUT /tasks/{id}`  
- `DELETE /tasks/{id}`  

### ✔ Complete JWT Authentication
- `POST /auth/login` → generates access + refresh token  
- `POST /auth/refresh` → generates a new access token  
- `GET /auth/me` → returns the authenticated user  

### ✔ Security
- Custom JWT filter (`JwtAuthenticationFilter`)  
- `UserDetailsService` backed by `UserRepository`  
- Stateless API (no sessions)  
- BCrypt password hashing  

### ✔ Observability
- Spring Boot Actuator  
- Custom metrics (Micrometer)  
- OpenTelemetry tracing (spans in service layer)  
- Structured logs  

### ✔ Testing
- Unit tests (services, business rules)  
- MockMvc tests (controllers)  
- Security tests (403, 401, valid/invalid token)  
- Mapping tests (ArgumentCaptor)  

---

# 🧱 Project Architecture

```
src/main/java
├── controller          → REST endpoints (TaskController, AuthController)
├── service             → Business logic (TaskService, JwtService)
├── security            → JWT Filter, SecurityConfig, UserDetailsService
├── repository          → Data access (JPA)
├── domain/model        → Entities (Task, User) + Builder
├── dto                 → API request/response objects
├── mapper              → Entity ↔ DTO mapping
└── exception           → Custom exceptions + global handler
```

---

# 🏛️ Architecture Diagram (Simplified)

```mermaid
flowchart TD

    Client[REST Client<br/>Postman / Frontend] --> AuthController
    Client --> TaskController

    AuthController --> AuthService[AuthenticationManager + JwtService]
    AuthService --> UserRepository

    TaskController --> TaskService
    TaskService --> TaskRepository
    TaskService --> TaskMapper

    subgraph Security
        JwtFilter[JwtAuthenticationFilter]
        SecurityConfig
        UserDetailsService
    end

    Client --> JwtFilter
    JwtFilter --> JwtService

    subgraph Observability
        Actuator
        Metrics[Micrometer Metrics]
        Tracing[OpenTelemetry Spans]
    end

    TaskService --> Metrics
    TaskService --> Tracing
```

---

# 🔐 Security & JWT

### 🔸 Login (`POST /auth/login`)
- Authenticates username/password via `AuthenticationManager`
- Returns:
  - `accessToken` (15 minutes)
  - `refreshToken` (7 days)

### 🔸 Refresh (`POST /auth/refresh`)
- Validates the refresh token
- Returns a new access token

### 🔸 Me (`GET /auth/me`)
- Returns the authenticated user (from SecurityContext)

### 🔸 JWT Filter
- Extracts token from `Authorization: Bearer ...`
- Validates signature
- Loads user via `UserDetailsService`
- Populates the `SecurityContext`

---

# 🧪 Testing

### ✔ Unit Tests
- TaskServiceTest  
- JwtServiceTest  
- Business rules  
- Exceptions  
- Metrics + spans  

### ✔ MockMvc Tests
- TaskControllerTest  
- AuthControllerTest  
- JSON validation  
- DTO → Service mapping  

### ✔ Security Tests
- TaskControllerSecurityTest  
- Missing token → 403  
- Invalid token → 403  
- Valid token → 200  

### ✔ Integration Tests (coming soon)
- Testcontainers  
- PostgreSQL  

---

# 📊 Observability

### ✔ Actuator Endpoints
- `/actuator/health`  
- `/actuator/info`  
- `/actuator/metrics`  
- `/actuator/loggers`  

### ✔ Micrometer Metrics
- Counter: `task.created.count`

### ✔ OpenTelemetry
- Spans inside TaskService  
- Distributed tracing (if OTEL agent enabled)

---

# 🗄️ Database

The project uses **H2 in-memory** for development.

H2 console:

```
/h2-console
```

---

# ▶️ Running the Project

### Using Maven

```bash
mvn spring-boot:run
```

### Using IntelliJ
Run `TaskManagerApplication`.

---

# 📦 Running Tests

### Run all tests

```bash
mvn test
```

### Run only unit tests

```bash
mvn -Dtest=*ServiceTest test
```

### Run only MockMvc tests

```bash
mvn -Dtest=*ControllerTest test
```

---

# 🧰 Technologies Used

- Java 21  
- Spring Boot 3  
- Spring Security  
- JWT (JJWT 0.12.x)  
- H2 Database  
- JPA / Hibernate  
- Micrometer  
- OpenTelemetry  
- JUnit 5  
- Mockito  
- MockMvc  

---

# 📚 Coming Next

- Testcontainers (PostgreSQL)  
- GitHub Actions CI  
- OpenAPI / Swagger documentation  
- Pagination & sorting  

---

# 🎉 Conclusion

TaskManager is a complete, modern, secure, and well‑tested API built with Spring Boot.  
It serves both as a functional project **and** as an advanced learning resource.
