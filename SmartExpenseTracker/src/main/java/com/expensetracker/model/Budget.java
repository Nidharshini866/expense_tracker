package com.expensetracker.model;

/**
 * Budget Model Class
 * ------------------
 * Represents a monthly budget set by the user.
 * Part of the MVC Architecture – MODEL layer.
 *
 * Fields map to columns in the `budget` database table.
 * Each user can have one budget per month/year combination.
 */
public class Budget {

    private int    id;
    private int    userId;
    private int    month;        // 1–12
    private int    year;         // e.g. 2025
    private double amount;       // Budget limit for the month
    private String createdAt;

    // ── Constructors ─────────────────────────────────────────────────────────

    /** Default no-arg constructor */
    public Budget() {}

    /** Constructor used when setting a new monthly budget */
    public Budget(int userId, int month, int year, double amount) {
        this.userId = userId;
        this.month  = month;
        this.year   = year;
        this.amount = amount;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public int getMonth()              { return month; }
    public void setMonth(int month)    { this.month = month; }

    public int getYear()             { return year; }
    public void setYear(int year)    { this.year = year; }

    public double getAmount()                { return amount; }
    public void   setAmount(double amount)   { this.amount = amount; }

    public String getCreatedAt()                     { return createdAt; }
    public void   setCreatedAt(String createdAt)     { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Budget{userId=" + userId + ", month=" + month + ", year=" + year
                + ", amount=" + amount + "}";
    }
}
