package com.expensetracker.dao;

import com.expensetracker.model.Expense;
import com.expensetracker.util.DBConnection;

import java.sql.*;
import java.util.*;

/**
 * ExpenseDAO – Data Access Object for Expense operations
 * -------------------------------------------------------
 * Handles all CRUD operations for the `expenses` table.
 * Uses PreparedStatement throughout to prevent SQL Injection.
 * Part of MVC – DAO layer.
 */
public class ExpenseDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Inserts a new expense record into the database.
     *
     * @param expense Expense object to insert
     * @return true if inserted successfully, false otherwise
     */
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, amount, category, payment_mode, expense_date, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, expense.getUserId());
            ps.setDouble(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setString(4, expense.getPaymentMode());
            ps.setString(5, expense.getExpenseDate());
            ps.setString(6, expense.getDescription());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] addExpense error: " + e.getMessage());
            return false;
        }
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Retrieves all expenses for a user, ordered by date descending.
     *
     * @param userId the logged-in user's ID
     * @return List of Expense objects
     */
    public List<Expense> getExpensesByUser(int userId) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id = ? ORDER BY expense_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getExpensesByUser error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves a single expense by its ID (ensures it belongs to the user).
     *
     * @param id     expense ID
     * @param userId the logged-in user's ID (security check)
     * @return Expense object, or null if not found
     */
    public Expense getExpenseById(int id, int userId) {
        String sql = "SELECT * FROM expenses WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getExpenseById error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves expenses with optional filters:
     * - category filter
     * - month/year filter
     * - keyword search (description)
     *
     * @param userId   the logged-in user's ID
     * @param category category filter (null = all)
     * @param month    month filter 1-12 (0 = all)
     * @param year     year filter (0 = all)
     * @param search   keyword to search in description (null = all)
     * @return filtered List of Expense objects
     */
    public List<Expense> getExpensesFiltered(int userId, String category,
                                              int month, int year, String search) {
        List<Expense> list = new ArrayList<>();

        // Dynamically build the query based on provided filters
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM expenses WHERE user_id = ?");

        if (category != null && !category.isEmpty()) sql.append(" AND category = ?");
        if (month > 0)                                sql.append(" AND MONTH(expense_date) = ?");
        if (year  > 0)                                sql.append(" AND YEAR(expense_date) = ?");
        if (search != null && !search.isEmpty())      sql.append(" AND description LIKE ?");
        sql.append(" ORDER BY expense_date DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setInt(idx++, userId);
            if (category != null && !category.isEmpty()) ps.setString(idx++, category);
            if (month > 0)                                ps.setInt(idx++, month);
            if (year  > 0)                                ps.setInt(idx++, year);
            if (search != null && !search.isEmpty())      ps.setString(idx++, "%" + search + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getExpensesFiltered error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves recent N expenses for the dashboard.
     *
     * @param userId the logged-in user's ID
     * @param limit  number of recent records to fetch
     * @return List of recent Expense objects
     */
    public List<Expense> getRecentExpenses(int userId, int limit) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getRecentExpenses error: " + e.getMessage());
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    /**
     * Updates an existing expense record.
     *
     * @param expense Expense object with updated values (must have valid id and userId)
     * @return true if updated successfully, false otherwise
     */
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET amount=?, category=?, payment_mode=?, "
                   + "expense_date=?, description=? WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, expense.getAmount());
            ps.setString(2, expense.getCategory());
            ps.setString(3, expense.getPaymentMode());
            ps.setString(4, expense.getExpenseDate());
            ps.setString(5, expense.getDescription());
            ps.setInt(6, expense.getId());
            ps.setInt(7, expense.getUserId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] updateExpense error: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /**
     * Deletes an expense record (user_id check ensures ownership).
     *
     * @param id     expense ID to delete
     * @param userId the logged-in user's ID
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteExpense(int id, int userId) {
        String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] deleteExpense error: " + e.getMessage());
            return false;
        }
    }

    // ── AGGREGATE / ANALYTICS ─────────────────────────────────────────────────

    /**
     * Calculates the total expense amount for a user.
     *
     * @param userId the logged-in user's ID
     * @return total expense amount (0.0 if none)
     */
    public double getTotalExpenses(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getTotalExpenses error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Calculates total expenses for a specific month/year.
     *
     * @param userId the logged-in user's ID
     * @param month  month (1-12)
     * @param year   year (e.g., 2025)
     * @return total expense amount for that month
     */
    public double getMonthlyExpenses(int userId, int month, int year) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses "
                   + "WHERE user_id = ? AND MONTH(expense_date) = ? AND YEAR(expense_date) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getMonthlyExpenses error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Returns category-wise total expenses for a user (for pie chart).
     *
     * @param userId the logged-in user's ID
     * @return Map of {category -> total_amount}
     */
    public Map<String, Double> getCategoryWiseExpenses(int userId) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT category, SUM(amount) AS total FROM expenses "
                   + "WHERE user_id = ? GROUP BY category ORDER BY total DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total"));
            }

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getCategoryWiseExpenses error: " + e.getMessage());
        }
        return map;
    }

    /**
     * Returns monthly totals for the past 6 months (for bar chart).
     *
     * @param userId the logged-in user's ID
     * @return List of maps: [{month: "Jan 2025", total: 5000.0}, ...]
     */
    public List<Map<String, Object>> getMonthlyTrend(int userId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(expense_date, '%b %Y') AS month_label, "
                   + "SUM(amount) AS total FROM expenses "
                   + "WHERE user_id = ? AND expense_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) "
                   + "GROUP BY YEAR(expense_date), MONTH(expense_date), DATE_FORMAT(expense_date, '%b %Y') "
                   + "ORDER BY YEAR(expense_date), MONTH(expense_date)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("month", rs.getString("month_label"));
                row.put("total", rs.getDouble("total"));
                list.add(row);
            }

        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getMonthlyTrend error: " + e.getMessage());
        }
        return list;
    }

    // ── Private Helper ────────────────────────────────────────────────────────

    /**
     * Maps a ResultSet row to an Expense object.
     * Keeps column mapping in one place to avoid duplication.
     */
    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setUserId(rs.getInt("user_id"));
        e.setAmount(rs.getDouble("amount"));
        e.setCategory(rs.getString("category"));
        e.setPaymentMode(rs.getString("payment_mode"));
        e.setExpenseDate(rs.getString("expense_date"));
        e.setDescription(rs.getString("description"));
        e.setCreatedAt(rs.getString("created_at"));
        return e;
    }
}
