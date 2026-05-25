-- ============================================================
-- Smart Expense Tracker - Multi-Month Sample Data
-- Description: Run this script to populate the database with
--              realistic data spanning the last 6 months.
--              This will fill the Monthly Expense Trend Bar Chart,
--              Category Breakdown Pie Chart, and Monthly Summaries.
-- Target User: Demo User (user_id = 1)
-- ============================================================

USE expense_tracker;

-- Clear previous test data for Demo User to avoid noise (Optional)
DELETE FROM expenses WHERE user_id = 1;
DELETE FROM income WHERE user_id = 1;
DELETE FROM budget WHERE user_id = 1;

-- ────────────────────────────────────────────────────────────
-- 1. INCOME DATA (Salary & Freelance)
-- ────────────────────────────────────────────────────────────

-- 5 Months Ago
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 50000.00, 'Salary', DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), 'Monthly Salary'),
  (1, 4500.00, 'Freelance', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 10 DAY), 'Website maintenance');

-- 4 Months Ago
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 50000.00, 'Salary', DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), 'Monthly Salary'),
  (1, 8000.00, 'Freelance', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 15 DAY), 'UI design consulting');

-- 3 Months Ago
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 50000.00, 'Salary', DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), 'Monthly Salary');

-- 2 Months Ago
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 52000.00, 'Salary', DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), 'Monthly Salary (with increment)'),
  (1, 3500.00, 'Other', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 20 DAY), 'Annual stock dividend');

-- 1 Month Ago
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 52000.00, 'Salary', DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), 'Monthly Salary');

-- Current Month
INSERT INTO income (user_id, amount, source, income_date, description) VALUES
  (1, 52000.00, 'Salary', CURRENT_DATE(), 'Monthly Salary'),
  (1, 6000.00, 'Freelance', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 5 DAY), 'Mobile app setup');


-- ────────────────────────────────────────────────────────────
-- 2. BUDGET DATA
-- ────────────────────────────────────────────────────────────
INSERT INTO budget (user_id, month, year, amount) VALUES
  (1, MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH)), YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH)), 28000.00),
  (1, MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH)), YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH)), 28000.00),
  (1, MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH)), YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH)), 28000.00),
  (1, MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH)), YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH)), 30000.00),
  (1, MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH)), 30000.00),
  (1, MONTH(CURRENT_DATE()), YEAR(CURRENT_DATE()), 30000.00);


-- ────────────────────────────────────────────────────────────
-- 3. EXPENSE DATA
-- ────────────────────────────────────────────────────────────

-- === 5 Months Ago ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 8500.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 1 DAY), 'House Rent'),
  (1, 1800.00, 'Bills', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 3 DAY), 'Electricity Bill'),
  (1, 4500.00, 'Food', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 5 DAY), 'Monthly Groceries'),
  (1, 2400.00, 'Transport', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 8 DAY), 'Weekly fuel/cab fare'),
  (1, 3500.00, 'Shopping', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 12 DAY), 'Winter Clothes purchase'),
  (1, 1200.00, 'Entertainment', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 5 MONTH), INTERVAL 20 DAY), 'Dinner & Movie night');

-- === 4 Months Ago ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 8500.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 1 DAY), 'House Rent'),
  (1, 1950.00, 'Bills', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 3 DAY), 'Electricity & Water Bill'),
  (1, 5200.00, 'Food', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 6 DAY), 'Groceries & Dining out'),
  (1, 2100.00, 'Transport', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 10 DAY), 'Fuel refill'),
  (1, 1500.00, 'Health', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 15 DAY), 'Dental cleaning checkup'),
  (1, 6000.00, 'Education', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 4 MONTH), INTERVAL 18 DAY), 'Online Certification Course');

-- === 3 Months Ago ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 8500.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 1 DAY), 'House Rent'),
  (1, 1700.00, 'Bills', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 3 DAY), 'Broadband Internet Bill'),
  (1, 4800.00, 'Food', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 7 DAY), 'Supermarket groceries'),
  (1, 2800.00, 'Transport', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 12 DAY), 'Cab commutes to office'),
  (1, 8000.00, 'Shopping', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 15 DAY), 'New smartphone purchase'),
  (1, 1400.00, 'Entertainment', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 3 MONTH), INTERVAL 22 DAY), 'Gaming subscription & Snacks');

-- === 2 Months Ago ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 9000.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 1 DAY), 'House Rent (updated)'),
  (1, 2200.00, 'Bills', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 3 DAY), 'Electricity & Gas bills'),
  (1, 6100.00, 'Food', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 5 DAY), 'Groceries and weekly restaurant visits'),
  (1, 3100.00, 'Transport', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 11 DAY), 'Fuel expense'),
  (1, 800.00,  'Health', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 18 DAY), 'Eye checkup clinic'),
  (1, 2200.00, 'Entertainment', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 2 MONTH), INTERVAL 25 DAY), 'Concert ticket purchase');

-- === 1 Month Ago ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 9000.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 1 DAY), 'House Rent'),
  (1, 1850.00, 'Bills', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 4 DAY), 'Internet & phone recharge'),
  (1, 5500.00, 'Food', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 6 DAY), 'Groceries & fresh food stock'),
  (1, 2700.00, 'Transport', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 10 DAY), 'Weekly taxi services'),
  (1, 4000.00, 'Shopping', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 16 DAY), 'Household appliances'),
  (1, 350.00,  'Entertainment', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH), INTERVAL 21 DAY), 'Streaming service renewals');

-- === Current Month ===
INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) VALUES
  (1, 9000.00, 'Bills', 'Net Banking', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 1 DAY), 'House Rent'),
  (1, 2300.00, 'Bills', 'Card', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 3 DAY), 'Electricity bill'),
  (1, 4900.00, 'Food', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 7 DAY), 'Weekly grocery shopping'),
  (1, 2900.00, 'Transport', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 12 DAY), 'Office commute fuel'),
  (1, 1200.00, 'Health', 'Cash', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 18 DAY), 'Pharmacy prescriptions'),
  (1, 1500.00, 'Others', 'UPI', DATE_ADD(DATE_SUB(CURRENT_DATE(), INTERVAL 0 MONTH), INTERVAL 24 DAY), 'Gifts for friend birthday');
