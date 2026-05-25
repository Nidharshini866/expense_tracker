# 📁 File & Class Documentation

This document describes every file, class, and resource in the **Smart Expense Tracker** project, outlining their structure, attributes, methods, and responsibilities.

---

## Table of Contents
1. [Backend Java Classes](#1-backend-java-classes)
   - [Models (POJOs)](#models-pojos)
   - [Data Access Objects (DAOs)](#data-access-objects-daos)
   - [Servlets (Controllers)](#servlets-controllers)
   - [Utilities](#utilities)
2. [Frontend Web Resources](#2-frontend-web-resources)
   - [HTML Pages](#html-pages)
   - [JavaScript Files](#javascript-files)
   - [Stylesheets](#stylesheets)
3. [Configuration & Database](#3-configuration--database)
   - [Deployment & Database Configuration](#deployment--database-configuration)

---

## 1. Backend Java Classes

### Models (POJOs)
Located under: `src/main/java/com/expensetracker/model/`

#### 1. `User.java`
Represents a user registered in the system.
*   **Fields:**
    *   `int id`: Unique auto-increment identifier.
    *   `String fullname`: Full name of the user.
    *   `String email`: User's email address (used for login, unique).
    *   `String password`: SHA-256 hashed password.
    *   `String createdAt`: Timestamp of registration.
*   **Methods:** Getters and setters for all fields, along with constructors (default, and parameterized without ID).

#### 2. `Expense.java`
Represents an individual expense transaction.
*   **Fields:**
    *   `int id`: Unique expense ID.
    *   `int userId`: Foreign key referencing the owner user (`users.id`).
    *   `double amount`: Monetary cost of the expense.
    *   `String category`: Expense category (e.g., Food, Transport).
    *   `String paymentMode`: Payment method used (e.g., UPI, Cash, Card).
    *   `String expenseDate`: Date the expense occurred (`YYYY-MM-DD`).
    *   `String description`: Optional comments or details about the expense.
*   **Methods:** Constructor variations, getters, and setters.

#### 3. `Income.java`
Represents an individual income transaction.
*   **Fields:**
    *   `int id`: Unique income ID.
    *   `int userId`: Foreign key referencing the owner user (`users.id`).
    *   `double amount`: Earned amount.
    *   `String source`: Source of income (e.g., Salary, Freelancing).
    *   `String incomeDate`: Date income was received (`YYYY-MM-DD`).
    *   `String description`: Optional comments about the transaction.
*   **Methods:** Constructor variations, getters, and setters.

#### 4. `Budget.java`
Represents a budget limit set for a specific month and year.
*   **Fields:**
    *   `int id`: Unique budget ID.
    *   `int userId`: Foreign key referencing the owner user.
    *   `int month`: Integer month (1 to 12).
    *   `int year`: Integer calendar year.
    *   `double amount`: Spending limit amount set for the month.
*   **Methods:** Getters, setters, and constructors.

---

### Data Access Objects (DAOs)
Located under: `src/main/java/com/expensetracker/dao/`

#### 1. `UserDAO.java`
Manages database operations for the `users` table.
*   **Key Methods:**
    *   `boolean createUser(User user)`: Inserts a new user record. Returns `true` if successful. Hashes the password using SHA-256.
    *   `User validateLogin(String email, String password)`: Authenticates user credentials. Hashes the incoming password and compares it with the database. Returns a `User` object if successful, or `null` if validation fails.
    *   `boolean emailExists(String email)`: Checks if an email is already registered in the DB.
    *   `User getUserById(int userId)`: Fetches a user's record from their ID (used for the Profile page).
    *   `boolean updateProfile(int userId, String fullname, String email)`: Updates a user's name and email.
    *   `boolean changePassword(int userId, String oldPassword, String newPassword)`: Hashes and updates user password if `oldPassword` matches.

#### 2. `ExpenseDAO.java`
Manages database operations for the `expenses` table.
*   **Key Methods:**
    *   `boolean addExpense(Expense expense)`: Inserts a new expense transaction.
    *   `List<Expense> getExpensesFiltered(int userId, String category, Integer month, Integer year, String search)`: Dynamically generates SQL queries based on search/filter options.
    *   `boolean updateExpense(Expense expense)`: Updates a record.
    *   `boolean deleteExpense(int id, int userId)`: Deletes a record, ensuring the request belongs to the authenticated user.
    *   `double getTotalExpenses(int userId)`: Sums all expenses for a user.
    *   `double getMonthlyExpenses(int userId, int month, int year)`: Sums monthly expenses.
    *   `List<Expense> getRecentExpenses(int userId, int limit)`: Fetches the last $N$ expenses for dashboard listing.
    *   `Map<String, Double> getCategoryWiseExpenses(int userId)`: Groups and sums expenses by category. Used for Pie charts.
    *   `List<Map<String, Object>> getMonthlyTrend(int userId)`: Aggregates expenses by month for the last 6 months. Used for Trend bar charts.

#### 3. `IncomeDAO.java`
Manages database operations for the `income` table.
*   **Key Methods:**
    *   `boolean addIncome(Income income)`: Inserts a new income transaction.
    *   `List<Income> getIncomeFiltered(int userId, Integer month, Integer year)`: Fetches income lists with monthly filters.
    *   `boolean updateIncome(Income income)`: Updates an existing record.
    *   `boolean deleteIncome(int id, int userId)`: Deletes an income transaction.
    *   `double getTotalIncome(int userId)`: Sums all-time income.
    *   `double getMonthlyIncome(int userId, int month, int year)`: Sums income for the specified month.

#### 4. `BudgetDAO.java`
Manages database operations for the `budget` table.
*   **Key Methods:**
    *   `boolean setBudget(Budget budget)`: Uses a MySQL UPSERT (`INSERT ... ON DUPLICATE KEY UPDATE`) statement to insert a new budget or update an existing monthly budget limit.
    *   `Budget getBudget(int userId, int month, int year)`: Retrieves a specific month's budget configuration.
    *   `double getCurrentMonthBudget(int userId)`: Retrieves the budget for the current calendar month.

---

### Servlets (Controllers)
Located under: `src/main/java/com/expensetracker/servlet/`

All servlets read JSON payload inputs using `Gson` and output structured JSON response formats.

#### 1. `RegisterServlet.java`
*   **Route:** `@WebServlet("/api/register")`
*   **Methods:** `POST`
*   **Details:** Accepts `fullname`, `email`, and `password`. Performs backend validations, then runs `UserDAO.createUser()`.

#### 2. `LoginServlet.java`
*   **Route:** `@WebServlet("/api/login")`
*   **Methods:** `POST`
*   **Details:** Verifies user credentials using `UserDAO.validateLogin()`. On success, it creates a new server session, stores user details in the session, and responds with user metadata.

#### 3. `LogoutServlet.java`
*   **Route:** `@WebServlet("/api/logout")`
*   **Methods:** `POST`
*   **Details:** Invalidates the current session via `session.invalidate()` and returns a logout confirmation.

#### 4. `DashboardServlet.java`
*   **Route:** `@WebServlet("/api/dashboard")`
*   **Methods:** `GET`
*   **Details:** Gathers dashboard analytical data (current monthly income/expenses, remaining budgets, monthly trends, and category distribution maps) into a single response.

#### 5. `ExpenseServlet.java`
*   **Route:** `@WebServlet("/api/expense")`
*   **Methods:**
    *   `GET`: Returns expenses list (supports pagination filters: `category`, `month`, `year`, `search`).
    *   `POST`: Adds a new expense record.
    *   `PUT`: Modifies an existing expense record.
    *   `DELETE`: Deletes an expense record matching queries `?id=X`.

#### 6. `IncomeServlet.java`
*   **Route:** `@WebServlet("/api/income")`
*   **Methods:**
    *   `GET`: Returns incomes list (filters by `month` and `year`).
    *   `POST`: Adds a new income record.
    *   `PUT`: Modifies an income record.
    *   `DELETE`: Deletes an income record.

#### 7. `BudgetServlet.java`
*   **Route:** `@WebServlet("/api/budget")`
*   **Methods:**
    *   `GET`: Calculates and returns spending reports for a month, including: budget limit, spent amount, remaining amount, percentage, and whether the budget has been exceeded.
    *   `POST`: Creates or updates a budget limit.

#### 8. `ReportServlet.java`
*   **Route:** `@WebServlet("/api/reports")`
*   **Methods:** `GET`
*   **Details:** Gathers category breakdowns, multi-month trends, all-time and current month saving figures, and feeds reports view.

#### 9. `ProfileServlet.java`
*   **Route:** `@WebServlet("/api/profile")`
*   **Methods:**
    *   `GET`: Fetches profile details of the logged-in user.
    *   `PUT`: Router dispatcher based on the `"action"` parameter:
        *   `"update"`: Updates full name and email.
        *   `"changePassword"`: Validates old password and hashes/updates with new password.

---

### Utilities
Located under: `src/main/java/com/expensetracker/util/`

#### 1. `DBConnection.java`
Handles MySQL database connection pooling.
*   **Key Fields:**
    *   `URL`: `jdbc:mysql://localhost:3306/expense_tracker`
    *   `USER`: Database username (default: `root`)
    *   `PASSWORD`: Database password (default: `root`)
*   **Key Methods:**
    *   `Connection getConnection()`: Loads the `com.mysql.cj.jdbc.Driver` class and establishes a connection using `DriverManager`. It implements a lazy-loading singleton-like check to ensure database drivers are instantiated.

---

## 2. Frontend Web Resources

Located under: `src/main/webapp/`

### HTML Pages
*   **`index.html`**: Login dashboard. Contains fields for user email and password. Fully stylized with modern CSS cards.
*   **`register.html`**: Account registration portal.
*   **`dashboard.html`**: The main layout. Includes dynamic metric boxes, responsive panels, Chart.js templates (pie, bar charts), and lists of recent transactions.
*   **`expenses.html`**: Interactive expenses page. Contains filter toggles, search input, a dynamically populated table, and a modal form for CRUD operations.
*   **`income.html`**: Income logging interface. Contains a monthly calendar filter, interactive table, and modal inputs.
*   **`budget.html`**: Budget monitoring panel. Shows dynamic progress bars that change color based on budget thresholds, along with setting configurations.
*   **`reports.html`**: Visual analytics center. Displays cards for overall savings, and render targets for category-wise distribution charts.
*   **`profile.html`**: User panel. Separates profile configurations and password updating fields.

---

### JavaScript Files
Located under: `src/main/webapp/js/`

*   **`auth.js`**: Handles login/registration AJAX dispatches, checks input formats, manages local storage elements, and processes logouts.
*   **`dashboard.js`**: Triggers dashboard API loaders. Initiates `Chart.js` components, maps JSON attributes onto metric boxes, and outputs table lists.
*   **`expenses.js`**: Handles expense filters and manages modal operations. Routes POST, PUT, and DELETE AJAX requests to `/api/expense`.
*   **`income.js`**: Manages income list filters and triggers add/update/delete requests.
*   **`budget.js`**: Operates month-to-month budget calculations. Builds and colors progress bars dynamically.
*   **`reports.js`**: Draws detailed Chart.js visual graphs (Bar and Pie charts) using responses from `/api/reports`.
*   **`profile.js`**: Loads current profile details, triggers save actions, and dispatches change password requests.

---

### Stylesheets
Located under: `src/main/webapp/css/`

*   **`style.css`**: Main layout rules. Sets up custom color gradients, card layouts, sidebar hover mechanics, customized scrollbars, glassmorphism overlays, and mobile view breakpoints.

---

## 3. Configuration & Database

*   **`pom.xml`**: Root Maven file defining metadata, compilation settings (Java 11), dependency packages (Servlet API, MySQL driver, Google GSON), and packaging routines.
*   **`src/main/webapp/WEB-INF/web.xml`**: Defines default routes, configures a 30-minute session timeout, and maps default HTML files to errors (404, 500).
*   **`database.sql`**: Database initialization script. Creates database schema tables (`users`, `expenses`, `income`, `budget`), registers database triggers or constraint keys, and provisions test accounts (`demo@example.com` / `password123`).
