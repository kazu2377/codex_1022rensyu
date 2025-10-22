package com.example.todo;

/**
 * Signals unexpected IO or data consistency problems when persisting todos.
 */
public class TodoStorageException extends RuntimeException {
    public TodoStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public TodoStorageException(String message) {
        super(message);
    }
}
