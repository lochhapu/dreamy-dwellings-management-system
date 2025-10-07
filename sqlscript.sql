-- ======================================
-- Hotel & Restaurant Management Database
-- ======================================

-- Create and use database
CREATE DATABASE dreamydwellingsdb;
USE dreamydwellingsdb;

-- Drop existing tables if any (for clean setup)
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS restaurant_items;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS customers;

-- ======================================
-- Table: customers
-- ======================================
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE
);

-- Dummy data for customers
INSERT INTO customers (name, phone, email) VALUES
('John Doe', '0711234567', 'john@example.com'),
('Alice Smith', '0717654321', 'alice@example.com'),
('Bob Brown', '0719876543', 'bob@example.com');

-- ======================================
-- Table: rooms
-- ======================================
CREATE TABLE rooms (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(10) NOT NULL UNIQUE,  -- e.g., 101, 102
    room_type VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('available','booked') DEFAULT 'available',
    floor_number INT NOT NULL,
    capacity INT NOT NULL
);

-- Dummy data for rooms
INSERT INTO rooms (room_number, room_type, price, status, floor_number, capacity) VALUES
('101', 'Single', 50.00, 'available', 1, 1),
('102', 'Double', 80.00, 'booked', 1, 2),
('201', 'Suite', 150.00, 'available', 2, 4);

-- ======================================
-- Table: bookings
-- ======================================
CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('active','cancelled','completed') DEFAULT 'active',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

-- Dummy data for bookings
INSERT INTO bookings (customer_id, room_id, check_in, check_out, total_amount, status) VALUES
(1, 2, '2025-10-05', '2025-10-10', 400.00, 'active'),
(2, 1, '2025-10-07', '2025-10-09', 100.00, 'completed');

-- ======================================
-- Table: restaurant_items
-- ======================================
CREATE TABLE restaurant_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category ENUM('starter','main','dessert') NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

-- Dummy data for restaurant items
INSERT INTO restaurant_items (name, category, price) VALUES
('Tomato Soup', 'starter', 5.00),
('Grilled Chicken', 'main', 12.00),
('Chocolate Cake', 'dessert', 6.50);

-- ======================================
-- Table: orders
-- ======================================
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    order_status ENUM('pending','served','cancelled') DEFAULT 'pending',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (item_id) REFERENCES restaurant_items(item_id)
);

-- Dummy data for orders
INSERT INTO orders (customer_id, item_id, quantity, total, order_status) VALUES
(1, 1, 2, 10.00, 'served'),
(1, 2, 1, 12.00, 'pending'),
(2, 3, 2, 13.00, 'served');

-- ======================================
-- Table: payments
-- ======================================
CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT,
    order_id INT,
    amount DECIMAL(10,2) NOT NULL,
    payment_type ENUM('cash','cheque','card','online','other') NOT NULL,
    date DATETIME NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- Dummy data for payments
INSERT INTO payments (booking_id, order_id, amount, payment_type, date) VALUES
(1, NULL, 400.00, 'card', '2025-10-05 14:00:00'),
(NULL, 1, 10.00, 'cash', '2025-10-05 18:00:00'),
(NULL, 3, 13.00, 'online', '2025-10-07 19:00:00');

-- ======================================
-- Table: Staff
-- ======================================
CREATE TABLE staff (
    staff_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('admin', 'receptionist', 'restaurant_staff') NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    status ENUM('active', 'inactive') DEFAULT 'active'
);

-- Dummy data for staff
INSERT INTO staff (name, username, password, role, email, phone) VALUES
('Manager John', 'admin1', 'admin123', 'admin', 'admin@hotel.com', '0711111111'),
('Alice Reception', 'recept1', 'recept123', 'receptionist', 'recept@hotel.com', '0722222222'),
('Chef Bob', 'chef1', 'chef123', 'restaurant_staff', 'chef@hotel.com', '0733333333');
