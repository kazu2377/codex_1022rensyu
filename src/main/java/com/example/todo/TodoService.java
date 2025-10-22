package com.example.todo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Provides business logic for managing todo items.
 */
public class TodoService {
    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public List<TodoItem> listAll() {
        return repository.findAll().stream()
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .collect(Collectors.toUnmodifiableList());
    }

    public TodoItem add(String description, LocalDate dueDate) {
        String trimmed = description == null ? "" : description.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Description must not be blank");
        }
        OffsetDateTime now = OffsetDateTime.now();
        TodoItem item = new TodoItem(
                UUID.randomUUID().toString(),
                trimmed,
                dueDate,
                TodoStatus.PENDING,
                now,
                now);
        List<TodoItem> items = new ArrayList<>(repository.findAll());
        items.add(item);
        repository.saveAll(items);
        return item;
    }

    public TodoItem markCompleted(String id) {
        return updateStatus(id, TodoStatus.COMPLETED);
    }

    public TodoItem reopen(String id) {
        return updateStatus(id, TodoStatus.PENDING);
    }

    public void delete(String id) {
        List<TodoItem> items = new ArrayList<>(repository.findAll());
        boolean removed = items.removeIf(item -> item.getId().equals(id));
        if (!removed) {
            throw new TodoNotFoundException(id);
        }
        repository.saveAll(items);
    }

    private TodoItem updateStatus(String id, TodoStatus status) {
        List<TodoItem> items = new ArrayList<>(repository.findAll());
        boolean updated = false;
        TodoItem updatedItem = null;
        for (int i = 0; i < items.size(); i++) {
            TodoItem current = items.get(i);
            if (current.getId().equals(id)) {
                if (current.getStatus() == status) {
                    throw new IllegalStateException("Todo is already in status " + status);
                }
                updatedItem = current.withStatus(status);
                items.set(i, updatedItem);
                updated = true;
                break;
            }
        }
        if (!updated) {
            throw new TodoNotFoundException(id);
        }
        repository.saveAll(items);
        return updatedItem;
    }
}
