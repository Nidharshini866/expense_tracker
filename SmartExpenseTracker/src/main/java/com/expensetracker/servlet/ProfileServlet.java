package com.expensetracker.servlet;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

/**
 * ProfileServlet – Handles user profile view and update
 * -------------------------------------------------------
 * URL Pattern : /api/profile
 *
 * HTTP Methods:
 *  GET  /api/profile  → Get current user's profile data
 *  PUT  /api/profile  → Update profile (name/email) or change password
 */
@WebServlet("/api/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final Gson    gson    = new Gson();

    private Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (Integer) session.getAttribute("userId");
    }

    // ── GET – Fetch Profile ───────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"success\":false,\"message\":\"Not authenticated.\"}");
            return;
        }

        User user = userDAO.getUserById(userId);
        if (user != null) {
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("success",   true);
            res.put("id",        user.getId());
            res.put("fullname",  user.getFullname());
            res.put("email",     user.getEmail());
            res.put("createdAt", user.getCreatedAt());
            response.getWriter().print(gson.toJson(res));
        } else {
            response.getWriter().print("{\"success\":false,\"message\":\"User not found.\"}");
        }
    }

    // ── PUT – Update Profile or Change Password ────────────────────────────────

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"success\":false,\"message\":\"Not authenticated.\"}");
            return;
        }

        PrintWriter out = response.getWriter();

        try {
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);

            JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();
            String action = json.has("action") ? json.get("action").getAsString() : "update";

            if ("changePassword".equals(action)) {
                // Change password flow
                String oldPassword = json.get("oldPassword").getAsString();
                String newPassword = json.get("newPassword").getAsString();

                if (newPassword.length() < 6) {
                    out.print("{\"success\":false,\"message\":\"New password must be at least 6 characters.\"}");
                    return;
                }

                boolean changed = userDAO.changePassword(userId, oldPassword, newPassword);
                out.print(changed
                    ? "{\"success\":true,\"message\":\"Password changed successfully.\"}"
                    : "{\"success\":false,\"message\":\"Old password is incorrect.\"}");

            } else {
                // Update profile (name/email)
                String fullname = json.get("fullname").getAsString().trim();
                String email    = json.get("email").getAsString().trim().toLowerCase();

                if (fullname.isEmpty() || email.isEmpty()) {
                    out.print("{\"success\":false,\"message\":\"Name and email are required.\"}");
                    return;
                }

                boolean updated = userDAO.updateProfile(userId, fullname, email);
                if (updated) {
                    // Update session attributes
                    HttpSession session = request.getSession(false);
                    if (session != null) {
                        session.setAttribute("fullname", fullname);
                        session.setAttribute("email",    email);
                    }
                    out.print("{\"success\":true,\"message\":\"Profile updated successfully.\"}");
                } else {
                    out.print("{\"success\":false,\"message\":\"Failed to update profile.\"}");
                }
            }

        } catch (Exception e) {
            System.err.println("[ProfileServlet] doPut error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data or server error.\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, PUT, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(HttpServletResponse.SC_OK);
    }
}
