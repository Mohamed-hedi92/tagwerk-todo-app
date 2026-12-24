package org.example.todo.controller;

import org.example.todo.mapper.TodoMapper;
import org.example.todo.service.TodoService;
import org.example.todo.visitor.VisitorCookie;
import org.openapitools.api.TodosApi;
import org.openapitools.model.NewTodo;
import org.openapitools.model.Todo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TodoController implements TodosApi {

    private final TodoService todoService;
    private final VisitorCookie visitorCookie;

    public TodoController(TodoService todoService, VisitorCookie visitorCookie) {
        this.todoService = todoService;
        this.visitorCookie = visitorCookie;
    }

    @Override
    public ResponseEntity<List<Todo>> todosGet() {
        return ResponseEntity.ok(todoService.getTodos(visitorCookie.currentVisitor()).stream()
                .map(TodoMapper::toApiTodo)
                .toList());
    }

    @Override
    public ResponseEntity<Todo> todosPost(NewTodo newTodo) {
        var saved = todoService.addTodo(visitorCookie.currentVisitor(),
                newTodo.getTitle(), Boolean.TRUE.equals(newTodo.getDone()));
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoMapper.toApiTodo(saved));
    }

    @Override
    public ResponseEntity<Todo> todosIdGet(Long id) {
        return ResponseEntity.ok(TodoMapper.toApiTodo(
                todoService.getTodo(visitorCookie.currentVisitor(), id)));
    }

    @Override
    public ResponseEntity<Void> todosIdDelete(Long id) {
        todoService.deleteTodo(visitorCookie.currentVisitor(), id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Todo> todosIdDonePut(Long id) {
        return ResponseEntity.ok(TodoMapper.toApiTodo(
                todoService.toggleDone(visitorCookie.currentVisitor(), id)));
    }

    @Override
    public ResponseEntity<Todo> todosIdTitlePut(Long id, String body) {
        return ResponseEntity.ok(TodoMapper.toApiTodo(
                todoService.updateTitle(visitorCookie.currentVisitor(), id, body)));
    }
}
