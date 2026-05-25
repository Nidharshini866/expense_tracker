# 🖥️ Build & Server Control Commands

This document contains step-by-step commands to set up, build, deploy, run, and stop the **Smart Expense Tracker** application on different operating systems.

---

## Table of Contents
1. [🚀 Quick Start: Automated Scripts (Windows)](#0-quick-start-automated-scripts-windows)
2. [Prerequisites Checklist](#1-prerequisites-checklist)
3. [Database Operations](#2-database-operations)
4. [Building the Application](#3-building-the-application)
5. [Running the Server (Tomcat Manually)](#4-running-the-server-tomcat)
   - [Windows Command Prompt / PowerShell](#windows)
   - [Linux / macOS Terminal](#linux--macos)
6. [Stopping the Server (Tomcat Manually)](#5-stopping-the-server-tomcat)
   - [Windows](#windows-1)
   - [Linux / macOS](#linux--macos-1)
7. [Troubleshooting & Ports](#6-troubleshooting--ports)

---

## 0. 🚀 Quick Start: Automated Scripts (Windows)

We have created two PowerShell scripts at the project root to automate the build and deployment process.

### To Start the Application:
Open PowerShell, navigate to the project directory, and run the startup script:
```powershell
cd "c:\Users\mothi\OneDrive\Desktop\expense-tracker-project\SmartExpenseTracker"
.\start-local.ps1
```
*   **What this does:**
    1.  Resolves your local Apache Tomcat path automatically (via environment variables or search paths).
    2.  Compiles and packages the codebase using `mvn clean package`.
    3.  Copies the resulting `.war` file to the Tomcat `webapps/` folder.
    4.  Launches Tomcat in a separate terminal process.
    5.  Opens your default browser to `http://localhost:8080/SmartExpenseTracker/`.

### To Stop the Application:
Run the shutdown script in PowerShell:
```powershell
cd "c:\Users\mothi\OneDrive\Desktop\expense-tracker-project\SmartExpenseTracker"
.\stop-local.ps1
```
*   **What this does:** Locate and execute Tomcat's `shutdown.bat` script to stop the server and release port `8080`.

---

## 1. Prerequisites Checklist

Ensure the following tools are installed and added to your system environment variables (`PATH`):
- **Java Development Kit (JDK) 11** or higher (`java -version`)
- **Apache Maven 3.6+** (`mvn -v`)
- **MySQL Server 8.x** (`mysql --version`)
- **Apache Tomcat 9.x or 10.x** (Download the core zip/tar.gz and extract it)

---

## 2. Database Operations

### Step A: Start the MySQL Service (if not already running)
*   **Windows (Admin CMD):**
    ```cmd
    net start mysql
    ```
    *(Note: The service name might vary, e.g., `mysql80` or `wampmysql`)*
*   **Linux (systemd):**
    ```bash
    sudo systemctl start mysql
    ```
*   **macOS (Homebrew):**
    ```bash
    brew services start mysql
    ```

### Step B: Create Database & Tables
Import the provided `database.sql` script:
*   **Using MySQL CLI:**
    ```bash
    mysql -u root -p < database.sql
    ```
*   **Using MySQL Workbench:**
    1.  Open MySQL Workbench and connect to your local instance.
    2.  Open `database.sql` (`File -> Open SQL Script`).
    3.  Click the lightning bolt icon ⚡ to execute the script.

### Step C: Configure Backend Connection
Open `src/main/java/com/expensetracker/util/DBConnection.java` and adjust credentials:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/expense_tracker";
private static final String USER     = "root";         // Your MySQL Username
private static final String PASSWORD = "yourpassword";   // Your MySQL Password
```

---

## 3. Building the Application

Compile, test, and package the application into a Deployable Web Archive (`.war`) file using Maven:

```bash
# Navigate to the project root directory
cd c:\Users\mothi\OneDrive\Desktop\expense-tracker-project\SmartExpenseTracker

# Clean previous build targets and bundle a new WAR archive
mvn clean package
```

*   **Result:** A new artifact `SmartExpenseTracker.war` will be created inside the `target/` directory.

---

## 4. Running the Server (Tomcat)

To host the application, copy the generated `.war` file to the Tomcat application deployment directory (`webapps/`) and start the server.

### ⚠️ Environmental Variables Setup
First, make sure the Tomcat directories are accessible. Set `CATALINA_HOME` to your extracted Tomcat directory (e.g., `C:\apache-tomcat-9.0.80` or `/opt/tomcat`).

---

### 🪟 Windows

#### Step 1: Copy WAR file to Tomcat webapps
Run this command from the project root:
*   **PowerShell:**
    ```powershell
    copy target\SmartExpenseTracker.war "C:\path\to\your\tomcat\webapps\"
    ```
*   **Command Prompt (CMD):**
    ```cmd
    copy target\SmartExpenseTracker.war "C:\path\to\your\tomcat\webapps\"
    ```

#### Step 2: Run Startup Script
*   **PowerShell / Command Prompt:**
    ```cmd
    cd "C:\path\to\your\tomcat\bin"
    startup.bat
    ```
    *A new command prompt window will open showing the Tomcat log stream. Leave it open.*

#### Step 3: Access App in Browser
Open: [http://localhost:8080/SmartExpenseTracker/](http://localhost:8080/SmartExpenseTracker/)

---

### 🐧 Linux / macOS

#### Step 1: Copy WAR file to Tomcat webapps
Run this command from the project root:
```bash
cp target/SmartExpenseTracker.war /path/to/your/tomcat/webapps/
```

#### Step 2: Grant Execution Permissions (First-time only)
```bash
chmod +x /path/to/your/tomcat/bin/*.sh
```

#### Step 3: Run Startup Script
```bash
/path/to/your/tomcat/bin/startup.sh
```

#### Step 4: Monitor Log Streams
To verify if Tomcat started successfully, check the console output logs:
```bash
tail -f /path/to/your/tomcat/logs/catalina.out
```

---

## 5. Stopping the Server (Tomcat)

To halt the web application server gracefully and free up resources:

### 🪟 Windows
*   **Command Prompt / PowerShell:**
    ```cmd
    cd "C:\path\to\your\tomcat\bin"
    shutdown.bat
    ```
    *This will close the running Tomcat command window.*

---

### 🐧 Linux / macOS
*   **Terminal:**
    ```bash
    /path/to/your/tomcat/bin/shutdown.sh
    ```

---

## 6. Troubleshooting & Ports

### Port 8080 is already in use
If Tomcat fails to start because port `8080` is locked by another process (e.g., Jenkins, Docker, or another Tomcat instance):

*   **Find and Kill Port Process on Windows:**
    ```cmd
    # Search for process running on port 8080
    netstat -ano | findstr :8080
    # Output will show the Process ID (PID) at the end, e.g., 4232
    
    # Terminate the process
    taskkill /PID 4232 /F
    ```
*   **Find and Kill Port Process on Linux/macOS:**
    ```bash
    lsof -i :8080
    kill -9 <PID>
    ```

### Changing Tomcat Port
If you want to permanently run Tomcat on a different port (e.g., `8082`):
1.  Open `/path/to/your/tomcat/conf/server.xml`.
2.  Find the XML element:
    ```xml
    <Connector port="8080" protocol="HTTP/1.1" connectionTimeout="20000" redirectPort="8443" />
    ```
3.  Change `port="8080"` to `port="8082"`.
4.  Restart Tomcat. Access using: `http://localhost:8082/SmartExpenseTracker/`
