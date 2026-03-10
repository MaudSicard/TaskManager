package org.example.taskmanager.dto;

/**
 * User login response dto.
 * @param accessToken
 * @param refreshToken
 */
public record UserLoginResponse(String accessToken, String refreshToken) {}

