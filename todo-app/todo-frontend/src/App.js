import React from "react";
import TodoList from "./TodoList";
import "./App.css";

function App() {
  return (
    <main className="app">
      <header>
        <h1>Tagwerk</h1>
        <p>Was steht heute an?</p>
      </header>
      <TodoList />
      <footer>
        Demo: Deine Liste siehst nur du. Sie wird gelöscht, wenn der Server neu startet.
        <br />
        <a href="/swagger-ui/index.html">API-Dokumentation</a>
      </footer>
    </main>
  );
}

export default App;
