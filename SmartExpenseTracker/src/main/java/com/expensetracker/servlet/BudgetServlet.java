package com.expensetracker.servlet;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Budget;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * BudgetServlet – Handles monthly budget get and set
 * ----------------------------------------------------
 * URL Pattern : /api/budget
 *
 * HTTP Methods:
 *  GET  /api/budget?month=X&year=Y  → Get budget for month/year
 *  POST /api/budget                  → Set/update budget
 *
 * Also returns spending data so the UI can show progress bars & alerts.
 */
@WebServlet("/api/budget")
public class BudgetServlet extends HttpServlet {

    private final BudgetDAO  budgetDAO  = new BudgetDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final Gson       gson       = new Gson();

    private Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (Integer) session.getAttribute("userId");
    }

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

        // Default to current month/year if not specified
        LocalDate now = LocalDate.now();
        String monthStr = request.getParameter("month");
        String yearStr  = request.getParameter("year");
        int month = (monthStr != null && !monthStr.isEmpty()) ? Integer.parseInt(monthStr) : now.getMonthValue();
        int year  = (yearStr  != null && !yearStr.isEmpty())  ? Integer.parseInt(yearStr)  : now.getYear();

        Budget budget = budgetDAO.getBudget(userId, month, year);
        double budgetAmount = (budget != null) ? budget.getAmount() : 0.0;
        double spent        = expenseDAO.getMonthlyExpenses(userId, month, year);
        double remaining    = budgetAmount - spent;
        double percentage   = (budgetAmount > 0) ? (spent / budgetAmount) * 100 : 0;

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success",    true);
        res.put("month",      month);
        res.put("year",       year);
        res.put("budget",     budgetAmount);
        res.put("spent",      spent);
        res.put("remaining",  remaining);
        res.put("percentage", Math.min(percentage, 100)); // cap at 100%
        res.put("exceeded",   spent > budgetAmount && budgetAmount > 0);

        response.getWriter().print(gson.toJson(res));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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

            int    month  = json.get("month").getAsInt();
            int    year   = json.get("year").getAsInt();
            double amount = json.get("amount").getAsDouble();

            if (amount <= 0) {
                out.print("{\"success\":false,\"message\":\"Budget amount must be greater than 0.\"}");
                return;
            }

            Budget budget = new Budget(userId, month, year, amount);
            boolean saved = budgetDAO.setBudget(budget);

            out.print(saved
                ? "{\"success\":true,\"message\":\"Budget saved successfully.\"}"
                : "{\"success\":false,\"message\":\"Failed to save budget.\"}");

        } catch (Exception e) {
            System.err.println("[BudgetServlet] doPost error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data.\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(HttpServletResponse.SC_OK);
    }
}
