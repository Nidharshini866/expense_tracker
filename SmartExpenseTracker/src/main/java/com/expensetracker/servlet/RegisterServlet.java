package com.expensetracker.servlet;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;

/**
 * RegisterServlet – Handles new user registration
 * -------------------------------------------------
 * URL Pattern : POST /api/register
 * Request     : JSON body { "fullname": "...", "email": "...", "password": "..." }
 * Response    : JSON { "success": true/false, "message": "..." }
 *
 * Validates:
 * - All fields are required
 * - Email format
 * - Password minimum length (6 chars)
 * - Email uniqueness (no duplicate accounts)
 */
@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        try {
            // Read JSON body from AJAX request
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);
            String body = sb.toString();

            JsonObject json     = JsonParser.parseString(body).getAsJsonObject();
            String fullname     = json.get("fullname").getAsString().trim();
            String email        = json.get("email").getAsString().trim().toLowerCase();
            String password     = json.get("password").getAsString().trim();

            // ── Validation ────────────────────────────────────────────────
            if (fullname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"All fields are required.\"}");
                return;
            }
            if (fullname.length() < 2) {
                out.print("{\"success\":false,\"message\":\"Full name must be at least 2 characters.\"}");
                return;
            }
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                out.print("{\"success\":false,\"message\":\"Please enter a valid email address.\"}");
                return;
            }
            if (password.length() < 6) {
                out.print("{\"success\":false,\"message\":\"Password must be at least 6 characters.\"}");
                return;
            }

            // Check if email is already registered
            if (userDAO.emailExists(email)) {
                out.print("{\"success\":false,\"message\":\"Email is already registered. Please login.\"}");
                return;
            }

            // Create new user (password hashed inside DAO)
            User newUser = new User();
            newUser.setFullname(fullname);
            newUser.setEmail(email);
            newUser.setPassword(password);

            boolean created = userDAO.createUser(newUser);
            if (created) {
                out.print("{\"success\":true,\"message\":\"Registration successful! Please login.\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Registration failed. Please try again.\"}");
            }

        } catch (Exception e) {
            System.err.println("[RegisterServlet] Error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Server error. Please try again.\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(HttpServletResponse.SC_OK);
    }
}
