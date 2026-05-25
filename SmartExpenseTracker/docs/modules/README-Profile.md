# 👤 Profile Module

## Overview
The Profile module allows users to **view their account information**, **update their name/email**, and **change their password**. All operations go through the ProfileServlet which delegates to UserDAO for database operations.

---

## How It Works

### View Profile
```
User navigates to Profile page → profile.js sends AJAX GET to /api/profile
→ ProfileServlet validates session → UserDAO.getUserById(userId)
→ Returns user data (id, fullname, email, createdAt) as JSON
→ Frontend populates the profile form fields
```

### Update Profile (Name / Email)
```
User edits name or email → Clicks Save → AJAX PUT to /api/profile
→ Body: { "fullname": "...", "email": "...", "action": "update" }
→ ProfileServlet → UserDAO.updateProfile(userId, fullname, email)
→ Updates session attributes (fullname, email) to keep sidebar in sync
→ Returns success → Frontend shows success message
```

### Change Password
```
User enters old password + new password → Clicks Change → AJAX PUT to /api/profile
→ Body: { "action": "changePassword", "oldPassword": "...", "newPassword": "..." }
→ ProfileServlet → UserDAO.changePassword(userId, oldPassword, newPassword)
→ Step 1: Verifies old password by hashing and comparing with DB
→ Step 2: If match, hashes new password and updates DB
→ Returns success/failure → Frontend shows message
```

---

## Files Involved

| File | Layer | Purpose |
|------|-------|---------|
| `ProfileServlet.java` | Backend (Servlet) | Handles GET (view profile) and PUT (update profile / change password) |
| `UserDAO.java` | Backend (DAO) | getUserById, updateProfile, changePassword |
| `User.java` | Backend (Model) | User POJO |
| `profile.js` | Frontend (JS) | Profile form handling, AJAX calls |
| `profile.html` | Frontend (HTML) | Profile page with info form and password change form |

---

## API Endpoints

### GET `/api/profile` – View Profile
**Response:**
```json
{
  "success": true,
  "id": 1,
  "fullname": "Demo User",
  "email": "demo@example.com",
  "createdAt": "2026-05-24 10:30:00"
}
```

### PUT `/api/profile` – Update Profile
**Request Body (update name/email):**
```json
{
  "action": "update",
  "fullname": "John Doe",
  "email": "john@example.com"
}
```

**Request Body (change password):**
```json
{
  "action": "changePassword",
  "oldPassword": "currentPassword",
  "newPassword": "newSecurePassword"
}
```

**Validation:**
- Name and email are required and cannot be empty
- New password must be at least 6 characters
- Old password must match the stored hash
