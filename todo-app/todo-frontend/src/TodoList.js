import React, { useCallback, useEffect, useState } from "react";
import { todoApi } from "./api";
import TodoItem from "./TodoItem";

const FILTERS = {
  Alle: () => true,
  Offen: (todo) => !todo.done,
  Erledigt: (todo) => todo.done,
};

function TodoList() {
  const [todos, setTodos] = useState([]);
  const [newTitle, setNewTitle] = useState("");
  const [filter, setFilter] = useState("Alle");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Führt einen API-Aufruf aus und zeigt bei einem Fehler die Meldung des Servers
  const run = useCallback(async (action, fallbackMessage) => {
    try {
      setError(null);
      await action();
      return true;
    } catch (err) {
      setError(err.response?.data?.message || fallbackMessage);
      return false;
    }
  }, []);

  const loadTodos = useCallback(async () => {
    const res = await todoApi.getAll();
    setTodos(res.data);
  }, []);

  useEffect(() => {
    run(loadTodos, "Todos konnten nicht geladen werden. Bitte später erneut versuchen.").finally(
      () => setLoading(false)
    );
  }, [run, loadTodos]);

  const change = (request, fallbackMessage) =>
    run(async () => {
      await request();
      await loadTodos();
    }, fallbackMessage);

  const addTodo = async (event) => {
    event.preventDefault();
    const title = newTitle.trim();
    if (!title) return;
    if (await change(() => todoApi.create(title), "Todo konnte nicht hinzugefügt werden.")) {
      setNewTitle("");
    }
  };

  const visible = todos.filter(FILTERS[filter]);
  const openCount = todos.filter(FILTERS.Offen).length;

  return (
    <section>
      {error && (
        <div className="error-banner" role="alert">
          {error}
          <button type="button" aria-label="Meldung schließen" onClick={() => setError(null)}>
            ×
          </button>
        </div>
      )}

      <form className="todo-input" onSubmit={addTodo}>
        <input
          type="text"
          name="new-todo"
          aria-label="Neue Aufgabe"
          placeholder="Neue Aufgabe"
          maxLength={200}
          value={newTitle}
          onChange={(e) => setNewTitle(e.target.value)}
        />
        <button id="add-todo" type="submit" className="primary">
          Hinzufügen
        </button>
      </form>

      {todos.length > 0 && (
        <div className="toolbar">
          <span>{openCount === 0 ? "Alles erledigt!" : `${openCount} von ${todos.length} offen`}</span>
          <div role="group" aria-label="Aufgaben filtern">
            {Object.keys(FILTERS).map((name) => (
              <button
                key={name}
                type="button"
                aria-pressed={filter === name}
                onClick={() => setFilter(name)}
              >
                {name}
              </button>
            ))}
          </div>
        </div>
      )}

      {loading ? (
        <p className="hint">Lade Todos...</p>
      ) : visible.length === 0 ? (
        <p className="hint">
          {todos.length === 0
            ? "Noch nichts geplant. Leg deine erste Aufgabe an!"
            : "Keine Aufgaben in dieser Ansicht."}
        </p>
      ) : (
        <ul>
          {visible.map((todo) => (
            <TodoItem
              key={todo.id}
              todo={todo}
              onToggle={() =>
                change(() => todoApi.toggleDone(todo.id), "Status konnte nicht geändert werden.")
              }
              onDelete={() =>
                change(() => todoApi.delete(todo.id), "Todo konnte nicht gelöscht werden.")
              }
              onRename={(title) =>
                change(
                  () => todoApi.updateTitle(todo.id, title),
                  "Titel konnte nicht aktualisiert werden."
                )
              }
            />
          ))}
        </ul>
      )}
    </section>
  );
}

export default TodoList;
