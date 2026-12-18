CREATE DATABASE IF NOT EXISTS carwash_db;
USE carwash_db;

CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    plate VARCHAR(20) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    category VARCHAR(20) NOT NULL,       -- BASIC, INTERIOR, DETAILING
    base_price DOUBLE NOT NULL,
    duration_min INT NOT NULL
);

CREATE TABLE IF NOT EXISTS bays (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'FREE'   -- FREE / BUSY
);

CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    service_id INT NOT NULL,
    bay_id INT NULL,
    status VARCHAR(15) NOT NULL DEFAULT 'QUEUED', -- QUEUED / IN_PROGRESS / COMPLETED
    total DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (service_id) REFERENCES services(id),
    FOREIGN KEY (bay_id) REFERENCES bays(id)
);

INSERT INTO services (name, category, base_price, duration_min) VALUES
 ('Basic Wash',      'BASIC',     200, 20),
 ('Interior Polish', 'INTERIOR',  400, 40),
 ('Full Detailing',  'DETAILING', 1200, 120);

INSERT INTO bays (name) VALUES ('Bay 1'), ('Bay 2'), ('Bay 3');

USE carwash_db;
SET SQL_SAFE_UPDATES = 0;

