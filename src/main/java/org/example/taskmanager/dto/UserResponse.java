package org.example.taskmanager.dto;

import java.util.UUID;

/**
 * User response for get username and role in a login process.
 * @param id UUID of the user
 * @param username username
 * @param role user role
 */
public record UserResponse(UUID id,
                           String username,
                           String role) {
}
