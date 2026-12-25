# QuickBite

Food ordering platform: browse restaurants and menus, search, cart, checkout.

- Backend: Java 21, Spring Boot 3.4, Spring Security, Spring Data JDBC, PostgreSQL
- Front end: React 19 + TypeScript + Vite, React Router

## Run everything with Docker

    docker compose up --build    # Postgres + app, open http://localhost:8080

Deploying to AWS (ECR, App Runner, RDS): see [docs/DEPLOY.md](docs/DEPLOY.md).

## Run the backend locally

Needs a PostgreSQL database `quickbite` (user/password `quickbite`), or set
`DATABASE_HOST`, `DATABASE_NAME`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`.

    cd backend
    mvn spring-boot:run          # http://localhost:8080/api/restaurants
    mvn test                     # tests use the `quickbite_test` database

Tables and sample data are created by Flyway migrations in
`backend/src/main/resources/db/migration` the first time the app starts.

## Run the front end

    cd frontend
    npm install
    npm run dev                  # http://localhost:5173, forwards /api to the backend on :8080

Pages: restaurants with search, log in / sign up, cart, orders.

## API

| Method | Path | What it does |
|---|---|---|
| GET | /api/restaurants | all restaurants with their menus; `?q=` searches restaurant and dish names |
| GET | /api/restaurants/{id} | one restaurant and its menu, 404 if missing |
| POST | /api/auth/signup | JSON `email, password, first_name, last_name`; 201, 409 if email taken, 400 if invalid |
| POST | /api/auth/login | form fields `email, password`; 200 and a session cookie, 401 if wrong |
| POST | /api/auth/logout | ends the session |
| GET | /api/auth/me | the logged-in customer, 401 if not logged in |

| GET | /api/cart | my cart: lines with current menu prices and the total |
| POST | /api/cart/items | JSON `menu_item_id, quantity` (default 1); adds to an existing line |
| PATCH | /api/cart/items/{menuItemId} | JSON `quantity`; 0 removes the line |
| DELETE | /api/cart | empties the cart |
| POST | /api/cart/checkout | turns the cart into an order; 400 if the cart is empty |
| GET | /api/orders | my orders, newest first |

Menus are public; everything else needs a logged-in session. Passwords are stored as BCrypt hashes.

## Design notes

- **Schema changes** are versioned Flyway migrations, so a deploy never drops data.
- **Money** is `NUMERIC(10,2)` in Postgres and `BigDecimal` in Java, never `double`.
- **Cart total is computed, not stored**, from the lines and the menu's current prices, so it can't get out of sync.
- **Orders copy name and price** at checkout, so a later menu change doesn't rewrite past orders.
- **Add to cart is one atomic SQL statement** (`INSERT ... ON CONFLICT DO UPDATE`), so simultaneous adds don't lose updates.
- **Checkout locks the cart row** (`SELECT ... FOR UPDATE`) inside one transaction. `CartConcurrencyTest` fires 10 checkouts of the same cart at once: with the lock it makes exactly 1 order; with the lock removed it made 10.
