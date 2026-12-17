-- Smart Food Waste Management & Donation System
-- MySQL 8+ Database Schema & Sample Data Script

CREATE DATABASE IF NOT EXISTS food_donation_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE food_donation_db;

-- 1. Donor Table
CREATE TABLE IF NOT EXISTS donor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    organization_type VARCHAR(60) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(25) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(80) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. NGO Table
CREATE TABLE IF NOT EXISTS ngo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    registration_number VARCHAR(80) NOT NULL UNIQUE,
    contact_person VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(25) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(80) NOT NULL,
    capacity_kg DOUBLE DEFAULT 100.0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Donation Table
CREATE TABLE IF NOT EXISTS donation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_id BIGINT NOT NULL,
    food_name VARCHAR(150) NOT NULL,
    food_type VARCHAR(60) NOT NULL,
    quantity_kg DOUBLE NOT NULL,
    servings_count INT DEFAULT NULL,
    pickup_location VARCHAR(255) NOT NULL,
    expiry_time DATETIME NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_donation_donor FOREIGN KEY (donor_id) REFERENCES donor(id) ON DELETE CASCADE
);

-- 4. CollectionRequest Table
CREATE TABLE IF NOT EXISTS collection_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donation_id BIGINT NOT NULL,
    ngo_id BIGINT NOT NULL,
    requested_quantity_kg DOUBLE NOT NULL,
    pickup_notes VARCHAR(300) DEFAULT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at DATETIME DEFAULT NULL,
    collected_at DATETIME DEFAULT NULL,
    CONSTRAINT fk_request_donation FOREIGN KEY (donation_id) REFERENCES donation(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_ngo FOREIGN KEY (ngo_id) REFERENCES ngo(id) ON DELETE CASCADE
);

-- Helpful Indexes
CREATE INDEX idx_donation_status ON donation(status);
CREATE INDEX idx_donation_expiry ON donation(expiry_time);
CREATE INDEX idx_request_donation ON collection_request(donation_id);
CREATE INDEX idx_request_ngo ON collection_request(ngo_id);
