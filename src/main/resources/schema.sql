-- Smart Vehicle Management System - Database Schema (MySQL 8)
-- VTU 25BCS302 (OOP with Java, Module 3)

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicle_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255),
    base_maintenance_rate DOUBLE NOT NULL DEFAULT 1500.0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS owners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    license_number VARCHAR(40) NOT NULL UNIQUE,
    city VARCHAR(80),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_owner_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_type VARCHAR(30) NOT NULL,
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(80) NOT NULL,
    manufacture_year INT NOT NULL,
    color VARCHAR(40) NOT NULL,
    purchase_price DOUBLE NOT NULL,
    odometer_km DOUBLE NOT NULL DEFAULT 0.0,
    status VARCHAR(25) NOT NULL,
    owner_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- MotorVehicle fields (FourWheeler & Car)
    engine_capacity_cc INT,
    fuel_type VARCHAR(30),
    mileage_kmpl DOUBLE,
    -- TwoWheeler fields
    has_gear BOOLEAN,
    bike_type VARCHAR(30),
    two_wheeler_cc INT,
    -- FourWheeler fields
    number_of_doors INT,
    seating_capacity INT,
    transmission_type VARCHAR(30),
    -- Car fields (Multilevel inheritance: Vehicle -> MotorVehicle -> FourWheeler -> Car)
    body_type VARCHAR(30),
    has_sunroof BOOLEAN,
    airbag_count INT,
    -- ElectricVehicle fields
    battery_capacity_kwh DOUBLE,
    range_per_charge_km INT,
    charging_time_hours DOUBLE,
    -- CommercialVehicle fields
    payload_capacity_tons DOUBLE,
    axle_count INT,
    permit_type VARCHAR(40),
    CONSTRAINT fk_vehicle_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE,
    CONSTRAINT fk_vehicle_category FOREIGN KEY (category_id) REFERENCES vehicle_categories(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS maintenance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    service_type VARCHAR(80) NOT NULL,
    description VARCHAR(500) NOT NULL,
    service_date DATE NOT NULL,
    next_service_date DATE,
    cost DOUBLE NOT NULL,
    service_center VARCHAR(120) NOT NULL,
    status VARCHAR(25) NOT NULL,
    odometer_at_service DOUBLE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_maintenance_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS insurance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    policy_number VARCHAR(50) NOT NULL UNIQUE,
    provider_name VARCHAR(100) NOT NULL,
    policy_type VARCHAR(40) NOT NULL,
    premium_amount DOUBLE NOT NULL,
    coverage_amount DOUBLE NOT NULL,
    start_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(25) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_insurance_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    vehicle_id BIGINT,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    type VARCHAR(30) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notification_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);
