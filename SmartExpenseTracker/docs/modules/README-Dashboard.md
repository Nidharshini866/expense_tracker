# 📊 Dashboard Module

## Overview
The Dashboard is the **main landing page after login**. It provides a complete financial overview with summary cards, recent transactions, and interactive charts. All data is fetched via a single API call and rendered dynamically using jQuery and Chart.js.

---

## How It Works

```
User logs in → Redirected to dashboard.html
→ dashboard.js sends AJAX GET to /api/dashboard
→ DashboardServlet validates session
→ Fetches aggregated data from ExpenseDAO, IncomeDAO, BudgetDAO
→ Returns combined JSON response
→ Frontend renders summary cards, charts, and recent transactions table
```

---

## What the Dashboard Shows

| Widget | Data Source | Description |
|--------|-----------|-------------|
| **Total Income** card | `IncomeDAO.getTotalIncome()` | All-time total income |
| **Total Expenses** card | `ExpenseDAO.getTotalExpenses()` | All-time total expenses |
| **Balance** card | totalIncome − totalExpenses | Current financial balance |
| **Monthly Budget** card | `BudgetDAO.getCurrentMonthBudget()` | Budget set for current month |
| **Monthly Income** | `IncomeDAO.getMonthlyIncome()` | Income for current month |
| **Monthly Expenses** | `ExpenseDAO.getMonthlyExpenses()` | Expenses for current month |
| **Remaining Budget** | monthlyBudget − monthlyExpenses | How much budget is left |
| **Recent Expenses** table | `ExpenseDAO.getRecentExpenses(5)` | Last 5 expense transactions |
| **Category Pie Chart** | `ExpenseDAO.getCategoryWiseExpenses()` | Expense breakdown by category |
| **Monthly Trend Bar Chart** | `ExpenseDAO.getMonthlyTrend()` | Expense trend for last 6 months |

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `DashboardServlet.java` | Backend (Servlet) | Aggregates data from multiple DAOs into one JSON response |
| `ExpenseDAO.java` | Backend (DAO) | Provides expense totals, category data, monthly trends |
| `IncomeDAO.java` | Backend (DAO) | Provides income totals |
| `BudgetDAO.java` | Backend (DAO) | Provides current month budget |
| `dashboard.js` | Frontend (JS) | AJAX call, rendering cards, building Chart.js charts |
| `dashboard.html` | Frontend (HTML) | Dashboard page layout with cards, charts, and table |

---

## API Endpoint

### GET `/api/dashboard`
**Requires:** Valid session (authenticated user)

**Response:**
```json
{
  "success": true,
  "totalIncome": 57000.00,
  "totalExpenses": 6600.00,
  "balance": 50400.00,
  "monthlyIncome": 57000.00,
  "monthlyExpenses": 6600.00,
  "monthlyBudget": 30000.00,
  "remainingBudget": 23400.00,
  "recentExpenses": [
    {
      "id": 7,
      "userId": 1,
      "amount": 1200.00,
      "category": "Health",
      "paymentMode": "Cash",
      "expenseDate": "2026-05-18",
      "description": "Doctor visit and medicines"
    }
  ],
  "monthlyTrend": [
    { "month": "May 2026", "total": 6600.00 }
  ],
  "categoryData": {
    "Bills": 2000.00,
    "Transport": 1500.00,
    "Health": 1200.00,
    "Food": 1050.00,
    "Shopping": 500.00,
    "Entertainment": 350.00
  },
  "fullname": "Demo User"
}
```

---

## Charts Used
- **Pie Chart** – Category-wise expense distribution (powered by Chart.js)
- **Bar Chart** – Monthly expense trend for the last 6 months (powered by Chart.js)

Both charts update automatically each time the dashboard loads.
