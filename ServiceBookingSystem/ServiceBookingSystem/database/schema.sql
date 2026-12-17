-- Run this in MySQL Workbench (File > Open SQL Script, then the lightning-bolt Execute button).
CREATE DATABASE IF NOT EXISTS service_booking;
USE service_booking;

CREATE TABLE IF NOT EXISTS service_bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    vehicle_registration VARCHAR(20) NOT NULL,
    vehicle_model VARCHAR(100) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(10) NOT NULL
);
