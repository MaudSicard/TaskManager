package org.example.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * User login request dto for login a user.
 * @param username username
 * @param password user password
 */
public record UserLoginRequest(
        @NotBlank(message = "Username cannot be blank")
        @Size(min = 3, max = 50,
                message = "Username need to have have 3 characters minimum et 50 characters maximum")
        String username,
        @Size(min = 3, max = 100,
                message = "User password need to have 3 characters minimum et 100 characters maximum")
        @NotBlank(message = "Password cannot be blank")
        String password
) {
}
