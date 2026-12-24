# QuickBite

Food ordering platform: browse restaurants and menus, search, cart, checkout.

- Backend: Java 21, Spring Boot 3.4, Spring Data JDBC, PostgreSQL (later: Spring Security)
- Front end (later): React + TypeScript + Vite

## Run the backend locally

Needs a PostgreSQL database `quickbite` (user/password `quickbite`), or set
`DATABASE_HOST`, `DATABASE_NAME`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`.

    cd backend
    mvn spring-boot:run          # http://localhost:8080/api/restaurants
    mvn test                     # tests use the `quickbite_test` database

On startup `schema.sql` recreates the tables and `data.sql` loads sample data
(turn off with `INIT_DB=never`).

## API so far

| Method | Path | What it does |
|---|---|---|
| GET | /api/restaurants | all restaurants with their menus |
| GET | /api/restaurants/{id} | one restaurant and its menu, 404 if missing |
