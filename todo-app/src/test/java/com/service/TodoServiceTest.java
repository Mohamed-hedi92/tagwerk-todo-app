package com.service;

import org.example.todo.exception.InvalidTitleException;
import org.example.todo.exception.TodoLimitException;
import org.example.todo.exception.TodoNotFoundException;
import org.example.todo.model.Todo;
import org.example.todo.repository.TodoRepository;
import org.example.todo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    private static final String ANNA = "anna";

    @Mock
    private TodoRepository repository;

    @InjectMocks
    private TodoService service;

    @BeforeEach
    void saveReturnsItsArgument() {
        lenient().when(repository.save(any(Todo.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void returnsOnlyTodosOfTheVisitor() {
        when(repository.findByVisitorOrderById(ANNA))
                .thenReturn(List.of(new Todo(ANNA, "Eins", false), new Todo(ANNA, "Zwei", true)));

        assertEquals(2, service.getTodos(ANNA).size());
        verify(repository, never()).findAll();
    }

    @Test
    void addsTodoAndTrimsTitle() {
        Todo saved = service.addTodo(ANNA, "  Einkaufen ", false);

        assertEquals("Einkaufen", saved.getTitle());
        assertEquals(ANNA, saved.getVisitor());
        assertFalse(saved.isDone());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsEmptyTitle(String title) {
        assertThrows(InvalidTitleException.class, () -> service.addTodo(ANNA, title, false));
        verify(repository, never()).save(any());
    }

    @Test
    void acceptsTitleUpTo200Characters() {
        assertDoesNotThrow(() -> service.addTodo(ANNA, "x".repeat(200), false));
        assertThrows(InvalidTitleException.class, () -> service.addTodo(ANNA, "x".repeat(201), false));
    }

    @Test
    void stopsAt100TodosPerVisitor() {
        when(repository.countByVisitor(ANNA)).thenReturn(99L, 100L);

        assertDoesNotThrow(() -> service.addTodo(ANNA, "Nummer 100", false));
        assertThrows(TodoLimitException.class, () -> service.addTodo(ANNA, "Nummer 101", false));
    }

    @Test
    void togglesDoneBackAndForth() {
        when(repository.findByIdAndVisitor(1L, ANNA)).thenReturn(Optional.of(new Todo(ANNA, "Aufgabe", false)));

        assertTrue(service.toggleDone(ANNA, 1L).isDone());
        assertFalse(service.toggleDone(ANNA, 1L).isDone());
    }

    @Test
    void updatesTitle() {
        when(repository.findByIdAndVisitor(1L, ANNA)).thenReturn(Optional.of(new Todo(ANNA, "Alt", true)));

        Todo updated = service.updateTitle(ANNA, 1L, "Neu");

        assertEquals("Neu", updated.getTitle());
        assertTrue(updated.isDone());
    }

    @Test
    void deletesTodo() {
        Todo todo = new Todo(ANNA, "Weg damit", false);
        when(repository.findByIdAndVisitor(1L, ANNA)).thenReturn(Optional.of(todo));

        service.deleteTodo(ANNA, 1L);

        verify(repository).delete(todo);
    }

    @Test
    void unknownTodoThrowsNotFound() {
        when(repository.findByIdAndVisitor(999L, ANNA)).thenReturn(Optional.empty());

        var error = assertThrows(TodoNotFoundException.class, () -> service.getTodo(ANNA, 999L));
        assertEquals("Todo mit ID 999 wurde nicht gefunden", error.getMessage());
        assertThrows(TodoNotFoundException.class, () -> service.toggleDone(ANNA, 999L));
        assertThrows(TodoNotFoundException.class, () -> service.updateTitle(ANNA, 999L, "Neu"));
        assertThrows(TodoNotFoundException.class, () -> service.deleteTodo(ANNA, 999L));
        verify(repository, never()).save(any());
    }

    @Test
    void databaseErrorsAreNotSwallowed() {
        when(repository.findByIdAndVisitor(1L, ANNA)).thenThrow(new RuntimeException("DB Fehler"));

        assertThrows(RuntimeException.class, () -> service.deleteTodo(ANNA, 1L));
    }
}
