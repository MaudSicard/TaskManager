package org.example.taskmanager.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.example.taskmanager.domain.model.Task;
import org.example.taskmanager.dto.TaskCreateRequest;
import org.example.taskmanager.dto.TaskResponse;
import org.example.taskmanager.dto.TaskUpdateRequest;
import org.example.taskmanager.exception.InvalidDeadlineException;
import org.example.taskmanager.exception.TaskAlreadyCompletedException;
import org.example.taskmanager.exception.TaskNotFoundException;
import org.example.taskmanager.mapper.TaskMapper;
import org.example.taskmanager.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Core business service responsible for managing tasks.
 * Responsibilities:
 * - Apply business rules (validation, domain logic)
 * - Interact with the repository layer for persistence
 * - Convert between entities and DTOs using the mapper
 * - Emit logs, metrics (Micrometer) and traces (OpenTelemetry)
 */
@Service
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;
    private final MeterRegistry meterRegistry;

    /** OpenTelemetry tracer used to create spans */
    private final Tracer tracer;

    /** Counter metric: counts how many tasks have been created */
    private final Counter taskCreatedCounter;

    /** Timer metrics: measure execution time of service methods */
    private final Timer getAllTimer;
    private final Timer createTimer;
    private final Timer updateTimer;
    private final Timer deleteTimer;

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    public TaskService(TaskRepository repository,
                       TaskMapper mapper,
                       MeterRegistry meterRegistry,
                       Tracer tracer) {

        this.repository = repository;
        this.mapper = mapper;
        this.meterRegistry = meterRegistry;
        this.tracer = tracer;

        // Counter: increments each time a task is created
        this.taskCreatedCounter = Counter.builder("task.created.count")
                .description("Number of tasks created")
                .tag("service", "task")
                .register(meterRegistry);

        // Timers: measure execution time of service methods
        this.getAllTimer = Timer.builder("task.getAll.time")
                .description("Time to fetch all tasks")
                .tag("service", "task")
                .register(meterRegistry);

        this.createTimer = Timer.builder("task.create.time")
                .description("Time to create a task")
                .tag("service", "task")
                .register(meterRegistry);

        this.updateTimer = Timer.builder("task.update.time")
                .description("Time to update a task")
                .tag("service", "task")
                .register(meterRegistry);

        this.deleteTimer = Timer.builder("task.delete.time")
                .description("Time to delete a task")
                .tag("service", "task")
                .register(meterRegistry);
    }

    /** Gauge metric: tracks the number of tasks stored in the database */
    @PostConstruct
    public void registerTaskCountGauge() {
        Gauge.builder("task.count", repository, CrudRepository::count)
                .description("Number of tasks stored in database")
                .tag("service", "task")
                .register(meterRegistry);
    }

    /**
     * Creates a new task from a DTO.
     * Includes:
     * - business validation
     * - persistence
     * - metric increment
     * - execution time measurement
     * - OpenTelemetry span for tracing
     */
    public TaskResponse create(TaskCreateRequest request) {

        // 🌟 Create a span for tracing this business operation
        Span span = tracer.spanBuilder("task.create").startSpan();
        span.setAttribute("task.title", request.title());
        span.setAttribute("task.deadline", request.deadline().toString());

        try {
            return createTimer.record(() -> {
                log.info("Creating a new task with title '{}'", request.title());

                validateDeadline(request.deadline());

                Task task = mapper.toEntity(request);
                repository.save(task);

                taskCreatedCounter.increment();

                log.debug("Task saved: {}", task);

                return mapper.toResponse(task);
            });
        } finally {
            span.end(); // 🌟 Close the span
        }
    }

    /**
     * Retrieves all tasks.
     * Includes:
     * - Timer for execution time
     * - Span for tracing
     */
    public List<TaskResponse> getAll() {

        // 🌟 Create a span for this operation
        Span span = tracer.spanBuilder("task.getAll").startSpan();

        try {
            return getAllTimer.record(() -> {
                log.info("Fetching all tasks");

                List<Task> tasks = repository.findAll();

                span.setAttribute("task.count", tasks.size()); // enrich trace

                if (tasks.isEmpty()) {
                    log.warn("No tasks found");
                } else {
                    log.debug("Retrieved {} tasks", tasks.size());
                }

                return tasks.stream()
                        .map(mapper::toResponse)
                        .toList();
            });
        } finally {
            span.end();
        }
    }

    /**
     * Retrieves a task by its UUID.
     * Includes:
     * - Span for tracing
     */
    public TaskResponse getById(UUID id) {

        // 🌟 Create a span for this operation
        Span span = tracer.spanBuilder("task.getById").startSpan();
        span.setAttribute("task.id", id.toString());

        try {
            log.info("Get task by id {}", id);

            return repository.findById(id)
                    .map(task -> {
                        log.debug("Task found: {}", task);
                        return mapper.toResponse(task);
                    })
                    .orElseThrow(() -> {
                        log.warn("Task not found for id {}", id);
                        span.setAttribute("task.found", false);
                        return new TaskNotFoundException(id);
                    });
        } finally {
            span.end();
        }
    }

    /**
     * Updates an existing task.
     * Includes:
     * - Timer
     * - Span
     */
    public TaskResponse update(UUID id, TaskUpdateRequest request) {

        Span span = tracer.spanBuilder("task.update").startSpan();
        span.setAttribute("task.id", id.toString());

        try {
            return updateTimer.record(() -> {
                log.info("Update task with id {}", id);

                Task task = repository.findById(id)
                        .orElseThrow(() -> new TaskNotFoundException(id));

                if (task.isCompleted()) {
                    span.setAttribute("task.update.blocked", true);
                    throw new TaskAlreadyCompletedException(id);
                }

                validateDeadline(request.deadline());

                Task updated = mapper.updateEntity(task, request);
                repository.save(updated);

                log.debug("Task updated: {}", updated);

                return mapper.toResponse(updated);
            });
        } finally {
            span.end();
        }
    }

    /**
     * Deletes a task by its UUID.
     * Includes:
     * - Timer
     * - Span
     */
    public void delete(UUID id) {

        Span span = tracer.spanBuilder("task.delete").startSpan();
        span.setAttribute("task.id", id.toString());

        try {
            deleteTimer.record(() -> {
                log.info("Delete task with id {}", id);

                if (!repository.existsById(id)) {
                    span.setAttribute("task.exists", false);
                    throw new TaskNotFoundException(id);
                }

                repository.deleteById(id);

                log.debug("Task deleted with id: {}", id);
            });
        } finally {
            span.end();
        }
    }

    /** Validates the deadline of a task */
    private void validateDeadline(LocalDate deadline) {
        if (deadline.isBefore(LocalDate.now())) {
            throw new InvalidDeadlineException(deadline);
        }
    }
}
