# 💰 Smart Expense Tracker

> A full-stack expense tracking web application built with **Core Java Servlets**, **JDBC**, **MySQL**, and **Bootstrap 5 + jQuery + AJAX** — designed for internship & final year projects.

---

## 📁 Project Structure

```
SmartExpenseTracker/
├── src/
│   └── main/
│       ├── java/com/expensetracker/
│       │   ├── model/          ← POJOs (User, Expense, Income, Budget)
│       │   ├── dao/            ← Database Access Objects (JDBC)
│       │   ├── servlet/        ← Java Servlets (Controllers)
│       │   └── util/           ← DBConnection utility
│       └── webapp/
│           ├── WEB-INF/web.xml ← Servlet mappings
│           ├── css/style.css   ← Custom styles
│           ├── js/             ← jQuery + AJAX scripts
│           └── *.html          ← Frontend pages
├── database.sql                ← MySQL schema
├── pom.xml                     ← Maven build
└── README.md
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 11+ |
| Apache Maven | 3.6+ |
| Apache Tomcat | 9.x or 10.x |
| MySQL Server | 8.x |
| MySQL Workbench | (optional) |

---

## 🚀 Setup & Deployment

### ⚡ Quick Start (Windows PowerShell)

If you are on Windows, you can build, deploy, launch the Tomcat server, and open the application in the browser automatically with:
```powershell
cd "c:\Users\mothi\OneDrive\Desktop\expense-tracker-project\SmartExpenseTracker"
.\start-local.ps1
```
To stop the server and release the port:
```powershell
.\stop-local.ps1
```

---

### Manual Setup & Deployment

### Step 1 – Create the Database
```sql
-- Open MySQL Workbench or CLI and run:
source /path/to/database.sql
```

### Step 2 – Configure DB Connection
Edit `src/main/java/com/expensetracker/util/DBConnection.java`:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/expense_tracker";
private static final String USER     = "root";       // your MySQL username
private static final String PASSWORD = "yourpassword"; // your MySQL password
```

### Step 3 – Build the WAR
```bash
cd SmartExpenseTracker
mvn clean package
```
Output: `target/SmartExpenseTracker.war`

### Step 4 – Deploy to Tomcat
Copy the WAR file to Tomcat's webapps folder:
```bash
cp target/SmartExpenseTracker.war $TOMCAT_HOME/webapps/
```
Or on Windows:
```
copy target\SmartExpenseTracker.war C:\apache-tomcat-9.x\webapps\
```

### Step 5 – Start Tomcat
```bash
$TOMCAT_HOME/bin/startup.sh       # Linux/Mac
$TOMCAT_HOME\bin\startup.bat      # Windows
```

### Step 6 – Open in Browser
```
http://localhost:8080/SmartExpenseTracker/
```

---

## 📖 Detailed System Documentation

For comprehensive information about specific parts of the project, please refer to the following documents in the `docs/` folder:

*   🧩 **[Modules Overview](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/README-Modules.md)**: Table of contents linking to the deep-dive module manuals:
    *   [🔐 Authentication Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Authentication.md)
    *   [📊 Dashboard Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Dashboard.md)
    *   [💸 Expenses Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Expenses.md)
    *   [💰 Income Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Income.md)
    *   [📋 Budget Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Budget.md)
    *   [📈 Reports Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Reports.md)
    *   [👤 Profile Module](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/modules/README-Profile.md)
*   📁 **[File & Class Documentation](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/README-Files.md)**: Descriptions of every Model (POJO), Database Access Object (DAO), Servlet, JavaScript, HTML, and styling configuration file.
*   🔄 **[System Workflows & Request Lifecycles](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/README-Workflows.md)**: Detailed transaction flows, session rules, sequence diagrams, and architecture descriptions.
*   🖥️ **[Build & Server Control Commands](file:///c:/Users/mothi/OneDrive/Desktop/expense-tracker-project/SmartExpenseTracker/docs/README-ServerCommands.md)**: Step-by-step commands to build, start, stop, configure, and troubleshoot the Tomcat server on Windows, Linux, and macOS.

---

## 🔌 API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/login` | User login |
| POST | `/api/register` | User registration |
| POST | `/api/logout` | Logout |
| GET | `/api/dashboard` | Dashboard data |
| GET/POST | `/api/expense` | List / Add expense |
| PUT/DELETE | `/api/expense?id=X` | Update / Delete expense |
| GET/POST | `/api/income` | List / Add income |
| PUT/DELETE | `/api/income?id=X` | Update / Delete income |
| GET/POST | `/api/budget` | Get / Set budget |
| GET | `/api/reports` | Reports data |
| GET/PUT | `/api/profile` | Get / Update profile |

---

## 🛡️ Security Features
- **PreparedStatement** to prevent SQL Injection
- **SHA-256** password hashing
- **Session Management** – all protected routes check session
- **CORS** headers configured in servlets

---

## 🎓 Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, Bootstrap 5, jQuery 3.7, AJAX |
| Charts | Chart.js 4.x |
| Backend | Core Java 11, Java Servlets (javax.servlet 4.0) |
| Database | MySQL 8.x with JDBC |
| Build | Apache Maven 3.x |
| Server | Apache Tomcat 9.x |
| JSON | Google Gson 2.10 |

---

## 👨‍💻 Author
Built for internship / final year project demonstration.
