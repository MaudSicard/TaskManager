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
 * Rest controller with all paths about task entity.
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    /**
     * Path called to create a new task using dto.
     * @param request TaskRequest
     * @return TaskResponse
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskCreateRequest request) {
        return service.create(request);
    }

    /**
     * Path called to get all tasks.
     * @return List of TaskResponse
     */
    @GetMapping
    public List<TaskResponse> getAll() {
        return service.getAll();
    }

    /**
     * Path called to get a task by its id.
     * @param id task UUID
     * @return TaskResponse
     */
    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable UUID id) {;
        return service.getById(id);
    }

    /**
     * Path called to update a task using dto
     * @param id task UUID
     * @param request TaskRequest
     * @return TaskResponse
     */
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable UUID id, @Valid @RequestBody TaskUpdateRequest request) {
        return service.update(id, request);
    }

    /**
     * Path called to delete a task.
     * @param id task UUID
     * @return ResponseEntity
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
