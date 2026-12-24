# Baut Frontend und Backend zu einem einzigen Container zusammen.

FROM node:22-alpine AS frontend
WORKDIR /app
COPY todo-app/todo-frontend/package.json todo-app/todo-frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY todo-app/todo-frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY todo-app/pom.xml ./
COPY todo-app/src ./src
# Spring Boot liefert alles unter static/ als Webseite aus
COPY --from=frontend /app/build ./src/main/resources/static
# Die Tests laufen vor dem Merge, nicht bei jedem Deploy
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre
RUN useradd --system tagwerk
USER tagwerk
COPY --from=backend /app/target/todo-app-1.0.0.jar /app.jar
EXPOSE 8085
# Der kostenlose Server hat 512 MB Arbeitsspeicher
CMD ["java", "-XX:MaxRAMPercentage=60", "-XX:+UseSerialGC", "-jar", "/app.jar"]
