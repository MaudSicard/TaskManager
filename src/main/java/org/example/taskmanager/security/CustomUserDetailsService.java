package org.example.taskmanager.security;

import org.example.taskmanager.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * USER DETAILS SERVICE (SPRING SECURITY STANDARD)
 * -----------------------------------------------
 * This service is the official Spring Security mechanism for loading users.
 * Responsibilities:
 * 1. Retrieve a user from the database by username.
 * 2. Convert the user entity into a UserDetails object.
 * 3. Throw UsernameNotFoundException if the user does not exist.
 * Why this class is essential:
 * - Spring Security internally relies on UserDetailsService during authentication.
 * - It ensures that user authorities, password, and account status are loaded correctly.
 * - It provides a single, centralized place for user lookup logic.
 * This service is used by:
 * - The authentication process (username/password login)
 * - The JWT authentication filter (to rebuild the SecurityContext)
 * - Any Spring Security component that needs user information
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a user by username.
     *
     * @param username the username extracted from login credentials or JWT
     * @return a UserDetails object representing the authenticated user
     * @throws UsernameNotFoundException if no user exists with the given username
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + username)
                );
    }
}
