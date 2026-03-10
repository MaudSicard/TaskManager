package org.example.taskmanager.controller;

import io.jsonwebtoken.JwtException;
import org.example.taskmanager.domain.model.User;
import org.example.taskmanager.dto.RefreshTokenRequest;
import org.example.taskmanager.dto.UserLoginRequest;
import org.example.taskmanager.dto.UserLoginResponse;
import org.example.taskmanager.repository.UserRepository;
import org.example.taskmanager.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

/**
 * AUTHENTICATION CONTROLLER
 * -------------------------
 * This controller exposes authentication-related endpoints:
 * 1. /auth/login
 *    - Validates username/password
 *    - Returns an access token + refresh token
 * 2. /auth/me
 *    - Returns the currently authenticated user
 *    - Useful for front-end apps and debugging
 * 3. /auth/refresh
 *    - Accepts a refresh token
 *    - Returns a new access token without requiring credentials again
 * This controller works together with:
 * - JwtService (token generation/validation)
 * - JwtAuthenticationFilter (token extraction + SecurityContext population)
 * - SecurityConfig (filter chain + endpoint protection)
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * LOGIN ENDPOINT
     * --------------
     * Validates user credentials and returns:
     * - a short-lived access token (used for API calls)
     * - a long-lived refresh token (used to renew access tokens)
     * If credentials are invalid, Spring Security throws:
     * - BadCredentialsException
     * - UsernameNotFoundException
     * These are handled by GlobalExceptionHandler.
     */
    @PostMapping("/login")
    public UserLoginResponse login(@RequestBody UserLoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new UserLoginResponse(accessToken, refreshToken);
    }

    /**
     * CURRENT USER ENDPOINT
     * ----------------------
     * Returns the authenticated user stored in the SecurityContext.
     * The JwtAuthenticationFilter populates the SecurityContext
     * after validating the JWT in the Authorization header.
     * If no user is authenticated, Spring Security automatically
     * returns a 401 before reaching this method.
     */
    @GetMapping("/me")
    public User me() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    /**
     * REFRESH TOKEN ENDPOINT
     * -----------------------
     * Accepts a valid refresh token and returns a new access token.
     * This allows the user to stay logged in without re-entering credentials,
     * as long as the refresh token is still valid.
     * Possible errors handled by GlobalExceptionHandler:
     * - ExpiredJwtException (refresh token expired)
     * - JwtException (invalid token)
     * - UsernameNotFoundException (user no longer exists)
     */
    @PostMapping("/refresh")
    public UserLoginResponse refresh(@RequestBody RefreshTokenRequest request) {

        String refreshToken = request.refreshToken();
        String username = jwtService.extractUsername(refreshToken);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new JwtException("Invalid refresh token");
        }

        String newAccessToken = jwtService.generateAccessToken(user);

        return new UserLoginResponse(newAccessToken, refreshToken);
    }
}
