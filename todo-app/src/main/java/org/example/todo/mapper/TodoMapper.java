package org.example.todo.mapper;

import org.example.todo.model.Todo;

/** Übersetzt die Datenbank-Entity in das aus openapi.yaml erzeugte API-Modell. */
public final class TodoMapper {

    private TodoMapper() {
    }

    public static org.openapitools.model.Todo toApiTodo(Todo entity) {
        org.openapitools.model.Todo apiTodo = new org.openapitools.model.Todo();
        apiTodo.setId(entity.getId());
        apiTodo.setTitle(entity.getTitle());
        apiTodo.setDone(entity.isDone());
        return apiTodo;
    }
}
