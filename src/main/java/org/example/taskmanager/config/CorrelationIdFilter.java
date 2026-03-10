package org.example.taskmanager.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * This filter adds a "correlationId" to every incoming HTTP request.
 *
 * Why?
 * -----
 * In production, many requests happen at the same time.
 * Without a correlation ID, logs from different requests get mixed together.
 *
 * With a correlation ID:
 * - every log line contains the same unique ID
 * - you can trace a request from beginning to end
 * - debugging becomes MUCH easier
 *
 * How it works:
 * -------------
 * 1. Check if the client sent a header "X-Correlation-Id"
 * 2. If not, generate a random UUID
 * 3. Store it in MDC (Mapped Diagnostic Context)
 *    -> MDC automatically adds this value to all logs
 * 4. Add the correlation ID to the HTTP response headers
 * 5. Remove it from MDC after the request is processed
 */
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Try to read the correlation ID from the incoming request header
        String correlationId = Optional.ofNullable(request.getHeader("X-Correlation-Id"))
                // 2. If none is provided, generate a new unique ID
                .orElse(UUID.randomUUID().toString());

        // 3. Store the ID in MDC so that ALL logs automatically include it
        MDC.put(CORRELATION_ID, correlationId);

        // 4. Add the correlation ID to the response so the client can see it
        response.addHeader("X-Correlation-Id", correlationId);

        try {
            // 5. Continue the filter chain (let the request reach controllers/services)
            filterChain.doFilter(request, response);
        } finally {
            // 6. Clean MDC to avoid leaking data between requests
            MDC.remove(CORRELATION_ID);
        }
    }
}
