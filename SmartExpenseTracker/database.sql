-- ============================================================
-- Smart Expense Tracker - Database Schema
-- Author: Internship Project
-- Description: MySQL schema for expense tracker application
-- Run this script in MySQL Workbench or MySQL CLI
-- ============================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS expense_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Use the database
USE expense_tracker;

-- ============================================================
-- TABLE 1: users
-- Stores registered user accounts
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    fullname    VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,          -- SHA-256 hashed
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE 2: expenses
-- Stores expense records linked to users
-- ============================================================
CREATE TABLE IF NOT EXISTS expenses (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    amount        DECIMAL(10,2) NOT NULL,
    category      VARCHAR(50)  NOT NULL,         -- Food, Transport, etc.
    payment_mode  VARCHAR(50)  NOT NULL,         -- Cash, Card, UPI, etc.
    expense_date  DATE         NOT NULL,
    description   TEXT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Index for faster filtering by user and date
CREATE INDEX idx_expense_user_date ON expenses(user_id, expense_date);
CREATE INDEX idx_expense_category   ON expenses(user_id, category);

-- ============================================================
-- TABLE 3: income
-- Stores income records linked to users
-- ============================================================
CREATE TABLE IF NOT EXISTS income (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    source       VARCHAR(100)  NOT NULL,         -- Salary, Freelance, etc.
    income_date  DATE          NOT NULL,
    description  TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Index for faster filtering by user and date
CREATE INDEX idx_income_user_date ON income(user_id, income_date);

-- ============================================================
-- TABLE 4: budget
-- Stores monthly budget targets per user
-- ============================================================
CREATE TABLE IF NOT EXISTS budget (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT  NOT NULL,
    month       INT  NOT NULL CHECK (month BETWEEN 1 AND 12),
    year        INT  NOT NULL,
    amount      DECIMAL(10,2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_budget (user_id, month, year),   -- one budget per month
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Data (for testing)
-- ============================================================

-- Demo User: email = demo@example.com, password = password123
INSERT INTO users (fullname, email, password) VALUES
  ('Demo User', 'demo@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f');

-- Sample Expenses
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 250.00, 'Food',       'UPI',  '2026-05-01', 'Lunch at restaurant'),
  (1, 1500.00, 'Transport', 'Cash', '2026-05-03', 'Cab fare for office'),
  (1, 500.00,  'Shopping',  'Card', '2026-05-05', 'Bought stationery'),
  (1, 800.00,  'Food',      'UPI',  '2026-05-10', 'Groceries from supermarket'),
  (1, 2000.00, 'Bills',     'Card', '2026-05-12', 'Electricity bill payment'),
  (1, 350.00,  'Entertainment', 'UPI', '2026-05-15', 'Movie tickets'),
  (1, 1200.00, 'Health',    'Cash', '2026-05-18', 'Doctor visit and medicines');

-- Sample Income
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 50000.00, 'Salary',    '2026-05-01', 'Monthly salary - May 2026'),
  (1, 5000.00,  'Freelance', '2026-05-10', 'Web design project'),
  (1, 2000.00,  'Other',     '2026-05-20', 'Cashback rewards');

-- Sample Budget
INSERT INTO budget (user_id, month, year, amount) VALUES
  (1, 5, 2026, 30000.00);
