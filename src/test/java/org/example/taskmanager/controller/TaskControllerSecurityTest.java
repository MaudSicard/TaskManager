package org.example.taskmanager.controller;

import org.example.taskmanager.domain.model.User;
import org.example.taskmanager.repository.UserRepository;
import org.example.taskmanager.security.SecurityConfig;
import org.example.taskmanager.service.JwtService;
import org.example.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SECURITY TESTS FOR TASK CONTROLLER
 * ----------------------------------
 * This test class verifies how Spring Security protects the /tasks endpoint.
 *
 * Key points:
 * - @WebMvcTest loads ONLY the web layer (controllers + filters).
 * - It does NOT load repositories, services, or full application context.
 * - Because JwtAuthenticationFilter depends on JwtService and UserRepository,
 *   we must mock these beans so the filter can be instantiated.
 *
 * The goal is to simulate:
 *  - No token  → request must be rejected
 *  - Invalid token → request must be rejected
 *  - Valid token → request must be allowed
 */
@WebMvcTest(TaskController.class)
@Import(SecurityConfig.class) // Import the real security configuration so the filter chain is active
class TaskControllerSecurityTest {

    @Autowired
    MockMvc mockMvc; // MockMvc simulates HTTP requests without starting a server

    @MockBean
    TaskService service; // Mocked because TaskController depends on it

    @MockBean
    JwtService jwtService; // Mocked because JwtAuthenticationFilter depends on it

    @MockBean
    UserRepository userRepository;
    /**
     * UserRepository MUST be mocked.
     * JwtAuthenticationFilter calls userRepository.findByUsername(),
     * and without this mock, Spring cannot create the filter.
     */

    // IMPORTANT:
    // ❌ DO NOT mock JwtAuthenticationFilter itself.
    // Spring must use the REAL filter so that security is actually tested.

    /**
     * CASE 1 — No Authorization header
     * --------------------------------
     * When no token is provided:
     * - JwtAuthenticationFilter does nothing (no token to validate)
     * - User remains anonymous
     * - SecurityConfig requires authentication for /tasks
     * - Therefore Spring Security rejects the request
     *
     * Expected result: 403 Forbidden
     * (because your SecurityConfig uses the default 403 entry point)
     */
    @Test
    void getTasks_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isForbidden());
    }

    /**
     * CASE 2 — Token provided but INVALID
     * -----------------------------------
     * Here we simulate:
     * - The token contains a username ("maud")
     * - The repository finds a matching user
     * - BUT jwtService.isTokenValid() returns false
     *
     * Result:
     * - JwtAuthenticationFilter refuses authentication
     * - User remains anonymous
     * - Spring Security blocks access → 403 Forbidden
     */
    @Test
    void getTasks_shouldReturn403_whenTokenInvalid() throws Exception {

        // Step 1: The filter extracts a username from the token
        when(jwtService.extractUsername(anyString())).thenReturn("maud");

        // Step 2: The filter loads the user from the repository
        User user = new User("maud", "pwd", "USER");
        when(userRepository.findByUsername("maud"))
                .thenReturn(Optional.of(user));

        // Step 3: The token is considered invalid
        when(jwtService.isTokenValid(anyString(), eq(user)))
                .thenReturn(false);

        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer invalid"))
                .andExpect(status().isForbidden());
    }

    /**
     * CASE 3 — Token provided and VALID
     * ---------------------------------
     * Here we simulate the FULL successful authentication flow:
     *
     * 1. JwtAuthenticationFilter extracts the username from the token.
     * 2. UserRepository returns a valid UserDetails object.
     * 3. jwtService.isTokenValid() returns true.
     * 4. The filter creates an Authentication object and stores it in the SecurityContext.
     * 5. The request is now authenticated.
     * 6. TaskService.getAll() is called and returns an empty list.
     *
     * Expected result: 200 OK
     */
    @Test
    void getTasks_shouldReturn200_whenTokenValid() throws Exception {

        // Step 1: Token contains a valid username
        when(jwtService.extractUsername(anyString())).thenReturn("maud");

        // Step 2: Repository returns a valid user
        User user = new User("maud", "pwd", "USER");
        when(userRepository.findByUsername("maud"))
                .thenReturn(Optional.of(user));

        // Step 3: Token is valid for this user
        when(jwtService.isTokenValid(anyString(), eq(user)))
                .thenReturn(true);

        // Step 4: Controller logic returns an empty list
        when(service.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer valid"))
                .andExpect(status().isOk());
    }
}
