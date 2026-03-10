package org.example.taskmanager.exception;

import java.time.LocalDate;

public class InvalidDeadlineException extends RuntimeException {
    public InvalidDeadlineException(LocalDate deadline) {
        super(String.format("Deadline %s is invalid, " +
                "deadline must be in the future", deadline));
    }
}
