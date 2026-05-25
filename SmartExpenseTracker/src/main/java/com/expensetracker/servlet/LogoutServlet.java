package com.expensetracker.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;

/**
 * LogoutServlet – Invalidates the user session
 * ----------------------------------------------
 * URL Pattern : POST /api/logout
 * Response    : JSON { "success": true }
 *
 * Invalidates the HttpSession so the user is logged out.
 * Frontend redirects to login page on success.
 */
@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        // Invalidate the session (removes all session attributes)
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Return success – frontend handles the redirect
        response.getWriter().print("{\"success\":true,\"message\":\"Logged out successfully.\"}");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
