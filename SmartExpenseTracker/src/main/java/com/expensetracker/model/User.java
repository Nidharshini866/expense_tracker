package com.expensetracker.model;

/**
 * User Model Class
 * ----------------
 * Represents a registered user in the Smart Expense Tracker.
 * Part of the MVC Architecture – MODEL layer.
 *
 * Fields map to columns in the `users` database table.
 */
public class User {

    private int    id;
    private String fullname;
    private String email;
    private String password;    // Stored as SHA-256 hash in DB
    private String createdAt;

    // ── Constructors ─────────────────────────────────────────────────────────

    /** Default no-arg constructor */
    public User() {}

    /** Constructor for login / session use (no password field needed) */
    public User(int id, String fullname, String email) {
        this.id       = id;
        this.fullname = fullname;
        this.email    = email;
    }

    /** Full constructor */
    public User(int id, String fullname, String email, String password, String createdAt) {
        this.id        = id;
        this.fullname  = fullname;
        this.email     = email;
        this.password  = password;
        this.createdAt = createdAt;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()                 { return id; }
    public void setId(int id)          { this.id = id; }

    public String getFullname()                    { return fullname; }
    public void   setFullname(String fullname)     { this.fullname = fullname; }

    public String getEmail()                 { return email; }
    public void   setEmail(String email)     { this.email = email; }

    public String getPassword()                  { return password; }
    public void   setPassword(String password)   { this.password = password; }

    public String getCreatedAt()                     { return createdAt; }
    public void   setCreatedAt(String createdAt)     { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", fullname='" + fullname + "', email='" + email + "'}";
    }
}
