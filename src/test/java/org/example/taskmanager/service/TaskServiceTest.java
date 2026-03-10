package org.example.taskmanager.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * SERVICE LAYER TESTS
 * --------------------
 * This class tests the business logic inside TaskService.
 *
 * It verifies:
 *  - Validation rules (deadline, completed tasks, etc.)
 *  - Repository interactions (save, find, delete)
 *  - Mapping between DTOs and entities
 *  - OpenTelemetry spans (start/end)
 *  - Micrometer metrics (counters)
 *
 * These tests do NOT involve Spring Boot.
 * They use pure Mockito + JUnit to test the service in isolation.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository repository; // Mocked persistence layer
    @Mock TaskMapper mapper;         // Mocked mapper between DTOs and entities
    @Mock MeterRegistry meterRegistry; // Micrometer registry (will be replaced with real one)
    @Mock Tracer tracer;             // OpenTelemetry tracer
    @Mock Span span;                 // OpenTelemetry span

    TaskService service;

    @BeforeEach
    void setup() {
        // --- OpenTelemetry setup ---
        // The service calls tracer.spanBuilder("...").startSpan()
        // We mock the builder so that startSpan() returns our mocked span.
        SpanBuilder spanBuilder = mock(SpanBuilder.class);
        when(spanBuilder.startSpan()).thenReturn(span);
        when(tracer.spanBuilder(anyString())).thenReturn(spanBuilder);

        // --- Micrometer setup ---
        // Instead of mocking MeterRegistry, we use a REAL SimpleMeterRegistry.
        // This allows us to test counters and timers properly.
        meterRegistry = new SimpleMeterRegistry();

        // Instantiate the service with mocked dependencies
        service = new TaskService(repository, mapper, meterRegistry, tracer);
    }

    /**
     * CREATE — Happy Path
     * --------------------
     * Ensures:
     *  - Deadline is valid
     *  - Mapper converts DTO → Entity
     *  - Repository saves the entity
     *  - Mapper converts Entity → Response
     *  - Span is ended
     */
    @Test
    void create_shouldSaveTask_andEndSpan() {
        // GIVEN
        TaskCreateRequest request = new TaskCreateRequest(
                "Test",
                "description test",
                LocalDate.now().plusDays(1)
        );

        Task task = new Task.Builder()
                .title("Test")
                .deadline(LocalDate.now().plusDays(1))
                .completed(false)
                .build();

        TaskResponse response = new TaskResponse(
                UUID.randomUUID(),
                "Test",
                "description",
                false,
                LocalDate.now().plusDays(1)
        );

        when(mapper.toEntity(request)).thenReturn(task);
        when(repository.save(task)).thenReturn(task);
        when(mapper.toResponse(task)).thenReturn(response);

        // WHEN
        TaskResponse result = service.create(request);

        // THEN
        verify(repository).save(task); // Entity was persisted
        verify(span).end();            // Span was properly closed
        assertEquals("Test", result.title());
    }

    /**
     * CREATE — Invalid Deadline
     * --------------------------
     * Ensures:
     *  - A past deadline triggers InvalidDeadlineException
     */
    @Test
    void create_shouldThrowInvalidDeadlineException() {
        TaskCreateRequest request = new TaskCreateRequest(
                "Test",
                "description",
                LocalDate.now().minusDays(1) // invalid
        );

        assertThrows(InvalidDeadlineException.class, () -> service.create(request));
    }

    /**
     * GET BY ID — Happy Path
     * -----------------------
     * Ensures:
     *  - Repository returns a task
     *  - Mapper converts it to a response
     */
    @Test
    void getById_shouldReturnTask() {
        UUID id = UUID.randomUUID();

        Task task = new Task.Builder()
                .title("Test")
                .deadline(LocalDate.now().plusDays(1))
                .completed(false)
                .build();

        TaskResponse response = new TaskResponse(
                id, "Test", "description", false, task.getDeadline()
        );

        when(repository.findById(id)).thenReturn(Optional.of(task));
        when(mapper.toResponse(task)).thenReturn(response);

        TaskResponse result = service.getById(id);

        assertEquals(id, result.id());
    }

    /**
     * GET BY ID — Not Found
     * ----------------------
     * Ensures:
     *  - When repository returns empty
     *  - Service throws TaskNotFoundException
     */
    @Test
    void getById_shouldThrowTaskNotFoundException() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.getById(id));
    }

    /**
     * UPDATE — Task Already Completed
     * --------------------------------
     * Ensures:
     *  - Completed tasks cannot be updated
     *  - Service throws TaskAlreadyCompletedException
     */
    @Test
    void update_shouldThrowTaskAlreadyCompletedException() {
        UUID id = UUID.randomUUID();

        Task completedTask = new Task.Builder()
                .title("Done")
                .deadline(LocalDate.now().plusDays(1))
                .completed(true) // already completed
                .build();

        when(repository.findById(id)).thenReturn(Optional.of(completedTask));

        TaskUpdateRequest request = new TaskUpdateRequest(
                "New title",
                "description",
                false,
                LocalDate.now().plusDays(2)
        );

        assertThrows(TaskAlreadyCompletedException.class, () -> service.update(id, request));
    }

    /**
     * DELETE — Not Found
     * -------------------
     * Ensures:
     *  - If the task does not exist
     *  - Service throws TaskNotFoundException
     */
    @Test
    void delete_shouldThrowTaskNotFoundException() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> service.delete(id));
    }

    /**
     * DELETE — Happy Path
     * --------------------
     * Ensures:
     *  - Repository.deleteById() is called
     *  - Span is ended
     */
    @Test
    void delete_shouldDeleteTask() {
        UUID id = UUID.randomUUID();

        when(repository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(repository).deleteById(id);
        verify(span).end();
    }

    /**
     * CREATE — Micrometer Counter Increment
     * --------------------------------------
     * Ensures:
     *  - The "task.created.count" counter is incremented
     *  - A real SimpleMeterRegistry is used to track metrics
     */
    @Test
    void create_shouldIncrementCounter() {
        TaskCreateRequest request = new TaskCreateRequest("Test", "Description",
                LocalDate.now().plusDays(1));

        Task task = new Task.Builder()
                .title("Test")
                .deadline(LocalDate.now().plusDays(1))
                .completed(false)
                .build();

        when(mapper.toEntity(request)).thenReturn(task);
        when(repository.save(task)).thenReturn(task);
        when(mapper.toResponse(task)).thenReturn(
                new TaskResponse(UUID.randomUUID(), "Test", "Description", false,
                        LocalDate.now().plusDays(1))
        );

        double before = meterRegistry.get("task.created.count").counter().count();

        service.create(request);

        double after = meterRegistry.get("task.created.count").counter().count();

        assertEquals(before + 1, after);
    }
}
