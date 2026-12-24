package org.example.todo.service;

import org.example.todo.exception.InvalidTitleException;
import org.example.todo.exception.TodoLimitException;
import org.example.todo.exception.TodoNotFoundException;
import org.example.todo.model.Todo;
import org.example.todo.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Geschäftslogik für Todos. Jede Methode bekommt den Besucher übergeben und
 * sieht nur dessen Todos. Fremde Todos verhalten sich wie nicht vorhandene.
 */
@Service
@Transactional
public class TodoService {

    static final int MAX_TODOS_PER_VISITOR = 100;

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Todo> getTodos(String visitor) {
        return repository.findByVisitorOrderById(visitor);
    }

    @Transactional(readOnly = true)
    public Todo getTodo(String visitor, Long id) {
        return find(visitor, id);
    }

    public Todo addTodo(String visitor, String title, boolean done) {
        String validTitle = validateTitle(title);
        if (repository.countByVisitor(visitor) >= MAX_TODOS_PER_VISITOR) {
            throw new TodoLimitException(MAX_TODOS_PER_VISITOR);
        }
        return repository.save(new Todo(visitor, validTitle, done));
    }

    public Todo updateTitle(String visitor, Long id, String newTitle) {
        Todo todo = find(visitor, id);
        todo.setTitle(validateTitle(newTitle));
        return repository.save(todo);
    }

    public Todo toggleDone(String visitor, Long id) {
        Todo todo = find(visitor, id);
        todo.setDone(!todo.isDone());
        return repository.save(todo);
    }

    public void deleteTodo(String visitor, Long id) {
        repository.delete(find(visitor, id));
    }

    private Todo find(String visitor, Long id) {
        return repository.findByIdAndVisitor(id, visitor)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidTitleException("Titel darf nicht leer sein");
        }
        String trimmed = title.strip();
        if (trimmed.length() > Todo.MAX_TITLE_LENGTH) {
            throw new InvalidTitleException(
                    "Titel darf maximal " + Todo.MAX_TITLE_LENGTH + " Zeichen lang sein");
        }
        return trimmed;
    }
}
