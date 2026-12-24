package com.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.example.todo.TodoAppApplication;
import org.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Die REST-Schnittstelle von der Anfrage bis zur Datenbank. */
@SpringBootTest(classes = TodoAppApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TodoApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private TodoRepository repository;

    private Cookie anna;
    private Cookie ben;

    @BeforeEach
    void setup() throws Exception {
        repository.deleteAll();
        anna = newVisitor();
        ben = newVisitor();
    }

    private Cookie newVisitor() throws Exception {
        return mvc.perform(get("/todos")).andReturn().getResponse().getCookie("visitor");
    }

    private long create(Cookie visitor, String title) throws Exception {
        String body = mvc.perform(post("/todos").cookie(visitor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("title", title))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.done").value(false))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    @Test
    void firstVisitSetsProtectedCookie() throws Exception {
        mvc.perform(get("/todos").secure(true))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("visitor", true))
                .andExpect(cookie().secure("visitor", true));
        mvc.perform(get("/todos").cookie(anna)).andExpect(cookie().doesNotExist("visitor"));
    }

    @Test
    void invalidCookieIsReplaced() throws Exception {
        mvc.perform(get("/todos").cookie(new Cookie("visitor", "erfunden")))
                .andExpect(cookie().exists("visitor"));
    }

    @Test
    void createReadUpdateDelete() throws Exception {
        long id = create(anna, "Bücher zurückgeben");

        mvc.perform(get("/todos/" + id).cookie(anna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Bücher zurückgeben"));

        mvc.perform(put("/todos/" + id + "/title").cookie(anna)
                        .contentType(MediaType.TEXT_PLAIN).content("Neuer Titel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Neuer Titel"));

        mvc.perform(put("/todos/" + id + "/done").cookie(anna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));

        mvc.perform(delete("/todos/" + id).cookie(anna)).andExpect(status().isNoContent());
        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    void everyVisitorHasTheirOwnList() throws Exception {
        long id = create(anna, "Annas Todo");

        mvc.perform(get("/todos").cookie(anna)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/todos").cookie(ben)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(delete("/todos/" + id).cookie(ben)).andExpect(status().isNotFound());
        assertTrue(repository.findById(id).isPresent());
    }

    @Test
    void postWithIdDoesNotOverwriteExistingTodo() throws Exception {
        long id = create(anna, "Original");

        mvc.perform(post("/todos").cookie(anna).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + id + ",\"title\":\"Überschrieben\"}"))
                .andExpect(status().isCreated());

        assertEquals("Original", repository.findById(id).orElseThrow().getTitle());
        assertEquals(2, repository.count());
    }

    @Test
    void invalidTitlesReturn400WithMessage() throws Exception {
        long id = create(anna, "Gültig");

        for (String body : new String[]{"{}", "{\"title\":\"  \"}", "{\"title\":\"" + "x".repeat(201) + "\"}"}) {
            mvc.perform(post("/todos").cookie(anna).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
        mvc.perform(put("/todos/" + id + "/title").cookie(anna)
                        .contentType(MediaType.TEXT_PLAIN).content("   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Titel darf nicht leer sein"));
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mvc.perform(get("/todos/9999").cookie(anna)).andExpect(status().isNotFound());
        mvc.perform(delete("/todos/9999").cookie(anna)).andExpect(status().isNotFound());
        mvc.perform(put("/todos/9999/done").cookie(anna)).andExpect(status().isNotFound());
    }

    @Test
    void h2ConsoleIsNotReachable() throws Exception {
        mvc.perform(get("/h2-console")).andExpect(status().isNotFound());
    }
}
