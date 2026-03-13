package org.example.taskmanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.taskmanager.service.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT AUTHENTICATION FILTER (BEST PRACTICE VERSION)
 * -------------------------------------------------
 * This filter runs once per request and performs JWT-based authentication.
 *
 * Responsibilities:
 * 1. Extract the JWT from the Authorization header.
 * 2. Validate the token using JwtService.
 * 3. Load the user using UserDetailsService (Spring Security standard).
 * 4. Build an Authentication object and store it in the SecurityContext.
 *
 * Why UserDetailsService?
 * - It is the official Spring Security abstraction for loading users.
 * - It ensures consistent authentication behavior across the framework.
 * - It supports password encoders, authorities, and account status checks.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,      // Incoming HTTP request
            HttpServletResponse response,    // HTTP response returned to the client
            FilterChain filterChain          // Allows continuation of the filter chain
    ) throws ServletException, IOException {

        try {
            // ---------------------------------------------------------------------
            // 1. Extract the Authorization header
            // ---------------------------------------------------------------------
            String authHeader = request.getHeader("Authorization");

            // If no Bearer token is present, skip authentication
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            // ---------------------------------------------------------------------
            // 2. Extract the JWT token
            // ---------------------------------------------------------------------
            String token = authHeader.substring(7);

            // ---------------------------------------------------------------------
            // 3. Extract the username (subject) from the token
            // ---------------------------------------------------------------------
            String username = jwtService.extractUsername(token);

            // ---------------------------------------------------------------------
            // 4. Authenticate only if user is not already authenticated
            // ---------------------------------------------------------------------
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // -----------------------------------------------------------------
                // 5. Load user details using Spring Security's UserDetailsService
                // -----------------------------------------------------------------
                // This ensures:
                // - roles/authorities are loaded correctly
                // - account status (enabled/locked) is respected
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // -----------------------------------------------------------------
                // 6. Validate the token against the loaded user
                // -----------------------------------------------------------------
                if (jwtService.isTokenValid(token, userDetails)) {

                    // -------------------------------------------------------------
                    // 7. Create an Authentication object
                    // -------------------------------------------------------------
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    // Attach request metadata (IP, session ID, etc.)
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // -------------------------------------------------------------
                    // 8. Store the Authentication in the SecurityContext
                    // -------------------------------------------------------------
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            // ---------------------------------------------------------------------
            // 9. Continue the filter chain
            // ---------------------------------------------------------------------
            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            // Let the GlobalExceptionHandler handle all errors
            throw ex;
        }
    }
}
