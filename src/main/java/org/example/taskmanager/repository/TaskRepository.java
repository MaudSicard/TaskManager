package org.example.taskmanager.repository;

import org.example.taskmanager.domain.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Task repository interface, generate automatically methods to send ou retrieve tasks.
 */
public interface TaskRepository extends JpaRepository<Task, UUID> {
}
