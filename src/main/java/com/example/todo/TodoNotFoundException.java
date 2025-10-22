package com.example.todo;

/**
 * Thrown when a todo item cannot be located.
 */
public class TodoNotFoundException extends RuntimeException {
    public TodoNotFoundException(String id) {
        super("Todo item not found: " + id);
    }
}
