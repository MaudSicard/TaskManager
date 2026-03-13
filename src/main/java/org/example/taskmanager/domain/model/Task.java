package org.example.taskmanager.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Task entity with its attributes.
 * We use a builder design pattern to build a new task.
 * Id attribute must have a UUID type in order to avoid enumeration of ids.
 * A protected no‑args constructor is provided for JPA,
 * which needs it to hydrate the entity when loading data from the database.
 * The public constructor enforces proper object creation by requiring all mandatory fields,
 * preventing partially initialized taks.
 */
@Entity
@Table(name = "tasks")
@Getter
@Setter
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String title;
    private String description;
    @Column(nullable = false)
    private boolean completed = false;
    private LocalDate deadline;

    protected Task() {}

    private Task(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.description = builder.description;
        this.completed = builder.completed;
        this.deadline = builder.deadline;
    }

    public static class Builder {
        private UUID id;
        private String title;
        private String description;
        private boolean completed;
        private LocalDate deadline;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder completed(boolean completed) {
            this.completed = completed;
            return this;
        }

        public Builder deadline(LocalDate deadline) {
            this.deadline = deadline;
            return this;
        }

        public Task build() { return new Task(this); }
    }
}
