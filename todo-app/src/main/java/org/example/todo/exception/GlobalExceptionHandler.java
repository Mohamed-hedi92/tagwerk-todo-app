package org.example.todo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidTitleException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidTitle(InvalidTitleException ex) {
        return error(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(TodoNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(TodoLimitException.class)
    public ResponseEntity<Map<String, Object>> handleLimit(TodoLimitException ex) {
        return error(HttpStatus.CONFLICT, ex);
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, RuntimeException ex) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", ex.getMessage()));
    }
}
