package com.expensetracker.dao;

import com.expensetracker.model.User;
import com.expensetracker.util.DBConnection;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

/**
 * UserDAO – Data Access Object for User operations
 * -------------------------------------------------
 * Handles all database operations related to the `users` table.
 * Uses PreparedStatement to prevent SQL Injection.
 * Part of MVC – DAO layer (acts as the data layer between Servlet and DB).
 */
public class UserDAO {

    // ── Password Hashing ─────────────────────────────────────────────────────

    /**
     * Hashes a plain-text password using SHA-256.
     * In production, prefer BCrypt for better security.
     *
     * @param password plain-text password
     * @return SHA-256 hex string
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    // ── CRUD Operations ───────────────────────────────────────────────────────

    /**
     * Creates a new user in the database.
     *
     * @param user User object with fullname, email, and plain-text password
     * @return true if user was created successfully, false otherwise
     */
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (fullname, email, password) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullname());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashPassword(user.getPassword())); // Store hashed password
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UserDAO] createUser error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Finds a user by email and validates the password.
     * Used during login.
     *
     * @param email    user's email
     * @param password plain-text password to validate
     * @return User object if credentials match, null otherwise
     */
    public User validateLogin(String email, String password) {
        String sql = "SELECT id, fullname, email, created_at FROM users "
                   + "WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, hashPassword(password)); // Compare hashed password
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setFullname(rs.getString("fullname"));
                user.setEmail(rs.getString("email"));
                user.setCreatedAt(rs.getString("created_at"));
                return user;
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] validateLogin error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Checks whether an email address already exists in the database.
     * Used during registration to prevent duplicate accounts.
     *
     * @param email email to check
     * @return true if email exists, false otherwise
     */
    public boolean emailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // true if at least one row found

        } catch (SQLException e) {
            System.err.println("[UserDAO] emailExists error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves a user record by their ID.
     * Used for profile display.
     *
     * @param userId the user's ID
     * @return User object, or null if not found
     */
    public User getUserById(int userId) {
        String sql = "SELECT id, fullname, email, created_at FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setFullname(rs.getString("fullname"));
                user.setEmail(rs.getString("email"));
                user.setCreatedAt(rs.getString("created_at"));
                return user;
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] getUserById error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates the user's full name and email.
     *
     * @param userId   the user's ID
     * @param fullname new full name
     * @param email    new email address
     * @return true if update succeeded, false otherwise
     */
    public boolean updateProfile(int userId, String fullname, String email) {
        String sql = "UPDATE users SET fullname = ?, email = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullname);
            ps.setString(2, email);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UserDAO] updateProfile error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Changes the user's password after verifying the old password.
     *
     * @param userId      the user's ID
     * @param oldPassword current plain-text password
     * @param newPassword new plain-text password
     * @return true if password changed successfully, false if old password is wrong
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        // First verify the current password
        String verifySql = "SELECT id FROM users WHERE id = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement verifyPs = conn.prepareStatement(verifySql)) {

            verifyPs.setInt(1, userId);
            verifyPs.setString(2, hashPassword(oldPassword));
            ResultSet rs = verifyPs.executeQuery();

            if (!rs.next()) {
                return false; // Old password is incorrect
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] changePassword (verify) error: " + e.getMessage());
            return false;
        }

        // Update to new password
        String updateSql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement updatePs = conn.prepareStatement(updateSql)) {

            updatePs.setString(1, hashPassword(newPassword));
            updatePs.setInt(2, userId);
            return updatePs.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UserDAO] changePassword (update) error: " + e.getMessage());
            return false;
        }
    }
}
