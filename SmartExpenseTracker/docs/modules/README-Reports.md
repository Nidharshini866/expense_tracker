# 📈 Reports Module

## Overview
The Reports module provides **visual analytics** of the user's financial data. It includes a **Pie Chart** for category-wise expense breakdown, a **Bar Chart** for monthly expense trends, and a **savings summary** comparing income vs. expenses. Charts are rendered using **Chart.js 4.x**.

---

## How It Works

```
User navigates to Reports page → reports.js sends AJAX GET to /api/reports
→ ReportServlet validates session
→ Fetches category data from ExpenseDAO.getCategoryWiseExpenses()
→ Fetches monthly trend from ExpenseDAO.getMonthlyTrend()
→ Fetches totals from IncomeDAO & ExpenseDAO
→ Calculates savings (income - expenses) for both all-time and current month
→ Returns combined JSON → Frontend renders Chart.js charts and summary cards
```

---

## Reports Displayed

### 1. Category-wise Expense Pie Chart
- Shows how expenses are distributed across categories (Food, Transport, Shopping, etc.)
- Each category gets a different color slice
- Data source: `ExpenseDAO.getCategoryWiseExpenses(userId)` → `GROUP BY category`

### 2. Monthly Expense Trend Bar Chart
- Shows total expenses for each of the last 6 months
- Helps users identify spending patterns over time
- Data source: `ExpenseDAO.getMonthlyTrend(userId)` → Groups by `YEAR(expense_date), MONTH(expense_date)`

### 3. Savings Summary
| Metric | Calculation |
|--------|-------------|
| Total Income | Sum of all income records |
| Total Expenses | Sum of all expense records |
| Total Savings | totalIncome − totalExpenses |
| Monthly Income | Income for current month |
| Monthly Expenses | Expenses for current month |
| Monthly Savings | monthlyIncome − monthlyExpenses |

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `ReportServlet.java` | Backend (Servlet) | Aggregates analytics data from DAOs |
| `ExpenseDAO.java` | Backend (DAO) | getCategoryWiseExpenses, getMonthlyTrend, getTotalExpenses, getMonthlyExpenses |
| `IncomeDAO.java` | Backend (DAO) | getTotalIncome, getMonthlyIncome |
| `reports.js` | Frontend (JS) | Chart.js chart creation, AJAX calls, savings display |
| `reports.html` | Frontend (HTML) | Reports page layout with chart canvases and summary cards |

---

## API Endpoint

### GET `/api/reports`
**Requires:** Valid session

**Response:**
```json
{
  "success": true,
  "categoryData": {
    "Bills": 2000.00,
    "Transport": 1500.00,
    "Health": 1200.00,
    "Food": 1050.00,
    "Shopping": 500.00,
    "Entertainment": 350.00
  },
  "monthlyTrend": [
    { "month": "May 2026", "total": 6600.00 }
  ],
  "totalIncome": 57000.00,
  "totalExpenses": 6600.00,
  "totalSavings": 50400.00,
  "monthlyIncome": 57000.00,
  "monthlyExpenses": 6600.00,
  "monthlySavings": 50400.00
}
```

---

## Chart.js Integration
- **Library:** Chart.js 4.x (loaded via CDN in `reports.html`)
- **Pie Chart:** `new Chart(ctx, { type: 'pie', data: ... })`
- **Bar Chart:** `new Chart(ctx, { type: 'bar', data: ... })`
- Charts are destroyed and re-created on each data refresh to avoid canvas issues.
