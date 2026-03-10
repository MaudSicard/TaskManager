package org.example.taskmanager.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.example.taskmanager.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // -------------------------------------------------------------------------
    // DOMAIN-SPECIFIC EXCEPTIONS
    // -------------------------------------------------------------------------

    /**
     * Handles TaskNotFoundException, a domain-specific exception thrown
     * when a task with the given ID does not exist.
     *
     * The response includes:
     * - message: the exception message
     * - status: HTTP 404
     * - path: the endpoint that triggered the error (useful for debugging)
     * - timestamp: the exact moment the error occurred (helps with logs and tracing)
     */
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(TaskNotFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(
                        ex.getMessage(),
                        404,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles TaskAlreadyCompletedException, thrown when attempting to
     * complete a task that is already marked as completed.
     *
     * Including the path and timestamp helps identify:
     * - which endpoint was called incorrectly
     * - when the invalid action occurred
     */
    @ExceptionHandler(TaskAlreadyCompletedException.class)
    public ResponseEntity<ApiError> handleAlreadyCompleted(TaskAlreadyCompletedException ex, WebRequest request) {
        return ResponseEntity.badRequest()
                .body(new ApiError(
                        ex.getMessage(),
                        400,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles InvalidDeadlineException, thrown when a task deadline
     * violates business rules (e.g., deadline in the past).
     *
     * The path and timestamp make it easier to correlate the error
     * with server logs and client requests.
     */
    @ExceptionHandler(InvalidDeadlineException.class)
    public ResponseEntity<ApiError> handleInvalidDeadline(InvalidDeadlineException ex, WebRequest request) {
        return ResponseEntity.badRequest()
                .body(new ApiError(
                        ex.getMessage(),
                        400,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    // -------------------------------------------------------------------------
    // VALIDATION & REQUEST FORMAT ERRORS
    // -------------------------------------------------------------------------

    /**
     * Handles validation errors triggered by @Valid on DTOs.
     * Spring throws MethodArgumentNotValidException when request body
     * validation fails before entering the controller method.
     *
     * The path indicates which endpoint received invalid data.
     * The timestamp helps track when the invalid request was made.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + " : " + err.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        return ResponseEntity.badRequest()
                .body(new ApiError(
                        message,
                        400,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles malformed JSON or unreadable request bodies.
     * Example: invalid JSON syntax, wrong data types, etc.
     *
     * The path helps identify which endpoint received the malformed JSON.
     * The timestamp helps correlate with client logs or monitoring tools.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleJsonError(HttpMessageNotReadableException ex, WebRequest request) {
        return ResponseEntity.badRequest()
                .body(new ApiError(
                        "Malformed JSON request",
                        400,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles type mismatch errors in request parameters.
     * Example: invalid UUID format in a path variable.
     *
     * The path shows which endpoint was called with invalid parameters.
     * The timestamp helps track when the invalid request occurred.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String message = "Invalid parameter: " + ex.getName();
        return ResponseEntity.badRequest()
                .body(new ApiError(
                        message,
                        400,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    // -------------------------------------------------------------------------
    // DATABASE ERRORS
    // -------------------------------------------------------------------------

    /**
     * Handles database integrity violations.
     * Example: constraint violations, duplicate keys, etc.
     *
     * The path identifies the endpoint that triggered the DB error.
     * The timestamp helps correlate with database logs.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(
                        "Data integrity violation",
                        409,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    // -------------------------------------------------------------------------
    // AUTHENTICATION & JWT ERRORS (NEW)
    // -------------------------------------------------------------------------

    /**
     * Handles authentication failures caused by invalid credentials.
     * Example: wrong password or unknown username.
     *
     * Returning a 401 helps the client understand that authentication
     * must be retried with correct credentials.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "Invalid username or password",
                        401,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles cases where the username does not exist in the database.
     * This exception is thrown by Spring Security during authentication.
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiError> handleUserNotFound(UsernameNotFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "User not found",
                        401,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles expired JWT tokens.
     * This occurs when the token's expiration date is in the past.
     *
     * Returning a 401 indicates that the client must re-authenticate
     * and obtain a new token.
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiError> handleExpiredJwt(ExpiredJwtException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "Token has expired",
                        401,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles all other JWT-related errors:
     * - malformed token
     * - invalid signature
     * - unsupported token format
     *
     * These errors indicate that the token cannot be trusted.
     */
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiError> handleJwtException(JwtException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "Invalid or malformed token",
                        401,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles authorization errors where the user is authenticated
     * but does not have the required permissions.
     *
     * Example: a USER attempts to access an ADMIN-only endpoint.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError(
                        "Access denied",
                        403,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    /**
     * Handles generic authentication failures.
     * This is a fallback for any AuthenticationException not covered above.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "Authentication failed",
                        401,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    // -------------------------------------------------------------------------
    // FALLBACK FOR ANY OTHER UNHANDLED EXCEPTION
    // -------------------------------------------------------------------------

    /**
     * Fallback handler for any unhandled exception.
     * This prevents Spring from returning an HTML error page or exposing
     * internal stack traces to the client.
     *
     * The path and timestamp are especially useful here because unexpected
     * errors are the hardest to diagnose.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, WebRequest request) {
        log.error("Unexpected error at {}: {}", extractPath(request), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError(
                        "Unexpected error",
                        500,
                        extractPath(request),
                        LocalDateTime.now()
                ));
    }

    // -------------------------------------------------------------------------
    // UTILITY METHOD
    // -------------------------------------------------------------------------

    /**
     * Extracts the request path from the WebRequest.
     * The WebRequest description looks like: "uri=/api/tasks/123"
     * This method removes the "uri=" prefix to keep only the path.
     */
    private String extractPath(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }

    @RestControllerAdvice
    public class DebugExceptionHandler {

        @ExceptionHandler(Exception.class)
        public ResponseEntity<String> handle(Exception ex) {
            ex.printStackTrace(); // affiche l’erreur complète dans la console
            return ResponseEntity.status(500).body("ERROR: " + ex.getMessage());
        }
    }

}
