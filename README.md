# 📝 TaskManager

TaskManager est une API REST construite avec **Spring Boot**, conçue pour gérer des tâches de manière simple et efficace.  
Le projet sert également de support pour réviser plusieurs concepts clés :

- API REST propre et structurée
- Design Pattern **Builder**
- Sécurité avec **Spring Security + JWT**
- Observabilité (Actuator, logs, métriques)
- Tests unitaires et d’intégration

---

## 🚀 Fonctionnalités

- CRUD complet sur les tâches :
    - `GET /tasks`
    - `GET /tasks/{id}`
    - `POST /tasks`
    - `PUT /tasks/{id}`
    - `DELETE /tasks/{id}`
- Validation des données (`@Valid`)
- Gestion centralisée des erreurs (`@ControllerAdvice`)
- Logs structurés
- Sécurité JWT (en cours / à venir)
- Observabilité via Spring Boot Actuator

---

## 🧱 Architecture du projet

```
src/main/java
├── controller        → Endpoints REST
├── service           → Logique métier
├── repository        → Accès aux données (JPA)
├── domain/model      → Entités + Builder
├── dto               → Objets d’échange API
├── config            → Sécurité, Actuator, etc.
└── exception         → Exceptions custom + handler global
```
---

## 🏛️ Diagramme d’architecture

```mermaid
flowchart TD

    Client[Client REST<br/>Postman / Frontend] --> Controller[TaskController]

    Controller --> Service[TaskService]

    Service --> Repository[TaskRepository]

    Repository --> DB[(H2 Database)]

    Service --> Mapper[TaskMapper]

    subgraph Domain
        Task[Task Entity]
    end

    Mapper --> Task
    Service --> Exceptions[Custom Exceptions<br/>TaskNotFoundException]
    Controller --> ExceptionHandler[GlobalExceptionHandler]

    subgraph Observability
        Actuator[Spring Boot Actuator]
        Logs[Structured Logs + MDC]
    end

    Controller --> Actuator
    Service --> Logs
```

## 📐 Diagramme UML complet
```mermaid
classDiagram

    class Task {
        +Long id
        +String title
        +String description
        +boolean completed
        +Builder builder()
    }

    class TaskRequestDto {
        +String title
        +String description
        +boolean completed
    }

    class TaskResponseDto {
        +Long id
        +String title
        +String description
        +boolean completed
    }

    class TaskMapper {
        +Task toEntity(TaskRequestDto dto)
        +TaskResponseDto toDto(Task task)
    }

    class TaskRepository {
        <<interface>>
        +findAll()
        +findById(Long id)
        +save(Task task)
        +deleteById(Long id)
    }

    class TaskService {
        +List<TaskResponseDto> getAllTasks()
        +TaskResponseDto getTaskById(Long id)
        +TaskResponseDto createTask(TaskRequestDto dto)
        +TaskResponseDto updateTask(Long id, TaskRequestDto dto)
        +void deleteTask(Long id)
    }

    class TaskController {
        +GET /tasks
        +GET /tasks/{id}
        +POST /tasks
        +PUT /tasks/{id}
        +DELETE /tasks/{id}
    }

    class TaskNotFoundException {
        +TaskNotFoundException(String message)
    }

    class GlobalExceptionHandler {
        +handleTaskNotFound(TaskNotFoundException)
        +handleValidationErrors(MethodArgumentNotValidException)
    }

    TaskController --> TaskService
    TaskService --> TaskRepository
    TaskService --> TaskMapper
    TaskMapper --> Task
    TaskService --> TaskNotFoundException
    TaskController --> GlobalExceptionHandler
```
___

## 🗄️ Base de données
Le projet utilise H2 en mémoire pour le développement.

Console H2 disponible à :

```Code
/h2-console
```

___

## 🔐 Sécurité (à venir)
- Authentification via JWT
- Endpoint  ```/auth/login ```
- Filtre JWT pour valider les requêtes
- Rôles et autorisations

___

## 📊 Observabilité
Grâce à Spring Boot Actuator, plusieurs endpoints sont disponibles :

- /actuator/health
- /actuator/info
- /actuator/metrics
- /actuator/loggers

___

## 🧪 Tests
- JUnit 5
- Mockito
- Tests d’intégration avec Spring Boot Test
- Tests de sécurité (401, 403, accès autorisé)
- Testcontainers (à venir)

___

▶️ Lancer le projet

```bash
mvn spring-boot:run
```
Ou via IntelliJ :
TaskManagerApplication → Run
