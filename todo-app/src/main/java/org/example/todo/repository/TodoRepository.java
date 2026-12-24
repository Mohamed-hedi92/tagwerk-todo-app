package org.example.todo.repository;

import org.example.todo.model.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByVisitorOrderById(String visitor);

    Optional<Todo> findByIdAndVisitor(Long id, String visitor);

    long countByVisitor(String visitor);
}
