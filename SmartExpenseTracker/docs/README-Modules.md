# 🧩 Modules Documentation Index

This directory contains deep-dive documentation for each individual functional module of the **Smart Expense Tracker** web application. 

Select a module below to understand its requirements, business logic, file interactions, database queries, API schemas, and frontend rendering details.

---

## 📂 Module Documentation List

### 1. [🔐 Authentication Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Authentication.md)
*   **Focus:** Signup, Login, Logout, Session security.
*   **Core Logic:** SHA-256 Hashing, Database existence queries, HttpSession configuration.

### 2. [📊 Dashboard Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Dashboard.md)
*   **Focus:** Financial overview landing page.
*   **Core Logic:** Aggregation query joins, Chart.js pie and bar graph configurations, transaction lists.

### 3. [💸 Expenses Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Expenses.md)
*   **Focus:** Core expense spending management.
*   **Core Logic:** Full CRUD database operations, multi-parameter dynamic query builders, text search.

### 4. [💰 Income Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Income.md)
*   **Focus:** Income tracing and monthly collection.
*   **Core Logic:** CRUD management of incoming flows, monthly and annual filters.

### 5. [📋 Budget Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Budget.md)
*   **Focus:** Spending thresholds and visual warning indicators.
*   **Core Logic:** UPSERT (upserting budgets), color-coded progress-bar limits, automatic alerts.

### 6. [📈 Reports Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Reports.md)
*   **Focus:** Full visual analytics.
*   **Core Logic:** Category-wise groupings, savings analysis summaries (Income vs. Expenses), multi-month trend calculations.

### 7. [👤 Profile Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Profile.md)
*   **Focus:** User configuration panel.
*   **Core Logic:** Updating profile records, password hashing change sequences, verification checks.

---

## 🛠️ Technology Common Across Modules

All modules rely on the following shared architectural layout:
*   **View Layer (HTML5/CSS3/Bootstrap 5):** Direct rendering of the user interface.
*   **Client Controller Layer (jQuery/AJAX):** Connects views to the REST-like backend APIs dynamically.
*   **Server Controller Layer (Servlets):** Intercepts requests, validates authorization and input data, communicates with DAO layer, and returns JSON strings.
*   **DAO Persistence Layer (JDBC/MySQL):** Handles SQL database connection pools and database statement compilation.
