package org.example.taskmanager.mapper;

import org.example.taskmanager.domain.model.Task;
import org.example.taskmanager.dto.TaskCreateRequest;
import org.example.taskmanager.dto.TaskResponse;
import org.example.taskmanager.dto.TaskUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Task mapper transform data from dto to entity or from entity to dto
 * for all operations in order to keep entities safe.
 */
@Component
public class TaskMapper {

    /**
     * Create a new task using dto.
     * Completed attribute is false by default.
     * @param request Task create request dto
     * @return Task entity
     */
    public Task toEntity(TaskCreateRequest request) {

        return new Task.Builder()
                .title(request.title())
                .description(request.description())
                .deadline(request.deadline())
                .build();
    }

    /**
     * Create a task response dto from Task entity.
     * @param task Task entity
     * @return Task response dto
     */
    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getDeadline()
        );
    }

    /**
     * Update a task using a dto.
     * Id is never updated.
     *
     * @param task Task entity
     * @param request Task update request dto
     */
    public Task updateEntity(Task task, TaskUpdateRequest request) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCompleted(request.completed());
        task.setDeadline(request.deadline());

        return task;
    }
}
