package org.example.taskmanager.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Dto used to retrieve a task.
 *
 * @param id task UUID
 * @param title task title
 * @param description task description
 * @param completed task status, if true, task is completed
 * @param deadline task need to be completed before this date
 */
public record TaskResponse(
        UUID id,
        String title,
        String description,
        boolean completed,
        LocalDate deadline
) {
}
