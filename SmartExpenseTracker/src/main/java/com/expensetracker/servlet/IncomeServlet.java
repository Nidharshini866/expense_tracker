package com.expensetracker.servlet;

import com.expensetracker.dao.IncomeDAO;
import com.expensetracker.model.Income;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

/**
 * IncomeServlet – REST-style Servlet for Income CRUD
 * ---------------------------------------------------
 * URL Pattern : /api/income
 *
 * HTTP Methods:
 *  GET    /api/income              → Get all/filtered income
 *  POST   /api/income              → Add new income
 *  PUT    /api/income              → Update income
 *  DELETE /api/income?id=X         → Delete income
 */
@WebServlet("/api/income")
public class IncomeServlet extends HttpServlet {

    private final IncomeDAO incomeDAO = new IncomeDAO();
    private final Gson      gson      = new Gson();

    private Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (Integer) session.getAttribute("userId");
    }

    private void sendUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().print("{\"success\":false,\"message\":\"Not authenticated.\"}");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        Integer userId = getUserId(request);
        if (userId == null) { sendUnauthorized(response); return; }

        // Optional filters
        String monthStr = request.getParameter("month");
        String yearStr  = request.getParameter("year");
        int month = (monthStr != null && !monthStr.isEmpty()) ? Integer.parseInt(monthStr) : 0;
        int year  = (yearStr  != null && !yearStr.isEmpty())  ? Integer.parseInt(yearStr)  : 0;

        List<Income> incomeList = incomeDAO.getIncomeFiltered(userId, month, year);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success", true);
        res.put("income",  incomeList);
        res.put("count",   incomeList.size());
        response.getWriter().print(gson.toJson(res));
    }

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
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);

            JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();

            Income income = new Income();
            income.setUserId(userId);
            income.setAmount(json.get("amount").getAsDouble());
            income.setSource(json.get("source").getAsString());
            income.setIncomeDate(json.get("incomeDate").getAsString());
            income.setDescription(json.has("description") && !json.get("description").isJsonNull()
                ? json.get("description").getAsString() : "");

            if (income.getAmount() <= 0) {
                out.print("{\"success\":false,\"message\":\"Amount must be greater than 0.\"}");
                return;
            }

            boolean added = incomeDAO.addIncome(income);
            out.print(added
                ? "{\"success\":true,\"message\":\"Income added successfully.\"}"
                : "{\"success\":false,\"message\":\"Failed to add income.\"}");

        } catch (Exception e) {
            System.err.println("[IncomeServlet] doPost error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data.\"}");
        }
    }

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

            Income income = new Income();
            income.setId(json.get("id").getAsInt());
            income.setUserId(userId);
            income.setAmount(json.get("amount").getAsDouble());
            income.setSource(json.get("source").getAsString());
            income.setIncomeDate(json.get("incomeDate").getAsString());
            income.setDescription(json.has("description") && !json.get("description").isJsonNull()
                ? json.get("description").getAsString() : "");

            boolean updated = incomeDAO.updateIncome(income);
            out.print(updated
                ? "{\"success\":true,\"message\":\"Income updated successfully.\"}"
                : "{\"success\":false,\"message\":\"Failed to update income.\"}");

        } catch (Exception e) {
            System.err.println("[IncomeServlet] doPut error: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid data.\"}");
        }
    }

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

        if (idParam == null) {
            out.print("{\"success\":false,\"message\":\"Income ID is required.\"}");
            return;
        }

        boolean deleted = incomeDAO.deleteIncome(Integer.parseInt(idParam), userId);
        out.print(deleted
            ? "{\"success\":true,\"message\":\"Income deleted successfully.\"}"
            : "{\"success\":false,\"message\":\"Failed to delete income.\"}");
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
