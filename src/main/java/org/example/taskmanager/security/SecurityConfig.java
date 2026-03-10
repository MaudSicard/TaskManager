package org.example.taskmanager.security;

import org.example.taskmanager.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SECURITY CONFIGURATION
 * ----------------------
 * This class defines how Spring Security protects your API.
 *
 * Responsibilities:
 * 1. Declare which endpoints are public and which require authentication.
 * 2. Insert your JwtAuthenticationFilter into the Spring Security filter chain.
 * 3. Disable session management (stateless mode for JWT).
 * 4. Disable CSRF (not needed for stateless APIs).
 * 5. Configure exception handling if needed.
 *
 * This is the central place where your JWT-based security is activated.
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    /**
     * MAIN SECURITY FILTER CHAIN
     * ---------------------------
     * This bean defines the entire security behavior of your application.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // 1. Disable CSRF (not needed for stateless REST APIs)
                .csrf(csrf -> csrf.disable())

                // 2. Define which endpoints are public or protected
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login").permitAll()   // Public endpoint
                        .anyRequest().authenticated()                 // Everything else requires authentication
                )

                // 3. Disable session creation (JWT = stateless)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 4. Add your JWT filter BEFORE the default UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * AUTHENTICATION MANAGER
     * -----------------------
     * Required if you later want to use AuthenticationManager
     * (e.g., for login with username/password).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Declares the PasswordEncoder used by Spring Security to hash and verify passwords.
     * Why BCrypt?
     * -----------
     * BCrypt is the recommended algorithm because:
     * - it automatically handles salting (protects against rainbow table attacks)
     * - it is slow by design (slows down brute-force attempts)
     * - it adapts over time (work factor can be increased as hardware gets faster)
     * This bean is used:
     * - when saving a new user (password hashing)
     * - during authentication (password comparison)
     * Without this bean, Spring Security cannot validate login credentials.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

}
