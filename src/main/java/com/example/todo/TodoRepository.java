package com.example.todo;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for todo items.
 */
public interface TodoRepository {
    List<TodoItem> findAll();

    Optional<TodoItem> findById(String id);

    void saveAll(List<TodoItem> items);
}
