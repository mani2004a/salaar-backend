-- ============================================================
--  Salaar Store — MySQL Schema
--  Run once to create the database, then let JPA manage tables
-- ============================================================

CREATE DATABASE IF NOT EXISTS salaar_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE salaar_db;

-- ── users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL,
    password   VARCHAR(255)  NOT NULL,        -- BCrypt hash
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE INDEX idx_users_email ON users (email);

-- ── products ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS products (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(200)   NOT NULL,
    category       VARCHAR(100)   NOT NULL,
    price          DECIMAL(10,2)  NOT NULL,
    original_price DECIMAL(10,2),
    rating         DOUBLE,
    reviews        INT            DEFAULT 0,
    stock          INT            DEFAULT 0,
    image          VARCHAR(20),
    description    TEXT
);

CREATE INDEX idx_products_category ON products (category);

-- ── orders ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS orders (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT         NOT NULL,
    subtotal   DECIMAL(10,2)  NOT NULL,
    shipping   DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    total      DECIMAL(10,2)  NOT NULL,
    status     VARCHAR(50)    NOT NULL DEFAULT 'Confirmed',
    created_at DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_orders_user_id    ON orders (user_id);
CREATE INDEX idx_orders_created_at ON orders (created_at);
CREATE INDEX idx_orders_status     ON orders (status);

-- ── order_details ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS order_details (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT        NOT NULL,
    product_id BIGINT        NOT NULL,
    quantity   INT           NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_od_order   FOREIGN KEY (order_id)   REFERENCES orders   (id),
    CONSTRAINT fk_od_product FOREIGN KEY (product_id) REFERENCES products  (id)
);

CREATE INDEX idx_order_details_order_id   ON order_details (order_id);
CREATE INDEX idx_order_details_product_id ON order_details (product_id);
