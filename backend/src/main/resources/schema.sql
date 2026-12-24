DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS menu_items;
DROP TABLE IF EXISTS restaurants;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    id         BIGSERIAL PRIMARY KEY,
    email      TEXT UNIQUE NOT NULL,
    password   TEXT NOT NULL,
    enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    first_name TEXT,
    last_name  TEXT
);

CREATE TABLE restaurants (
    id        BIGSERIAL PRIMARY KEY,
    name      TEXT NOT NULL,
    address   TEXT,
    phone     TEXT,
    image_url TEXT
);

CREATE TABLE menu_items (
    id            BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants (id) ON DELETE CASCADE,
    name          TEXT NOT NULL,
    description   TEXT,
    price         NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    image_url     TEXT
);
CREATE INDEX idx_menu_items_restaurant ON menu_items (restaurant_id);

-- one cart per customer
CREATE TABLE carts (
    id          BIGSERIAL PRIMARY KEY,
    customer_id BIGINT UNIQUE NOT NULL REFERENCES customers (id) ON DELETE CASCADE
);

CREATE TABLE cart_items (
    id           BIGSERIAL PRIMARY KEY,
    cart_id      BIGINT NOT NULL REFERENCES carts (id) ON DELETE CASCADE,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items (id) ON DELETE CASCADE,
    quantity     INT NOT NULL CHECK (quantity > 0),
    UNIQUE (cart_id, menu_item_id)
);

CREATE TABLE orders (
    id          BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers (id),
    total_price NUMERIC(10, 2) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- name and price are copied at checkout, so later menu changes don't rewrite old orders
CREATE TABLE order_items (
    id           BIGSERIAL PRIMARY KEY,
    order_id     BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    menu_item_id BIGINT,
    name         TEXT NOT NULL,
    price        NUMERIC(10, 2) NOT NULL,
    quantity     INT NOT NULL CHECK (quantity > 0)
);
