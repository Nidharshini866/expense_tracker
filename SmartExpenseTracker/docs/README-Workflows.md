# 🔄 System Workflows & Request Lifecycles

This document describes how data flows through the **Smart Expense Tracker** application during key user actions. It illustrates the interaction between the Frontend (HTML/JS), Controller (Servlets), Persistence (DAOs), and Database (MySQL).

---

## 1. Authentication & Session Workflow

This workflow ensures secure registration, login, session retention, and logout.

```mermaid
sequenceDiagram
    actor User
    participant Browser as Browser (JS/AJAX)
    participant Servlet as Login/Register Servlet
    participant DAO as UserDAO
    participant DB as MySQL Database
    participant Session as Server Session

    %% Registration
    Note over User, DB: User Registration
    User->>Browser: Enters signup details
    Browser->>Servlet: POST /api/register (JSON payload)
    Servlet->>DAO: emailExists(email)
    DAO->>DB: SELECT count(*) FROM users WHERE email = ?
    DB-->>DAO: 0 (No duplicate)
    Servlet->>DAO: createUser(fullname, email, SHA256(password))
    DAO->>DB: INSERT INTO users (fullname, email, password) VALUES (?, ?, ?)
    DB-->>DAO: Success
    DAO-->>Servlet: true
    Servlet-->>Browser: HTTP 200 {success: true, message: "Registered"}
    Browser-->>User: Show registration success

    %% Login
    Note over User, DB: User Login
    User->>Browser: Enters email & password
    Browser->>Servlet: POST /api/login (JSON payload)
    Servlet->>DAO: validateLogin(email, SHA256(password))
    DAO->>DB: SELECT * FROM users WHERE email = ? AND password = ?
    DB-->>DAO: Return User Object
    DAO-->>Servlet: Return User
    Servlet->>Session: setAttribute("userId", user.getId())
    Servlet->>Session: setAttribute("fullname", user.getFullname())
    Servlet-->>Browser: HTTP 200 {success: true, user: {...}}
    Browser->>Browser: Store user metadata in sessionStorage
    Browser-->>User: Redirect to dashboard.html
```

### Key Lifecycle Rules:
1.  **Session Creation:** Active upon successful login (`session.setMaxInactiveInterval(1800)` i.e., 30 minutes).
2.  **Session Verification:** Every transactional servlet (Expenses, Income, Budget, Reports) executes a session check first:
    ```java
    HttpSession session = request.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // Send JSON { "success": false, "message": "Unauthorized" }
        return;
    }
    ```
3.  **Session Invalidation:** On POST `/api/logout`, the server runs `session.invalidate()`, clearing all server-side session attributes.

---

## 2. Expenses CRUD Lifecycle

Shows how expense records are created, retrieved, modified, and deleted.

```mermaid
flowchart TD
    Start([User opens expenses.html]) --> Fetch[JS triggers AJAX GET /api/expense]
    Fetch --> AuthCheck{Session valid?}
    AuthCheck -- No --> Redirect([Redirect to index.html])
    AuthCheck -- Yes --> FilterQuery{Are search filters present?}

    FilterQuery -- Yes --> BuildSQL[Dynamically append parameters to SQL: WHERE category=? AND month=? AND year=? AND description LIKE ?]
    FilterQuery -- No --> BuildDefaultSQL[Standard query: SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC]

    BuildSQL --> RunQuery[ExpenseDAO.getExpensesFiltered]
    BuildDefaultSQL --> RunQuery
    RunQuery --> DB[(MySQL DB)]
    DB --> ReturnList[Return List of Expense objects]
    ReturnList --> ParseJSON[Gson converts list to JSON]
    ParseJSON --> RenderTable[JS populates expenses table & totals]
```

### CRUD Operations Breakdown:

*   **Create (POST /api/expense):**
    *   JS retrieves form fields (amount, category, payment mode, date, description) and issues a `POST` request.
    *   Servlet parses the JSON body into an `Expense` object, populates `userId` from the session, and triggers `ExpenseDAO.addExpense(expense)`.
*   **Update (PUT /api/expense):**
    *   JS triggers a modal populated with the record's current values.
    *   On submit, it issues a `PUT` request with the record's ID.
    *   Servlet updates the database using `ExpenseDAO.updateExpense()`, verifying the matching user ID to prevent unauthorized tampering.
*   **Delete (DELETE /api/expense?id=X):**
    *   User clicks delete, and a confirmation modal is shown.
    *   JS issues a `DELETE` request with the query parameter `?id=X`.
    *   Servlet calls `ExpenseDAO.deleteExpense(id, userId)` which executes `DELETE FROM expenses WHERE id=? AND user_id=?`.

---

## 3. Budget Management & Threshold Alerts

Calculates and displays budget consumption dynamically.

```
1. User loads budget.html or dashboard.html
   └─► JS calls GET /api/budget?month=X&year=Y (Default: Current Month)

2. BudgetServlet handles request:
   ├─► Query 1: BudgetDAO.getBudget(userId, month, year)
   │           └─► Return set budget limit (e.g. $1000)
   │
   ├─► Query 2: ExpenseDAO.getMonthlyExpenses(userId, month, year)
   │           └─► Return sum of expenses for this month (e.g. $850)
   │
   └─► Calculations:
       ├─► remaining = budget - spent
       ├─► percentage = (spent / budget) * 100
       └─► exceeded = (spent > budget)

3. Servlet returns JSON to client

4. JS processes response & renders UI elements:
   ├─► spent / budget numbers populated on dashboard widgets
   ├─► progress-bar width updated to `percentage`
   └─► progress-bar class evaluated:
       ├─► 0% to 50%   : class="bg-success" (Green)
       ├─► 50% to 80%  : class="bg-warning" (Yellow)
       ├─► 80% to 100% : class="bg-orange"  (Orange)
       └─► > 100%      : class="bg-danger"   (Red) + displays warning banner
```

---

## 4. Reports & Chart Visualization

Generates visual summaries for financial tracking.

```
1. User clicks Reports tab
   └─► JS calls GET /api/reports

2. ReportServlet receives request & initiates parallel database tasks:
   ├─► Task A: Fetch category breakdown
   │           ExpenseDAO.getCategoryWiseExpenses(userId)
   │           SQL: SELECT category, SUM(amount) FROM expenses WHERE user_id = ? GROUP BY category
   │
   ├─► Task B: Fetch 6-month historical trend
   │           ExpenseDAO.getMonthlyTrend(userId)
   │           SQL: SELECT DATE_FORMAT(expense_date, '%b %Y') as month, SUM(amount) as total ... GROUP BY month
   │
   ├─► Task C: Fetch overall totals
   │           IncomeDAO.getTotalIncome(userId) & ExpenseDAO.getTotalExpenses(userId)
   │
   └─► Task D: Fetch current month totals
               IncomeDAO.getMonthlyIncome(userId) & ExpenseDAO.getMonthlyExpenses(userId)

3. ReportServlet formats and packs all data sets into a nested JSON structure.

4. JS receives JSON and initializes charts:
   ├─► Canvas 1: Renders Chart.js Pie Chart (labels = categories, data = sum)
   ├─► Canvas 2: Renders Chart.js Bar Chart (labels = months, data = totals)
   └─► Cards   : Populates numbers for Total Income, Total Expenses, and net Savings
```
