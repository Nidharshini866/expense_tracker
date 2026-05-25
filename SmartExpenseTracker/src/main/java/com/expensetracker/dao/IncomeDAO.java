package com.expensetracker.dao;

import com.expensetracker.model.Income;
import com.expensetracker.util.DBConnection;

import java.sql.*;
import java.util.*;

/**
 * IncomeDAO – Data Access Object for Income operations
 * ------------------------------------------------------
 * Handles all CRUD operations for the `income` table.
 * Uses PreparedStatement throughout to prevent SQL Injection.
 * Part of MVC – DAO layer.
 */
public class IncomeDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Inserts a new income record into the database.
     *
     * @param income Income object to insert
     * @return true if inserted successfully, false otherwise
     */
    public boolean addIncome(Income income) {
        String sql = "INSERT INTO income (user_id, amount, source, income_date, description) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, income.getUserId());
            ps.setDouble(2, income.getAmount());
            ps.setString(3, income.getSource());
            ps.setString(4, income.getIncomeDate());
            ps.setString(5, income.getDescription());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] addIncome error: " + e.getMessage());
            return false;
        }
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Retrieves all income records for a user, ordered by date descending.
     *
     * @param userId the logged-in user's ID
     * @return List of Income objects
     */
    public List<Income> getIncomeByUser(int userId) {
        List<Income> list = new ArrayList<>();
        String sql = "SELECT * FROM income WHERE user_id = ? ORDER BY income_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] getIncomeByUser error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves a single income record by ID (with user ownership check).
     *
     * @param id     income ID
     * @param userId the logged-in user's ID
     * @return Income object, or null if not found
     */
    public Income getIncomeById(int id, int userId) {
        String sql = "SELECT * FROM income WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] getIncomeById error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves income records filtered by month/year.
     *
     * @param userId the logged-in user's ID
     * @param month  month 1-12 (0 = all months)
     * @param year   year e.g. 2025 (0 = all years)
     * @return filtered List of Income objects
     */
    public List<Income> getIncomeFiltered(int userId, int month, int year) {
        List<Income> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM income WHERE user_id = ?");

        if (month > 0) sql.append(" AND MONTH(income_date) = ?");
        if (year  > 0) sql.append(" AND YEAR(income_date) = ?");
        sql.append(" ORDER BY income_date DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setInt(idx++, userId);
            if (month > 0) ps.setInt(idx++, month);
            if (year  > 0) ps.setInt(idx++, year);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] getIncomeFiltered error: " + e.getMessage());
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    /**
     * Updates an existing income record.
     *
     * @param income Income object with updated values
     * @return true if updated successfully, false otherwise
     */
    public boolean updateIncome(Income income) {
        String sql = "UPDATE income SET amount=?, source=?, income_date=?, description=? "
                   + "WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, income.getAmount());
            ps.setString(2, income.getSource());
            ps.setString(3, income.getIncomeDate());
            ps.setString(4, income.getDescription());
            ps.setInt(5, income.getId());
            ps.setInt(6, income.getUserId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] updateIncome error: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /**
     * Deletes an income record (user_id check ensures ownership).
     *
     * @param id     income ID to delete
     * @param userId the logged-in user's ID
     * @return true if deleted, false otherwise
     */
    public boolean deleteIncome(int id, int userId) {
        String sql = "DELETE FROM income WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] deleteIncome error: " + e.getMessage());
            return false;
        }
    }

    // ── AGGREGATE ─────────────────────────────────────────────────────────────

    /**
     * Calculates the total income for a user across all time.
     *
     * @param userId the logged-in user's ID
     * @return total income amount
     */
    public double getTotalIncome(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM income WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] getTotalIncome error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Calculates total income for a specific month/year.
     *
     * @param userId the logged-in user's ID
     * @param month  month 1-12
     * @param year   year e.g. 2025
     * @return total income for that month
     */
    public double getMonthlyIncome(int userId, int month, int year) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM income "
                   + "WHERE user_id = ? AND MONTH(income_date) = ? AND YEAR(income_date) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[IncomeDAO] getMonthlyIncome error: " + e.getMessage());
        }
        return 0.0;
    }

    // ── Private Helper ────────────────────────────────────────────────────────

    /** Maps a ResultSet row to an Income object. */
    private Income mapRow(ResultSet rs) throws SQLException {
        Income i = new Income();
        i.setId(rs.getInt("id"));
        i.setUserId(rs.getInt("user_id"));
        i.setAmount(rs.getDouble("amount"));
        i.setSource(rs.getString("source"));
        i.setIncomeDate(rs.getString("income_date"));
        i.setDescription(rs.getString("description"));
        i.setCreatedAt(rs.getString("created_at"));
        return i;
    }
}
