package com.expensetracker.model;

/**
 * Income Model Class
 * ------------------
 * Represents a single income record in the Smart Expense Tracker.
 * Part of the MVC Architecture – MODEL layer.
 *
 * Fields map to columns in the `income` database table.
 *
 * Common Income Sources: Salary, Freelance, Business, Investment,
 *                        Rental, Gift, Others
 */
public class Income {

    private int    id;
    private int    userId;
    private double amount;
    private String source;
    private String incomeDate;   // ISO format: YYYY-MM-DD
    private String description;
    private String createdAt;

    // ── Constructors ─────────────────────────────────────────────────────────

    /** Default no-arg constructor */
    public Income() {}

    /** Constructor used when adding a new income record */
    public Income(int userId, double amount, String source,
                  String incomeDate, String description) {
        this.userId     = userId;
        this.amount     = amount;
        this.source     = source;
        this.incomeDate = incomeDate;
        this.description = description;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public double getAmount()                { return amount; }
    public void   setAmount(double amount)   { this.amount = amount; }

    public String getSource()                  { return source; }
    public void   setSource(String source)     { this.source = source; }

    public String getIncomeDate()                      { return incomeDate; }
    public void   setIncomeDate(String incomeDate)     { this.incomeDate = incomeDate; }

    public String getDescription()                       { return description; }
    public void   setDescription(String description)     { this.description = description; }

    public String getCreatedAt()                     { return createdAt; }
    public void   setCreatedAt(String createdAt)     { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Income{id=" + id + ", amount=" + amount + ", source='" + source
                + "', date='" + incomeDate + "'}";
    }
}
