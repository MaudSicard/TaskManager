package org.example.taskmanager.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dto used to send a task request for create a task.
 *
 * @param title task title, cannot be blank
 * @param description task description
 * @param completed task status, if true, task is completed
 * @param deadline task deadline
 */
public record TaskUpdateRequest (
    @NotBlank(message = "Title is mandatory")
    @Size(max = 100, message = "Title can have until 100 characters")
    String title,
    @Size(max = 500, message = "Description cas have until 500 characters")
    String description,
    boolean completed,
    @Future(message = "Deadline need to be in the future")
    LocalDate deadline
) {

}
