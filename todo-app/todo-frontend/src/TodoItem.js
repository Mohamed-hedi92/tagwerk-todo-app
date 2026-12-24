import React, { useState } from "react";

const MAX_TITLE_LENGTH = 200;

function TodoItem({ todo, onToggle, onDelete, onRename }) {
  const [editing, setEditing] = useState(false);
  const [title, setTitle] = useState(todo.title);

  const startEditing = () => {
    setTitle(todo.title);
    setEditing(true);
  };

  const save = async (event) => {
    event.preventDefault();
    if (!title.trim()) return;
    // Bei einem Fehler bleibt das Feld offen, damit die Eingabe nicht verloren geht
    if (await onRename(title.trim())) setEditing(false);
  };

  if (editing) {
    return (
      <li>
        <form className="edit-form" onSubmit={save}>
          <input
            aria-label="Titel bearbeiten"
            value={title}
            maxLength={MAX_TITLE_LENGTH}
            autoFocus
            onChange={(e) => setTitle(e.target.value)}
            onKeyDown={(e) => e.key === "Escape" && setEditing(false)}
          />
          <button type="submit" className="primary" disabled={!title.trim()}>
            Speichern
          </button>
          <button type="button" onClick={() => setEditing(false)}>
            Abbrechen
          </button>
        </form>
      </li>
    );
  }

  return (
    <li className={todo.done ? "done" : ""}>
      <label>
        <input type="checkbox" checked={todo.done} onChange={onToggle} />
        <span>{todo.title}</span>
      </label>
      <button type="button" onClick={startEditing}>
        Bearbeiten
      </button>
      <button type="button" className="danger" onClick={onDelete}>
        Löschen
      </button>
    </li>
  );
}

export default TodoItem;
