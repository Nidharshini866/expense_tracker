# 💰 Income Module

## Overview
The Income module allows users to **track their income sources** such as salary, freelance earnings, investments, and more. It supports full **CRUD operations** (Add, View, Edit, Delete) and **filtering by month/year**.

---

## How It Works

### Add Income
```
User fills "Add Income" form → AJAX POST to /api/income
→ IncomeServlet validates session & input
→ IncomeDAO.addIncome() inserts into `income` table
→ Returns success JSON → Frontend refreshes the income list
```

### View / Filter Income
```
Page loads → AJAX GET to /api/income (with optional month/year params)
→ IncomeServlet reads session userId
→ IncomeDAO.getIncomeFiltered(userId, month, year)
→ Returns filtered list as JSON → Frontend renders the table
```

### Edit Income
```
User clicks Edit → Modal pre-fills with existing data → AJAX PUT to /api/income
→ IncomeDAO.updateIncome() → Returns success → Frontend refreshes
```

### Delete Income
```
User clicks Delete → Confirms → AJAX DELETE to /api/income?id=X
→ IncomeDAO.deleteIncome(id, userId) → Returns success → Row removed
```

---

## Income Sources
| Source | Examples |
|--------|----------|
| Salary | Monthly salary from employer |
| Freelance | Project-based work, gig income |
| Business | Profit from business activities |
| Investment | Dividends, stock returns |
| Rental | Rental property income |
| Gift | Money received as gifts |
| Other | Cashback, rewards, miscellaneous |

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `IncomeServlet.java` | Backend (Servlet) | REST-style controller – GET, POST, PUT, DELETE |
| `IncomeDAO.java` | Backend (DAO) | CRUD + aggregate queries for the `income` table |
| `Income.java` | Backend (Model) | POJO with fields: id, userId, amount, source, incomeDate, description |
| `income.js` | Frontend (JS) | Form handling, AJAX calls, table rendering, filter logic |
| `income.html` | Frontend (HTML) | Income management page with table and add/edit modal |

---

## API Endpoints

### GET `/api/income` – List Income
**Query Parameters (optional):**
| Param | Type | Description |
|-------|------|-------------|
| `month` | int | Filter by month (1–12) |
| `year` | int | Filter by year (e.g., 2026) |

**Response:**
```json
{
  "success": true,
  "income": [
    {
      "id": 1,
      "userId": 1,
      "amount": 50000.00,
      "source": "Salary",
      "incomeDate": "2026-05-01",
      "description": "Monthly salary - May 2026"
    }
  ],
  "count": 3
}
```

### POST `/api/income` – Add Income
```json
{
  "amount": 5000.00,
  "source": "Freelance",
  "incomeDate": "2026-05-10",
  "description": "Web design project"
}
```

### PUT `/api/income` – Update Income
Same as POST, but includes `"id": 2`

### DELETE `/api/income?id=2` – Delete Income

---

## Database Table: `income`
```sql
CREATE TABLE income (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    source       VARCHAR(100)  NOT NULL,
    income_date  DATE          NOT NULL,
    description  TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

**Index:** `idx_income_user_date` on `(user_id, income_date)`
