package org.example.taskmanager.exception;

import java.util.UUID;

public class TaskAlreadyCompletedException extends RuntimeException {
    public TaskAlreadyCompletedException(UUID id) {
        super(String.format("Task %s is already completed", id));
    }
}
