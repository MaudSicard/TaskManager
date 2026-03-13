package org.example.taskmanager.repository;

import org.example.taskmanager.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * User repository interface, generate automatically methods to handle users.
 */
public interface UserRepository extends JpaRepository<User, UUID> {
    /**
     * Custom method to retrieve a user by its username.
     * @param username username
     * @return Optional.of(User) if it exists, Optional.empty() otherwise
     */
    Optional<User> findByUsername(String username);
}
