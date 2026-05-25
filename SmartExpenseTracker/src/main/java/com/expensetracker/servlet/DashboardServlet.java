package com.expensetracker.servlet;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.dao.IncomeDAO;
import com.expensetracker.model.Expense;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * DashboardServlet – Provides aggregated data for the dashboard
 * --------------------------------------------------------------
 * URL Pattern : GET /api/dashboard
 * Response    : JSON with totalIncome, totalExpenses, balance,
 *               budget, recentTransactions, monthlySummary
 *
 * Session Check: Redirects to login if session is invalid.
 */
@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final IncomeDAO  incomeDAO  = new IncomeDAO();
    private final BudgetDAO  budgetDAO  = new BudgetDAO();
    private final Gson       gson       = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        // ── Session Check ──────────────────────────────────────────────────
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\":false,\"message\":\"Not authenticated.\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        // ── Get current month/year ─────────────────────────────────────────
        LocalDate now   = LocalDate.now();
        int currentMonth = now.getMonthValue();
        int currentYear  = now.getYear();

        // ── Fetch all dashboard data ───────────────────────────────────────
        double totalIncome   = incomeDAO.getTotalIncome(userId);
        double totalExpenses = expenseDAO.getTotalExpenses(userId);
        double balance       = totalIncome - totalExpenses;

        double monthlyIncome   = incomeDAO.getMonthlyIncome(userId, currentMonth, currentYear);
        double monthlyExpenses = expenseDAO.getMonthlyExpenses(userId, currentMonth, currentYear);
        double monthlyBudget   = budgetDAO.getCurrentMonthBudget(userId);
        double remainingBudget = monthlyBudget - monthlyExpenses;

        // Get 5 most recent expenses for dashboard widget
        List<Expense> recentExpenses = expenseDAO.getRecentExpenses(userId, 5);

        // Get monthly expense trend (last 6 months)
        List<Map<String, Object>> monthlyTrend = expenseDAO.getMonthlyTrend(userId);

        // Get category-wise breakdown
        Map<String, Double> categoryData = expenseDAO.getCategoryWiseExpenses(userId);

        // ── Build response JSON ────────────────────────────────────────────
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("success",          true);
        data.put("totalIncome",      totalIncome);
        data.put("totalExpenses",    totalExpenses);
        data.put("balance",          balance);
        data.put("monthlyIncome",    monthlyIncome);
        data.put("monthlyExpenses",  monthlyExpenses);
        data.put("monthlyBudget",    monthlyBudget);
        data.put("remainingBudget",  remainingBudget);
        data.put("recentExpenses",   recentExpenses);
        data.put("monthlyTrend",     monthlyTrend);
        data.put("categoryData",     categoryData);
        data.put("fullname",         session.getAttribute("fullname"));

        out.print(gson.toJson(data));
    }
}
