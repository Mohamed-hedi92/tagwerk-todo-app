package org.example.todo.exception;

public class TodoLimitException extends RuntimeException {

    public TodoLimitException(int limit) {
        super("Mehr als " + limit + " Todos sind nicht möglich. Lösche zuerst erledigte Aufgaben.");
    }
}
