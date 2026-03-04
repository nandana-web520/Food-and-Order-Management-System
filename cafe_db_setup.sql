-- ============================================
--  CAFE MANAGEMENT SYSTEM - MySQL Setup
-- ============================================

CREATE DATABASE IF NOT EXISTS cafe_db;
USE cafe_db;

-- 1. USERS TABLE (Login)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'staff',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. CATEGORIES TABLE (Parent)
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

-- 3. MENU_ITEMS TABLE (Child of categories)
CREATE TABLE IF NOT EXISTS menu_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    category_id INT NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE CASCADE
);

-- 4. CUSTOMERS TABLE (Parent)
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. ORDERS TABLE (Child of customers)
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) DEFAULT 0.00,
    status VARCHAR(30) DEFAULT 'Pending',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL
);

-- 6. ORDER_ITEMS TABLE (Child of orders & menu_items)
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
);

-- ============================================
-- SAMPLE DATA
-- ============================================

-- Default admin user (password: admin123)
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin');
INSERT INTO users (username, password, role) VALUES ('staff1', 'staff123', 'staff');

-- Categories
INSERT INTO categories (category_name, description) VALUES
('Hot Beverages', 'Coffee, Tea and more'),
('Cold Beverages', 'Iced drinks and shakes'),
('Snacks', 'Light bites and pastries'),
('Main Course', 'Meals and sandwiches'),
('Desserts', 'Sweets and cakes');

-- Menu Items
INSERT INTO menu_items (item_name, price, category_id) VALUES
('Espresso', 2.50, 1),
('Cappuccino', 3.50, 1),
('Latte', 3.75, 1),
('Green Tea', 2.00, 1),
('Iced Coffee', 4.00, 2),
('Mango Smoothie', 4.50, 2),
('Cold Brew', 4.25, 2),
('Croissant', 2.75, 3),
('Muffin', 2.50, 3),
('Club Sandwich', 6.50, 4),
('Pasta', 8.00, 4),
('Cheesecake', 5.00, 5),
('Brownie', 3.50, 5);

-- Sample customers
INSERT INTO customers (name, phone, email) VALUES
('John Doe', '9876543210', 'john@email.com'),
('Jane Smith', '9123456789', 'jane@email.com');
