package org.example.todo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(indexes = @Index(columnList = "visitor"))
@Getter
@Setter
@NoArgsConstructor
public class Todo {

    public static final int MAX_TITLE_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kennung des Besuchers, dem das Todo gehört (siehe VisitorCookie)
    @NotNull
    @Column(updatable = false)
    private String visitor;

    @NotBlank
    @Size(max = MAX_TITLE_LENGTH)
    private String title;

    private boolean done;

    public Todo(String visitor, String title, boolean done) {
        this.visitor = visitor;
        this.title = title;
        this.done = done;
    }
}
