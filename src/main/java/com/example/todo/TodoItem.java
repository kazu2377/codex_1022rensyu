package com.example.todo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Immutable representation of a single todo.
 */
public final class TodoItem {
    private final String id;
    private final String description;
    private final LocalDate dueDate; // may be null if not set
    private final TodoStatus status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public TodoItem(
            String id,
            String description,
            LocalDate dueDate,
            TodoStatus status,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.dueDate = dueDate;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public TodoStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public TodoItem withStatus(TodoStatus newStatus) {
        return new TodoItem(id, description, dueDate, newStatus, createdAt, OffsetDateTime.now());
    }

    public TodoItem withDescription(String newDescription) {
        return new TodoItem(id, newDescription, dueDate, status, createdAt, OffsetDateTime.now());
    }

    public TodoItem withDueDate(LocalDate newDueDate) {
        return new TodoItem(id, description, newDueDate, status, createdAt, OffsetDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TodoItem)) return false;
        TodoItem todoItem = (TodoItem) o;
        return id.equals(todoItem.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "TodoItem{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", dueDate=" + dueDate +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
