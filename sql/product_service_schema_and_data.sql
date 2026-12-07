CREATE DATABASE IF NOT EXISTS product_db;
USE product_db;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

INSERT INTO products (sku, name, description, price) VALUES
('SKU-IPHONE-15', 'iPhone 15', 'Apple iPhone 15 128GB', 79999.00),
('SKU-S24-ULTRA', 'Samsung S24 Ultra', 'Samsung Galaxy S24 Ultra 256GB', 124999.00),
('SKU-PIXEL-9', 'Google Pixel 9', 'Google Pixel 9 128GB', 74999.00),
('SKU-ONEPLUS-12', 'OnePlus 12', 'OnePlus 12 256GB', 64999.00),
('SKU-XIAOMI-14', 'Xiaomi 14', 'Xiaomi 14 256GB', 59999.00)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price);
