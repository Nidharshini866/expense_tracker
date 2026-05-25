# 💸 Expenses Module

## Overview
The Expenses module provides **full CRUD (Create, Read, Update, Delete)** operations for managing expense records. Users can add expenses with category, payment mode, date, and description. The module also supports **filtering by category, month/year, and keyword search**.

---

## How It Works

### Add Expense
```
User fills "Add Expense" form → AJAX POST to /api/expense
→ ExpenseServlet validates session & input
→ ExpenseDAO.addExpense() inserts into `expenses` table
→ Returns success JSON → Frontend refreshes the expense list
```

### View / Filter Expenses
```
Page loads → AJAX GET to /api/expense (with optional filter params)
→ ExpenseServlet reads session userId
→ ExpenseDAO.getExpensesFiltered(userId, category, month, year, search)
→ Builds dynamic SQL with WHERE clauses based on filters
→ Returns filtered list as JSON → Frontend renders the table
```

### Edit Expense
```
User clicks Edit → Fills modal form with existing data → AJAX PUT to /api/expense
→ ExpenseServlet parses JSON body → ExpenseDAO.updateExpense()
→ SQL: UPDATE expenses SET ... WHERE id=? AND user_id=?
→ Returns success → Frontend refreshes list
```

### Delete Expense
```
User clicks Delete → Confirms → AJAX DELETE to /api/expense?id=X
→ ExpenseDAO.deleteExpense(id, userId) → SQL: DELETE FROM expenses WHERE id=? AND user_id=?
→ Returns success → Frontend removes row from table
```

---

## Expense Categories
| Category | Examples |
|----------|----------|
| Food | Lunch, groceries, dining out |
| Transport | Cab fare, fuel, bus tickets |
| Shopping | Clothes, stationery, gadgets |
| Bills | Electricity, internet, rent |
| Entertainment | Movies, games, subscriptions |
| Health | Doctor, medicines, gym |
| Education | Courses, books, tuition |
| Others | Miscellaneous expenses |

## Payment Modes
`Cash` · `Card` · `UPI` · `Net Banking` · `Wallet`

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `ExpenseServlet.java` | Backend (Servlet) | REST-style controller – GET, POST, PUT, DELETE |
| `ExpenseDAO.java` | Backend (DAO) | All CRUD + aggregate queries for the `expenses` table |
| `Expense.java` | Backend (Model) | POJO with fields: id, userId, amount, category, paymentMode, expenseDate, description |
| `expenses.js` | Frontend (JS) | Form handling, AJAX calls, table rendering, filter logic |
| `expenses.html` | Frontend (HTML) | Expense management page with table, filters, and add/edit modal |

---

## API Endpoints

### GET `/api/expense` – List Expenses
**Query Parameters (all optional):**
| Param | Type | Description |
|-------|------|-------------|
| `id` | int | Get a single expense by ID |
| `category` | string | Filter by category (e.g., "Food") |
| `month` | int | Filter by month (1–12) |
| `year` | int | Filter by year (e.g., 2026) |
| `search` | string | Keyword search in description |

**Response:**
```json
{
  "success": true,
  "expenses": [ { ... }, { ... } ],
  "count": 7
}
```

### POST `/api/expense` – Add Expense
**Request Body:**
```json
{
  "amount": 500.00,
  "category": "Food",
  "paymentMode": "UPI",
  "expenseDate": "2026-05-24",
  "description": "Lunch at restaurant"
}
```

### PUT `/api/expense` – Update Expense
**Request Body:** Same as POST, but includes `"id": 5`

### DELETE `/api/expense?id=5` – Delete Expense
Returns `{ "success": true, "message": "Expense deleted successfully." }`

---

## Database Table: `expenses`
```sql
CREATE TABLE expenses (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    amount        DECIMAL(10,2) NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    payment_mode  VARCHAR(50)  NOT NULL,
    expense_date  DATE         NOT NULL,
    description   TEXT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

**Indexes for performance:**
- `idx_expense_user_date` on `(user_id, expense_date)` – speeds up date-range filters
- `idx_expense_category` on `(user_id, category)` – speeds up category filters
