# One image that serves both the API and the React app (same origin, so the session cookie just works).

# 1) Build the React app
FROM node:22-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2) Build the Spring Boot jar, with the React build inside it as static files
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn -q -B dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /app/dist ./src/main/resources/static
RUN mvn -q -B package -DskipTests

# 3) Small runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system quickbite
USER quickbite
COPY --from=backend /app/target/quickbite-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
