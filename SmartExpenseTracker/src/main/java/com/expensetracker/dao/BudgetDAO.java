package com.expensetracker.dao;

import com.expensetracker.model.Budget;
import com.expensetracker.util.DBConnection;

import java.sql.*;

/**
 * BudgetDAO – Data Access Object for Budget operations
 * ------------------------------------------------------
 * Handles get and set operations for the `budget` table.
 * Each user can have one budget per month/year (enforced by UNIQUE KEY).
 * Uses PreparedStatement to prevent SQL Injection.
 * Part of MVC – DAO layer.
 */
public class BudgetDAO {

    // ── CREATE / UPDATE (Upsert) ──────────────────────────────────────────────

    /**
     * Sets (or updates) the monthly budget for a user.
     * Uses INSERT ... ON DUPLICATE KEY UPDATE to handle both create and update.
     *
     * @param budget Budget object with userId, month, year, amount
     * @return true if saved successfully, false otherwise
     */
    public boolean setBudget(Budget budget) {
        // MySQL UPSERT: insert if not exists, update if exists
        String sql = "INSERT INTO budget (user_id, month, year, amount) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE amount = VALUES(amount)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, budget.getUserId());
            ps.setInt(2, budget.getMonth());
            ps.setInt(3, budget.getYear());
            ps.setDouble(4, budget.getAmount());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[BudgetDAO] setBudget error: " + e.getMessage());
            return false;
        }
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Retrieves the budget for a specific month and year.
     *
     * @param userId the logged-in user's ID
     * @param month  month 1-12
     * @param year   year e.g. 2025
     * @return Budget object, or null if no budget set for that month
     */
    public Budget getBudget(int userId, int month, int year) {
        String sql = "SELECT * FROM budget WHERE user_id = ? AND month = ? AND year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Budget b = new Budget();
                b.setId(rs.getInt("id"));
                b.setUserId(rs.getInt("user_id"));
                b.setMonth(rs.getInt("month"));
                b.setYear(rs.getInt("year"));
                b.setAmount(rs.getDouble("amount"));
                b.setCreatedAt(rs.getString("created_at"));
                return b;
            }

        } catch (SQLException e) {
            System.err.println("[BudgetDAO] getBudget error: " + e.getMessage());
        }
        return null; // No budget set for this month
    }

    /**
     * Retrieves the budget amount for the current month/year.
     * Convenience method used by the dashboard.
     *
     * @param userId the logged-in user's ID
     * @return budget amount, or 0.0 if no budget set
     */
    public double getCurrentMonthBudget(int userId) {
        // Get current month and year from MySQL
        String sql = "SELECT COALESCE(amount, 0) FROM budget "
                   + "WHERE user_id = ? AND month = MONTH(CURDATE()) AND year = YEAR(CURDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[BudgetDAO] getCurrentMonthBudget error: " + e.getMessage());
        }
        return 0.0;
    }
}
