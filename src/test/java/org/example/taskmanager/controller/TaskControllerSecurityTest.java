package org.example.taskmanager.controller;

import org.example.taskmanager.domain.model.User;
import org.example.taskmanager.security.SecurityConfig;
import org.example.taskmanager.service.JwtService;
import org.example.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(SecurityConfig.class)
class TaskControllerSecurityTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    TaskService service;

    @MockBean
    JwtService jwtService;

    @MockBean
    UserDetailsService userDetailsService;
    /**
     * IMPORTANT :
     * Since JwtAuthenticationFilter now depends on UserDetailsService,
     * we must mock it instead of UserRepository.
     */

    // ------------------------------
    // CASE 1 — No token
    // ------------------------------
    @Test
    void getTasks_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isForbidden());
    }

    // ------------------------------
    // CASE 2 — Invalid token
    // ------------------------------
    @Test
    void getTasks_shouldReturn403_whenTokenInvalid() throws Exception {

        // Step 1: Filter extracts username
        when(jwtService.extractUsername(anyString())).thenReturn("maud");

        // Step 2: UserDetailsService returns a user
        User user = new User("maud", "pwd", "USER");
        when(userDetailsService.loadUserByUsername("maud")).thenReturn(user);

        // Step 3: Token invalid
        when(jwtService.isTokenValid(anyString(), eq(user))).thenReturn(false);

        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer invalid"))
                .andExpect(status().isForbidden());
    }

    // ------------------------------
    // CASE 3 — Valid token
    // ------------------------------
    @Test
    void getTasks_shouldReturn200_whenTokenValid() throws Exception {

        // Step 1: Extract username
        when(jwtService.extractUsername(anyString())).thenReturn("maud");

        // Step 2: Load user
        User user = new User("maud", "pwd", "USER");
        when(userDetailsService.loadUserByUsername("maud")).thenReturn(user);

        // Step 3: Token valid
        when(jwtService.isTokenValid(anyString(), eq(user))).thenReturn(true);

        // Step 4: Controller returns empty list
        when(service.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer valid"))
                .andExpect(status().isOk());
    }
}
