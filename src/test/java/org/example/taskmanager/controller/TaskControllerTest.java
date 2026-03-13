package org.example.taskmanager.controller;

import org.example.taskmanager.dto.TaskCreateRequest;
import org.example.taskmanager.dto.TaskResponse;
import org.example.taskmanager.exception.TaskNotFoundException;
import org.example.taskmanager.security.JwtAuthenticationFilter;
import org.example.taskmanager.security.SecurityConfig;
import org.example.taskmanager.service.JwtService;
import org.example.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.AssertionErrors.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CONTROLLER TESTS (NO SECURITY)
 * ------------------------------
 * This class tests ONLY the behavior of TaskController:
 *  - HTTP status codes
 *  - JSON serialization/deserialization
 *  - Validation errors
 *  - Mapping between DTOs and service layer
 *  - Error handling (404, 400, etc.)
 *
 * IMPORTANT:
 * - Security is explicitly disabled so we can focus on controller logic.
 * - We mock TaskService because the controller depends on it.
 * - We mock JwtAuthenticationFilter to prevent Spring from loading the real filter.
 */
@WebMvcTest(
        controllers = TaskController.class,
        excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.ASSIGNABLE_TYPE,
                        classes = SecurityConfig.class // Exclude real security configuration
                )
        }
)
@AutoConfigureMockMvc(addFilters = false) // Disable ALL security filters
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc; // Simulates HTTP requests without starting a server

    @MockBean
    TaskService service; // Mocked service layer used by the controller

    @MockBean
    JwtService jwtService; // Mocked only if the controller uses it (safe to keep)

    /**
     * Mocking the filter prevents Spring from loading the real JWT filter.
     * This ensures that security does NOT interfere with controller tests.
     */
    @MockBean
    JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * CREATE TASK — Happy Path
     * -------------------------
     * Verifies:
     * - JSON request is correctly parsed
     * - Service.create() is called
     * - Response is serialized correctly
     * - HTTP status is 201 Created
     */
    @Test
    void createTask_shouldReturn201() throws Exception {
        TaskResponse response = new TaskResponse(
                UUID.randomUUID(),
                "Test",
                "Description",
                false,
                LocalDate.now().plusDays(1)
        );

        when(service.create(any())).thenReturn(response);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "title": "Test",
                      "description": "Description",
                      "deadline": "2030-01-01"
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test"));
    }

    /**
     * GET BY ID — Happy Path
     * -----------------------
     * Ensures:
     * - Controller returns 200 OK
     * - JSON contains the expected fields
     */
    @Test
    void getById_shouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        when(service.getById(id)).thenReturn(
                new TaskResponse(id, "Test", "Description", false, LocalDate.now())
        );

        mockMvc.perform(get("/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    /**
     * GET BY ID — Not Found
     * ----------------------
     * Ensures:
     * - When the service throws TaskNotFoundException
     * - Controller returns 404 Not Found
     */
    @Test
    void getById_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();

        when(service.getById(id)).thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(get("/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    /**
     * DELETE TASK — Happy Path
     * -------------------------
     * Ensures:
     * - Controller returns 204 No Content
     * - Service.delete() is called with the correct ID
     */
    @Test
    void deleteTask_shouldReturn204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/tasks/" + id))
                .andExpect(status().isNoContent());

        verify(service).delete(id);
    }

    /**
     * UPDATE TASK — Happy Path
     * -------------------------
     * Ensures:
     * - JSON request is parsed correctly
     * - Service.update() is called
     * - Response is serialized correctly
     */
    @Test
    void updateTask_shouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        TaskResponse response = new TaskResponse(
                id,
                "Updated title",
                "Updated description",
                true,
                LocalDate.now().plusDays(5)
        );

        when(service.update(eq(id), any())).thenReturn(response);

        mockMvc.perform(put("/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                  "title": "Updated title",
                  "description": "Updated description",
                  "completed": true,
                  "deadline": "2030-05-01"
                }
            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    /**
     * UPDATE TASK — Not Found
     * ------------------------
     * Ensures:
     * - When service.update() throws TaskNotFoundException
     * - Controller returns 404 Not Found
     */
    @Test
    void updateTask_shouldReturn404_whenTaskNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(service.update(eq(id), any()))
                .thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(put("/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                  "title": "Updated",
                  "description": "Updated",
                  "completed": true,
                  "deadline": "2030-01-01"
                }
            """))
                .andExpect(status().isNotFound());
    }

    /**
     * DELETE TASK — Not Found
     * ------------------------
     * Ensures:
     * - When service.delete() throws TaskNotFoundException
     * - Controller returns 404 Not Found
     */
    @Test
    void deleteTask_shouldReturn404_whenTaskNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        doThrow(new TaskNotFoundException(id)).when(service).delete(id);

        mockMvc.perform(delete("/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    /**
     * GET ALL TASKS — Happy Path
     * ---------------------------
     * Ensures:
     * - Controller returns 200 OK
     * - JSON array contains the expected number of elements
     */
    @Test
    void getAll_shouldReturn200_andList() throws Exception {
        when(service.getAll()).thenReturn(List.of(
                new TaskResponse(UUID.randomUUID(), "A", "Desc", false, LocalDate.now()),
                new TaskResponse(UUID.randomUUID(), "B", "Desc", true, LocalDate.now())
        ));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    /**
     * CREATE TASK — Invalid JSON
     * ---------------------------
     * Ensures:
     * - When JSON is malformed
     * - Controller returns 400 Bad Request
     */
    @Test
    void createTask_shouldReturn400_whenJsonIsInvalid() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    /**
     * CREATE TASK — Mapping Verification
     * -----------------------------------
     * Ensures:
     * - JSON request is correctly mapped to TaskCreateRequest
     * - Service receives the correct DTO
     * - Response is correct
     */
    @Test
    void createTask_shouldMapRequestCorrectly() throws Exception {
        UUID id = UUID.randomUUID();

        TaskResponse response = new TaskResponse(
                id,
                "Test",
                "Description",
                false,
                LocalDate.of(2030, 1, 1)
        );

        when(service.create(any())).thenReturn(response);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                  "title": "Test",
                  "description": "Description",
                  "completed": false,
                  "deadline": "2030-01-01"
                }
            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Test"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.deadline").value("2030-01-01"));

        // Capture the DTO sent to the service
        ArgumentCaptor<TaskCreateRequest> captor = ArgumentCaptor.forClass(TaskCreateRequest.class);
        verify(service).create(captor.capture());

        TaskCreateRequest sent = captor.getValue();
        assertEquals("Test", sent.title());
        assertEquals("Description", sent.description());
        assertEquals(LocalDate.of(2030, 1, 1), sent.deadline());
    }
}
