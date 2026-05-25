# 🔐 Authentication Module

## Overview
The Authentication module handles **user registration, login, logout, and session management**. It ensures that only authenticated users can access protected pages like the Dashboard, Expenses, Income, Budget, Reports, and Profile.

---

## How It Works

### 1. User Registration Flow
```
User fills register form → Frontend validates input → AJAX POST to /api/register
→ RegisterServlet receives JSON → Validates fields (name, email, password)
→ Checks if email already exists (UserDAO.emailExists)
→ Hashes password with SHA-256 (UserDAO.hashPassword)
→ Inserts new user into `users` table (UserDAO.createUser)
→ Returns success/failure JSON → Frontend shows message & redirects to login
```

### 2. User Login Flow
```
User fills login form → Frontend validates input → AJAX POST to /api/login
→ LoginServlet receives JSON → Hashes entered password
→ Compares with stored hash (UserDAO.validateLogin)
→ If match: Creates HttpSession (stores userId, fullname, email)
→ Returns user data as JSON → Frontend stores in sessionStorage
→ Redirects to dashboard.html
```

### 3. Logout Flow
```
User clicks Logout → AJAX POST to /api/logout
→ LogoutServlet invalidates HttpSession (session.invalidate())
→ Frontend clears sessionStorage → Redirects to index.html (login page)
```

### 4. Session Protection
- Every protected servlet checks `session.getAttribute("userId")` before processing.
- If session is null or expired → returns `401 Unauthorized` JSON response.
- Session timeout: **30 minutes** of inactivity (configured in `web.xml`).

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `LoginServlet.java` | Backend (Servlet) | Handles POST /api/login, validates credentials, creates session |
| `RegisterServlet.java` | Backend (Servlet) | Handles POST /api/register, validates and creates new users |
| `LogoutServlet.java` | Backend (Servlet) | Handles POST /api/logout, invalidates session |
| `UserDAO.java` | Backend (DAO) | Database operations: createUser, validateLogin, emailExists |
| `User.java` | Backend (Model) | POJO representing a user record |
| `auth.js` | Frontend (JS) | Login/Register form handling, AJAX calls, client-side validation |
| `index.html` | Frontend (HTML) | Login page UI |
| `register.html` | Frontend (HTML) | Registration page UI |

---

## API Endpoints

### POST `/api/login`
**Request Body:**
```json
{
  "email": "demo@example.com",
  "password": "password123"
}
```
**Success Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "user": {
    "id": 1,
    "fullname": "Demo User",
    "email": "demo@example.com"
  }
}
```
**Failure Response:**
```json
{
  "success": false,
  "message": "Invalid email or password."
}
```

---

### POST `/api/register`
**Request Body:**
```json
{
  "fullname": "John Doe",
  "email": "john@example.com",
  "password": "mypassword"
}
```
**Validation Rules:**
- Full name: minimum 2 characters
- Email: valid email format, must not already exist
- Password: minimum 6 characters

---

### POST `/api/logout`
**Response:**
```json
{
  "success": true,
  "message": "Logged out successfully."
}
```

---

## Security Features
1. **Password Hashing** – Passwords are hashed using SHA-256 before storing in the database. Plain-text passwords are never stored.
2. **PreparedStatement** – All SQL queries use parameterized PreparedStatements to prevent SQL Injection.
3. **Server-side Session** – HttpSession is used for authentication state. Session data is stored server-side (not in cookies).
4. **Duplicate Email Check** – Registration rejects duplicate email addresses.
5. **Client + Server Validation** – Input is validated on both frontend (JavaScript) and backend (Servlet).

---

## Demo Credentials
```
Email:    demo@example.com
Password: password123
```
These are inserted by `database.sql` when setting up the database.
