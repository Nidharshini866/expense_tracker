package com.expensetracker.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * LoginServlet – Handles user authentication
 * -------------------------------------------
 * URL Pattern : POST /api/login
 * Request     : JSON body { "email": "...", "password": "..." }
 * Response    : JSON { "success": true/false, "message": "...", "user": {...} }
 *
 * On success  : Creates an HttpSession and stores user info.
 * On failure  : Returns error message.
 *
 * Uses AJAX from the frontend – no page reload.
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set response type to JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Allow cross-origin requests (needed during development)
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        try {
            // Read the JSON request body sent via AJAX
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);
            String body = sb.toString();

            // Parse JSON body using Gson
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            String email    = json.get("email").getAsString().trim();
            String password = json.get("password").getAsString().trim();

            // Basic validation
            if (email.isEmpty() || password.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"Email and password are required.\"}");
                return;
            }

            // Validate credentials against the database
            User user = userDAO.validateLogin(email, password);

            if (user != null) {
                // Create a new session and store user details
                HttpSession session = request.getSession(true);
                session.setAttribute("userId",   user.getId());
                session.setAttribute("fullname", user.getFullname());
                session.setAttribute("email",    user.getEmail());
                session.setMaxInactiveInterval(30 * 60); // 30 minutes timeout

                // Return success with user info
                String jsonResponse = String.format(
                    "{\"success\":true,\"message\":\"Login successful\","
                  + "\"user\":{\"id\":%d,\"fullname\":\"%s\",\"email\":\"%s\"}}",
                    user.getId(), escapeJson(user.getFullname()), escapeJson(user.getEmail()));
                out.print(jsonResponse);
            } else {
                // Invalid credentials
                out.print("{\"success\":false,\"message\":\"Invalid email or password.\"}");
            }

        } catch (Exception e) {
            System.err.println("[LoginServlet] Error: " + e.getMessage());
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

    /** Escapes special JSON characters in strings */
    private String escapeJson(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}


//cd "c:\Users\mothi\OneDrive\Desktop\expense-tracker-project\SmartExpenseTracker"
// .\start-local.ps1


//http://localhost:8080/SmartExpenseTracker/



//.\stop-local.ps1
