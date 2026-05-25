# 📋 Budget Module

## Overview
The Budget module enables users to **set a monthly spending limit** and track how much they have spent against it. It shows **progress bars, spending percentages, and budget exceeded alerts**. Each user can set one budget per month/year combination.

---

## How It Works

### Set / Update Budget
```
User enters budget amount for a month/year → AJAX POST to /api/budget
→ BudgetServlet validates session & input
→ BudgetDAO.setBudget() → Uses MySQL UPSERT (INSERT ... ON DUPLICATE KEY UPDATE)
→ If budget exists for that month: updates amount
→ If no budget exists: inserts new record
→ Returns success JSON → Frontend refreshes display
```

### View Budget Status
```
Page loads → AJAX GET to /api/budget?month=5&year=2026
→ BudgetServlet fetches budget from BudgetDAO.getBudget()
→ Also fetches monthly expenses from ExpenseDAO.getMonthlyExpenses()
→ Calculates: remaining = budget - spent, percentage = (spent/budget) × 100
→ Returns all data → Frontend renders progress bar and status cards
```

---

## Budget Status Indicators

| Spending % | Status | Visual |
|------------|--------|--------|
| 0–50% | ✅ On Track | Green progress bar |
| 50–80% | ⚠️ Warning | Yellow progress bar |
| 80–100% | 🟠 Caution | Orange progress bar |
| > 100% | 🔴 Exceeded | Red progress bar + alert |

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `BudgetServlet.java` | Backend (Servlet) | Handles GET (view budget status) and POST (set budget) |
| `BudgetDAO.java` | Backend (DAO) | setBudget (upsert), getBudget, getCurrentMonthBudget |
| `ExpenseDAO.java` | Backend (DAO) | getMonthlyExpenses – used to calculate spending vs. budget |
| `Budget.java` | Backend (Model) | POJO with fields: id, userId, month, year, amount |
| `budget.js` | Frontend (JS) | Budget form handling, progress bar rendering |
| `budget.html` | Frontend (HTML) | Budget page UI with form, progress bar, and status cards |

---

## API Endpoints

### GET `/api/budget` – Get Budget Status
**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `month` | int | current month | Month (1–12) |
| `year` | int | current year | Year (e.g., 2026) |

**Response:**
```json
{
  "success": true,
  "month": 5,
  "year": 2026,
  "budget": 30000.00,
  "spent": 6600.00,
  "remaining": 23400.00,
  "percentage": 22.0,
  "exceeded": false
}
```

### POST `/api/budget` – Set / Update Budget
**Request Body:**
```json
{
  "month": 5,
  "year": 2026,
  "amount": 30000.00
}
```
**Validation:** Amount must be greater than 0.

---

## Database Table: `budget`
```sql
CREATE TABLE budget (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT  NOT NULL,
    month       INT  NOT NULL CHECK (month BETWEEN 1 AND 12),
    year        INT  NOT NULL,
    amount      DECIMAL(10,2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_budget (user_id, month, year),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

**Key Feature:** The `UNIQUE KEY (user_id, month, year)` ensures only one budget per month per user. The `INSERT ... ON DUPLICATE KEY UPDATE` pattern (upsert) handles both create and update in a single query.
