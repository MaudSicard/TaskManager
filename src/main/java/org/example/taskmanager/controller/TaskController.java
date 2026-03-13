package org.example.taskmanager.controller;

import jakarta.validation.Valid;
import org.example.taskmanager.dto.TaskCreateRequest;
import org.example.taskmanager.dto.TaskResponse;
import org.example.taskmanager.dto.TaskUpdateRequest;
import org.example.taskmanager.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller responsible for exposing all HTTP endpoints related to Task management.
 * This class acts strictly as an entry point for HTTP requests:
 *  - It performs request validation (@Valid)
 *  - It delegates all business logic to TaskService
 *  - It converts HTTP semantics (status codes, request bodies, path variables)
 *    into service-layer calls
 * No business logic should be implemented here — this keeps the controller thin,
 * testable, and aligned with the Single Responsibility Principle.
 * Error handling:
 * All exceptions thrown by this controller (e.g., task not found, validation errors,
 * business rule violations) are not handled here directly. Instead, they are intercepted
 * and processed by a global @ControllerAdvice, which translates them into consistent
 * HTTP error responses.
 * This keeps the controller thin and focused on request/response mapping,
 * while ensuring uniform error formatting across the entire API.
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    /**
     * Constructor injection ensures immutability and facilitates testing.
     */
    public TaskController(TaskService service) {
        this.service = service;
    }

    /**
     * Creates a new task from the provided DTO.
     * HTTP semantics:
     *  - POST is used to create a new resource
     *  - @ResponseStatus(CREATED) ensures the API returns 201 instead of 200
     * Validation:
     *  - @Valid triggers bean validation on TaskCreateRequest
     * @param request DTO containing the fields required to create a task
     * @return The created task, mapped to a TaskResponse DTO
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskCreateRequest request) {
        return service.create(request);
    }

    /**
     * Retrieves all tasks stored in the system.
     * This endpoint is intentionally simple: it returns a list of DTOs
     * without pagination. Pagination could be added later if the dataset grows.
     * @return List of TaskResponse DTOs
     */
    @GetMapping
    public List<TaskResponse> getAll() {
        return service.getAll();
    }

    /**
     * Retrieves a single task by its unique identifier.
     * Path variable:
     *  - UUID ensures strong uniqueness and avoids guessable IDs
     * Error handling:
     *  - If the task does not exist, the service layer throws a custom exception
     *    which is handled globally by an @ControllerAdvice (not shown here)
     * @param id Unique identifier of the task
     * @return TaskResponse DTO representing the task
     */
    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    /**
     * Updates an existing task.
     * HTTP semantics:
     *  - PUT is idempotent: calling this endpoint multiple times with the same body
     *    results in the same final state
     * Validation:
     *  - @Valid ensures the update request respects constraints
     * Business logic:
     *  - The service layer checks whether the task exists
     *  - If not, it throws a NotFound exception
     * @param id Identifier of the task to update
     * @param request DTO containing the updated fields
     * @return Updated TaskResponse DTO
     */
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable UUID id, @Valid @RequestBody TaskUpdateRequest request) {
        return service.update(id, request);
    }

    /**
     * Deletes a task by its ID.
     * HTTP semantics:
     *  - DELETE should return 204 No Content when the deletion succeeds
     *  - The method returns ResponseEntity<Void> to explicitly control the response
     * Error handling:
     *  - If the task does not exist, the service layer throws a NotFound exception
     * @param id Identifier of the task to delete
     * @return 204 No Content response
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
