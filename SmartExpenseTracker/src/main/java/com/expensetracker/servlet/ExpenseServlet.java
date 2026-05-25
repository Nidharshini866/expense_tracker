package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

/**
 * ExpenseServlet – REST-style Servlet for Expense CRUD
 * ------------------------------------------------------
 * URL Pattern : /api/expense
 *
 * HTTP Methods:
 *  GET    /api/expense              → Get all/filtered expenses
 *  GET    /api/expense?id=X         → Get single expense
 *  POST   /api/expense              → Add new expense
 *  PUT    /api/expense              → Update expense
 *  DELETE /api/expense?id=X         → Delete expense
 *
 * All endpoints require a valid session.
 */
@WebServlet("/api/expense")
public class ExpenseServlet extends HttpServlet {

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final Gson       gson       = new Gson();

    // ── Session Helper ────────────────────────────────────────────────────────

    private Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (Integer) session.getAttribute("userId");
    }

    private void sendUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().print("{\"success\":false,\"message\":\"Not authenticated.\"}");
    }

    // ── GET – List / Single Expense ───────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) { sendUnauthorized(response); return; }

        PrintWriter out = response.getWriter();
        String idParam = request.getParameter("id");

        if (idParam != null) {
            // Return a single expense by ID
            Expense expense = expenseDAO.getExpenseById(Integer.parseInt(idParam), userId);
            if (expense != null) {
                Map<String, Object> res = new HashMap<>();
                res.put("success", true);
                res.put("expense", expense);
                out.print(gson.toJson(res));
            } else {
                out.print("{\"success\":false,\"message\":\"Expense not found.\"}");
            }
            return;
        }

        // Filter parameters (optional)
        String category = request.getParameter("category");
        String monthStr = request.getParameter("month");
        String yearStr  = request.getParameter("year");
        String search   = request.getParameter("search");

        int month = (monthStr != null && !monthStr.isEmpty()) ? Integer.parseInt(monthStr) : 0;
        int year  = (yearStr  != null && !yearStr.isEmpty())  ? Integer.parseInt(yearStr)  : 0;

        List<Expense> expenses = expenseDAO.getExpensesFiltered(userId, category, month, year, search);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success",  true);
        res.put("expenses", expenses);
        res.put("count",    expenses.size());
        out.print(gson.toJson(res));
    }

    // ── POST – Add Expense ────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) { sendUnauthorized(response); return; }

        PrintWriter out = response.getWriter();

        try {
            // Parse JSON request body
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);

            JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();

            // Build Expense object from JSON
            Expense expense = new Expense();
            expense.setUserId(userId);
            expense.setAmount(json.get("amount").getAsDouble());
            expense.setCategory(json.get("category").getAsString());
            expense.setPaymentMode(json.get("paymentMode").getAsString());
            expense.setExpenseDate(json.get("expenseDate").getAsString());
            expense.setDescription(json.has("description") && !json.get("description").isJsonNull()
                ? json.get("description").getAsString() : "");

            // Validate amount
            if (expense.getAmount() <= 0) {
                out.print("{\"success\":false,\"message\":\"Amount must be greater than 0.\"}");
                return;
            }

            boolean added = expenseDAO.addExpense(expense);
            if (added) {
                out.print("{\"success\":true,\"message\":\"Expense added successfully.\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Failed to add expense.\"}");
            }

        } catch (Exception e) {
            System.err.println("[ExpenseServlet] doPost error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data or server error.\"}");
        }
    }

    // ── PUT – Update Expense ──────────────────────────────────────────────────

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) { sendUnauthorized(response); return; }

        PrintWriter out = response.getWriter();

        try {
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);

            JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();

            Expense expense = new Expense();
            expense.setId(json.get("id").getAsInt());
            expense.setUserId(userId);
            expense.setAmount(json.get("amount").getAsDouble());
            expense.setCategory(json.get("category").getAsString());
            expense.setPaymentMode(json.get("paymentMode").getAsString());
            expense.setExpenseDate(json.get("expenseDate").getAsString());
            expense.setDescription(json.has("description") && !json.get("description").isJsonNull()
                ? json.get("description").getAsString() : "");

            boolean updated = expenseDAO.updateExpense(expense);
            if (updated) {
                out.print("{\"success\":true,\"message\":\"Expense updated successfully.\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Failed to update expense.\"}");
            }

        } catch (Exception e) {
            System.err.println("[ExpenseServlet] doPut error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data or server error.\"}");
        }
    }

    // ── DELETE – Remove Expense ───────────────────────────────────────────────

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) { sendUnauthorized(response); return; }

        PrintWriter out = response.getWriter();

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            out.print("{\"success\":false,\"message\":\"Expense ID is required.\"}");
            return;
        }

        boolean deleted = expenseDAO.deleteExpense(Integer.parseInt(idParam), userId);
        if (deleted) {
            out.print("{\"success\":true,\"message\":\"Expense deleted successfully.\"}");
        } else {
            out.print("{\"success\":false,\"message\":\"Failed to delete expense.\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(HttpServletResponse.SC_OK);
    }
}
