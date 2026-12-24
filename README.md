# Tagwerk

Eine Todo-App mit React im Frontend und Spring Boot im Backend. Die REST-API ist in einer
OpenAPI-Datei beschrieben, aus der das Java-Interface erzeugt wird.

**[Live-Demo öffnen](https://tagwerk-demo.onrender.com/)** (nach einer Pause braucht der kostenlose Server etwa
eine Minute zum Aufwachen)

![Tagwerk mit drei Aufgaben](docs/screenshot.png)

## Funktionen

- Aufgaben anlegen, umbenennen, abhaken und löschen
- Filter für offene und erledigte Aufgaben
- Eigene Liste pro Besucher, ohne Anmeldung (über ein Cookie)
- Verständliche Fehlermeldungen, zum Beispiel bei leerem oder zu langem Titel
- Heller und dunkler Modus, auch auf dem Handy bedienbar

## Technik

| Bereich  | Eingesetzt |
|----------|------------|
| Backend  | Java 17, Spring Boot 3.5, Spring Data JPA, H2 (im Arbeitsspeicher), OpenAPI Generator |
| Frontend | React 19, Axios, Create React App |
| Tests    | JUnit 5, Mockito, MockMvc, Jest, Testing Library, Playwright |
| Betrieb  | Docker, Render, Jenkins-Pipeline |

## Starten

**Mit Docker**, alles in einem Container:

```bash
docker build -t tagwerk .
docker run --rm -p 8085:8085 tagwerk
```

Danach läuft die App auf http://localhost:8085 und die API-Dokumentation auf
http://localhost:8085/swagger-ui/index.html.

**Zum Entwickeln** (Java 17, Maven, Node.js 22) in zwei Terminals:

```bash
cd todo-app && mvn spring-boot:run
```

```bash
cd todo-app/todo-frontend && npm install && npm start
```

Das Frontend läuft dann auf http://localhost:3000 und leitet API-Aufrufe an Port 8085 weiter.

## Tests

```bash
cd todo-app && mvn test                       # Backend
cd todo-app/todo-frontend && npm test         # Frontend

# Im Browser, während die App läuft
npx playwright install chromium               # einmalig
npm run test:e2e                              # gegen localhost:3000
BASE_URL=http://localhost:8085 npm run test:e2e   # gegen den Container
```

## API

| Methode | Pfad                | Beschreibung                       | Antworten     |
|---------|---------------------|------------------------------------|---------------|
| GET     | `/todos`            | Alle eigenen Todos                 | 200           |
| POST    | `/todos`            | Neues Todo                         | 201, 400, 409 |
| GET     | `/todos/{id}`       | Ein Todo                           | 200, 404      |
| PUT     | `/todos/{id}/title` | Titel ändern (Body: `text/plain`)  | 200, 400, 404 |
| PUT     | `/todos/{id}/done`  | Zwischen offen und erledigt wechseln | 200, 404    |
| DELETE  | `/todos/{id}`       | Todo löschen                       | 204, 404      |

Die vollständige Beschreibung steht in
[openapi.yaml](todo-app/src/main/resources/static/openapi.yaml).

## Aufbau

```
Dockerfile, render.yaml        Container und Live-Demo
todo-app/
├── src/main/java/…/todo/
│   ├── controller/            REST-Schnittstelle (setzt das erzeugte Interface um)
│   ├── service/               Regeln: Titel prüfen, nur eigene Todos, Höchstzahl
│   ├── repository/, model/    Datenbankzugriff
│   ├── visitor/               Cookie, das jedem Besucher seine Liste zuordnet
│   └── exception/             Fehlerantworten
├── src/main/resources/static/openapi.yaml
├── src/test/                  Unit- und Integrationstests
├── todo-frontend/             React-App mit Jest- und Playwright-Tests
└── jenkinsfile                CI-Pipeline
```

## Grenzen

- Die Daten liegen im Arbeitsspeicher und sind nach einem Neustart weg. Für echten Betrieb
  bräuchte es zum Beispiel PostgreSQL mit Flyway.
- Das Cookie ersetzt keine Anmeldung. Auf einem anderen Gerät beginnt man mit einer leeren Liste.

## Herkunft

Das Projekt entstand im Juni und Juli 2025 bei meinem damaligen Arbeitgeber. Die allererste
Fassung, ein kleines Java-Programm, stammt von einem Kollegen. Backend, REST-API, Frontend, Tests und
Jenkins-Pipeline habe ich darauf aufgebaut. Im Dezember 2026 kamen neuer Name, Überarbeitung und
Live-Demo dazu, mit Unterstützung von Claude Code.
