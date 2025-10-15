-- Personal Finance Tracker Database Setup Script
-- Run this script in MySQL Workbench or MySQL Command Line

-- Drop database if exists (optional - be careful!)
-- DROP DATABASE IF EXISTS personal_finance;

-- Create the database
CREATE DATABASE IF NOT EXISTS personal_finance 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Use the database
USE personal_finance;

-- Show databases to confirm creation
SHOW DATABASES;

-- Show the current database
SELECT DATABASE();

-- Create a test table to verify everything works
CREATE TABLE IF NOT EXISTS test_connection (
    id INT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(100) DEFAULT 'Database connection successful!',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert test data
INSERT INTO test_connection (message) VALUES ('Database setup completed successfully!');

-- Verify test table
SELECT * FROM test_connection;

-- Clean up test table
DROP TABLE test_connection;

-- Final confirmation
SELECT 'Database personal_finance is ready for Spring Boot application!' as status;