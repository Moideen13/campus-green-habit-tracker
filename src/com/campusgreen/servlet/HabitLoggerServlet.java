package com.campusgreen.servlet;

import com.campusgreen.model.HabitEntry;
import com.campusgreen.repository.HabitDataStore;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet handling habit logging and data submission.
 * Satisfies Phase 2 (HTTP POST/GET & Servlet request processing) & Phase 3 (Session state management).
 */
public class HabitLoggerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // ── AUTHENTICATION GUARD ──────────────────────────────────────────────
        // Habit logging requires an active login (student OR admin).
        HttpSession authSession = request.getSession(false);
        boolean loggedIn = authSession != null &&
                (authSession.getAttribute("currentUser") != null ||
                 Boolean.TRUE.equals(authSession.getAttribute("adminLoggedIn")));

        String ajaxHeaderAuth = request.getHeader("X-Requested-With");
        boolean isAjaxAuth = "XMLHttpRequest".equalsIgnoreCase(ajaxHeaderAuth) ||
                             "json".equalsIgnoreCase(request.getParameter("responseType"));

        if (!loggedIn) {
            if (isAjaxAuth) {
                response.setContentType("application/json");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().print("{\"success\":false,\"message\":\"You must be logged in to log a habit. Please sign in first.\",\"redirect\":\"index.html\"}");
            } else {
                response.sendRedirect("index.html?error=" +
                    java.net.URLEncoder.encode("Please log in before logging a habit.", "UTF-8"));
            }
            return;
        }
        // ── END AUTH GUARD ────────────────────────────────────────────────────

        // Extract parameters from HTTP POST request
        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");
        String category = request.getParameter("category");
        String activity = request.getParameter("activity");
        String quantityStr = request.getParameter("quantity");
        String unit = request.getParameter("unit");
        String date = request.getParameter("date");
        String campusZone = request.getParameter("campusZone");
        String notes = request.getParameter("notes");
        String ajaxHeader = request.getHeader("X-Requested-With");
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(ajaxHeader) ||
                         "json".equalsIgnoreCase(request.getParameter("responseType"));

        // If studentName / rollNumber not supplied in form, fall back to session values
        // (useful when the form is pre-filled from session on the client side)
        if ((studentName == null || studentName.trim().isEmpty()) && authSession != null) {
            Object sv = authSession.getAttribute("currentUser");
            if (sv != null) studentName = sv.toString();
        }
        if ((rollNumber == null || rollNumber.trim().isEmpty()) && authSession != null) {
            Object rv = authSession.getAttribute("currentRoll");
            if (rv != null) rollNumber = rv.toString();
        }

        // Server-Side Data Validation
        StringBuilder errors = new StringBuilder();
        if (studentName == null || studentName.trim().isEmpty()) {
            errors.append("Student Name is required. ");
        }
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            errors.append("Roll/Student ID is required. ");
        }
        if (category == null || category.trim().isEmpty()) {
            errors.append("Habit Category is required. ");
        }
        if (activity == null || activity.trim().isEmpty()) {
            errors.append("Habit Activity is required. ");
        }
        double quantity = 0.0;
        try {
            quantity = Double.parseDouble(quantityStr != null ? quantityStr.trim() : "0");
            if (quantity <= 0) {
                errors.append("Quantity must be greater than zero. ");
            }
        } catch (NumberFormatException e) {
            errors.append("Invalid numerical value for quantity. ");
        }
        if (date == null || date.trim().isEmpty()) {
            errors.append("Date is required. ");
        }

        if (errors.length() > 0) {
            if (isAjax) {
                response.setContentType("application/json");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                PrintWriter out = response.getWriter();
                out.print("{\"success\":false,\"message\":\"" + errors.toString().trim() + "\"}");
                return;
            } else {
                response.sendRedirect("log-habit.html?error=" + java.net.URLEncoder.encode(errors.toString(), "UTF-8"));
                return;
            }
        }

        // Store submitted data in in-memory repository (Phase 3)
        HabitDataStore store = HabitDataStore.getInstance();
        HabitEntry newEntry = store.addHabit(
            studentName.trim(), rollNumber.trim().toUpperCase(), category.trim(),
            activity.trim(), quantity, unit != null ? unit.trim() : "units",
            date.trim(), campusZone != null ? campusZone.trim() : "Main Campus",
            notes != null ? notes.trim() : ""
        );

        // Update session counters (session already confirmed valid above)
        Integer sessionCount = (Integer) authSession.getAttribute("sessionHabitCount");
        authSession.setAttribute("sessionHabitCount", (sessionCount == null ? 0 : sessionCount) + 1);

        Integer sessionPoints = (Integer) authSession.getAttribute("sessionPoints");
        authSession.setAttribute("sessionPoints", (sessionPoints == null ? 0 : sessionPoints) + newEntry.getPoints());

        // Dynamic response generation
        if (isAjax) {
            response.setContentType("application/json");
            PrintWriter out = response.getWriter();
            out.print("{\"success\":true,\"message\":\"Habit logged successfully!\",\"entry\":" + newEntry.toJson() + "}");
        } else {
            response.sendRedirect("view-habits.html?success=true&id=" + newEntry.getId());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Return latest entry or redirect
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        HabitDataStore store = HabitDataStore.getInstance();
        java.util.List<HabitEntry> all = store.getAllHabits();
        if (all.isEmpty()) {
            out.print("{\"message\":\"No habits logged yet.\"}");
        } else {
            out.print(all.get(0).toJson());
        }
    }
}
