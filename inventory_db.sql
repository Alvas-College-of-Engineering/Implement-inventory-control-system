-- inventory_db.sql
-- Run this file in MySQL to create the database, table, and sample products.

CREATE DATABASE IF NOT EXISTS inventory_db;
USE inventory_db;

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    price DOUBLE NOT NULL DEFAULT 0.0,
    minimum_stock INT NOT NULL DEFAULT 0
);

INSERT INTO products(product_name, quantity, price, minimum_stock) VALUES
('Laptop', 10, 55000, 3),
('Mouse', 50, 500, 10),
('Keyboard', 20, 1200, 5);
