import axios from "axios";

// Frontend und API laufen unter derselben Adresse. In der Entwicklung leitet
// der React-Server die Aufrufe an localhost:8085 weiter (siehe setupProxy.js).
const api = axios.create({
  headers: { "Content-Type": "application/json" },
});

export const todoApi = {
  getAll: () => api.get("/todos"),
  create: (title) => api.post("/todos", { title }),
  delete: (id) => api.delete(`/todos/${id}`),
  toggleDone: (id) => api.put(`/todos/${id}/done`),
  updateTitle: (id, newTitle) =>
    api.put(`/todos/${id}/title`, newTitle, {
      headers: { "Content-Type": "text/plain" },
    }),
};
