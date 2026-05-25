package com.expensetracker.model;

/**
 * Expense Model Class
 * -------------------
 * Represents a single expense record in the Smart Expense Tracker.
 * Part of the MVC Architecture – MODEL layer.
 *
 * Fields map to columns in the `expenses` database table.
 *
 * Expense Categories: Food, Transport, Shopping, Bills,
 *                     Entertainment, Health, Education, Others
 * Payment Modes:      Cash, Card, UPI, Net Banking, Wallet
 */
public class Expense {

    private int    id;
    private int    userId;
    private double amount;
    private String category;
    private String paymentMode;
    private String expenseDate;   // ISO format: YYYY-MM-DD
    private String description;
    private String createdAt;

    // ── Constructors ─────────────────────────────────────────────────────────

    /** Default no-arg constructor */
    public Expense() {}

    /** Constructor used when creating a new expense (no id/createdAt yet) */
    public Expense(int userId, double amount, String category,
                   String paymentMode, String expenseDate, String description) {
        this.userId      = userId;
        this.amount      = amount;
        this.category    = category;
        this.paymentMode = paymentMode;
        this.expenseDate = expenseDate;
        this.description = description;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public double getAmount()                { return amount; }
    public void   setAmount(double amount)   { this.amount = amount; }

    public String getCategory()                    { return category; }
    public void   setCategory(String category)     { this.category = category; }

    public String getPaymentMode()                       { return paymentMode; }
    public void   setPaymentMode(String paymentMode)     { this.paymentMode = paymentMode; }

    public String getExpenseDate()                       { return expenseDate; }
    public void   setExpenseDate(String expenseDate)     { this.expenseDate = expenseDate; }

    public String getDescription()                       { return description; }
    public void   setDescription(String description)     { this.description = description; }

    public String getCreatedAt()                     { return createdAt; }
    public void   setCreatedAt(String createdAt)     { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Expense{id=" + id + ", amount=" + amount + ", category='" + category
                + "', date='" + expenseDate + "'}";
    }
}
