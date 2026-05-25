package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.dao.IncomeDAO;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * ReportServlet – Provides analytics data for Reports page
 * ----------------------------------------------------------
 * URL Pattern : GET /api/reports
 *
 * Returns:
 *  - Category-wise expense breakdown (for Pie Chart)
 *  - Monthly expense trend for last 6 months (for Bar Chart)
 *  - Savings summary (income vs expense)
 *
 * All data is returned as a single JSON object.
 */
@WebServlet("/api/reports")
public class ReportServlet extends HttpServlet {

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final IncomeDAO  incomeDAO  = new IncomeDAO();
    private final Gson       gson       = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        // Session check
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\":false,\"message\":\"Not authenticated.\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        // Get current month/year for savings calculation
        LocalDate now   = LocalDate.now();
        int month = now.getMonthValue();
        int year  = now.getYear();

        // Category-wise totals (for Pie Chart)
        Map<String, Double> categoryData = expenseDAO.getCategoryWiseExpenses(userId);

        // Monthly expense trend (for Bar Chart)
        List<Map<String, Object>> monthlyTrend = expenseDAO.getMonthlyTrend(userId);

        // Savings summary
        double totalIncome   = incomeDAO.getTotalIncome(userId);
        double totalExpenses = expenseDAO.getTotalExpenses(userId);
        double totalSavings  = totalIncome - totalExpenses;

        double monthlyIncome   = incomeDAO.getMonthlyIncome(userId, month, year);
        double monthlyExpenses = expenseDAO.getMonthlyExpenses(userId, month, year);
        double monthlySavings  = monthlyIncome - monthlyExpenses;

        // Build full response
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success",         true);
        res.put("categoryData",    categoryData);
        res.put("monthlyTrend",    monthlyTrend);
        res.put("totalIncome",     totalIncome);
        res.put("totalExpenses",   totalExpenses);
        res.put("totalSavings",    totalSavings);
        res.put("monthlyIncome",   monthlyIncome);
        res.put("monthlyExpenses", monthlyExpenses);
        res.put("monthlySavings",  monthlySavings);

        out.print(gson.toJson(res));
    }
}
