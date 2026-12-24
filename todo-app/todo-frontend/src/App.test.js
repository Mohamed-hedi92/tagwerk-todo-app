import React from "react";
import { render, screen } from "@testing-library/react";
import App from "./App";
import { todoApi } from "./api";
import "@testing-library/jest-dom";

jest.mock("./api", () => ({ todoApi: { getAll: jest.fn() } }));

test("zeigt den Namen der App und die leere Liste", async () => {
  todoApi.getAll.mockResolvedValue({ data: [] });
  render(<App />);
  expect(screen.getByRole("heading", { name: "Tagwerk" })).toBeInTheDocument();
  expect(await screen.findByText(/Noch nichts geplant/)).toBeInTheDocument();
});
