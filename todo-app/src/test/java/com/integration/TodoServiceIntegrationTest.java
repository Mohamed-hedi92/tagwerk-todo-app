package com.integration;

import org.example.todo.TodoAppApplication;
import org.example.todo.exception.TodoNotFoundException;
import org.example.todo.model.Todo;
import org.example.todo.repository.TodoRepository;
import org.example.todo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/** Service zusammen mit der echten H2-Datenbank. */
@SpringBootTest(classes = TodoAppApplication.class)
@ActiveProfiles("test")
class TodoServiceIntegrationTest {

    @Autowired
    private TodoRepository repository;

    @Autowired
    private TodoService service;

    @BeforeEach
    void emptyDatabase() {
        repository.deleteAll();
    }

    @Test
    void listsTodosInOrderOfCreation() {
        service.addTodo("anna", "Eins", false);
        service.addTodo("anna", "Zwei", false);
        service.addTodo("ben", "Bens Todo", false);

        assertEquals(java.util.List.of("Eins", "Zwei"),
                service.getTodos("anna").stream().map(Todo::getTitle).toList());
    }

    @Test
    void storesTitleAndStatus() {
        Long id = service.addTodo("anna", "Alt", false).getId();

        service.updateTitle("anna", id, "Neu");
        service.toggleDone("anna", id);

        Todo fromDb = repository.findById(id).orElseThrow();
        assertEquals("Neu", fromDb.getTitle());
        assertTrue(fromDb.isDone());
    }

    @Test
    void visitorsCannotTouchEachOthersTodos() {
        Long id = service.addTodo("anna", "Annas Todo", false).getId();

        assertThrows(TodoNotFoundException.class, () -> service.getTodo("ben", id));
        assertThrows(TodoNotFoundException.class, () -> service.updateTitle("ben", id, "Gekapert"));
        assertThrows(TodoNotFoundException.class, () -> service.toggleDone("ben", id));
        assertThrows(TodoNotFoundException.class, () -> service.deleteTodo("ben", id));

        Todo unchanged = service.getTodo("anna", id);
        assertEquals("Annas Todo", unchanged.getTitle());
        assertFalse(unchanged.isDone());
    }
}
