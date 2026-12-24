package org.example.todo.exception;

public class InvalidTitleException extends RuntimeException {

    public InvalidTitleException(String message) {
        super(message);
    }
}
