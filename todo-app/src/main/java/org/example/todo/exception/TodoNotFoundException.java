package org.example.todo.exception;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(Long id) {
        super("Todo mit ID " + id + " wurde nicht gefunden");
    }
}
