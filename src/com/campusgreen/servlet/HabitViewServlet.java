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
import java.util.List;

/**
 * Servlet for displaying and formatting submitted habit records.
 * Satisfies Phase 3 (Displaying processed data, structured tables, session usage)
 * and Phase 4 (Filtering, searching, sorting operations).
 */
public class HabitViewServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String category = request.getParameter("category");
        String search = request.getParameter("search");
        String sortBy = request.getParameter("sortBy");
        String format = request.getParameter("format");

        HabitDataStore store = HabitDataStore.getInstance();
        List<HabitEntry> filteredHabits = store.filterHabits(category, search, sortBy);

        // Check if JSON output is requested
        if ("json".equalsIgnoreCase(format) || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
            response.setContentType("application/json");
            PrintWriter out = response.getWriter();
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < filteredHabits.size(); i++) {
                if (i > 0) json.append(",");
                json.append(filteredHabits.get(i).toJson());
            }
            json.append("]");
            out.print(json.toString());
            return;
        }

        // Render dynamic HTML response with state management and structured table
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        String sessionRole = (session != null && session.getAttribute("userRole") != null)
                ? (String) session.getAttribute("userRole") : "GUEST";
        boolean isAdmin = session != null && (
                "ADMIN".equalsIgnoreCase(sessionRole) ||
                Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")) ||
                "System Administrator".equalsIgnoreCase((String) session.getAttribute("currentUser"))
        );
        String sessionUser = (session != null && session.getAttribute("currentUser") != null)
                ? (String) session.getAttribute("currentUser")
                : ((session != null && session.getAttribute("currentStudent") != null) ? (String) session.getAttribute("currentStudent") : "Guest User");
        String sessionRoll = (session != null && session.getAttribute("currentRoll") != null)
                ? (String) session.getAttribute("currentRoll") : "";
        Integer sessionCount = (session != null && session.getAttribute("sessionHabitCount") != null)
                ? (Integer) session.getAttribute("sessionHabitCount") : 0;

        Integer sessionPts = (session != null && session.getAttribute("sessionPoints") != null)
                ? (Integer) session.getAttribute("sessionPoints") : 0;

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Campus Green Records - Dynamic View</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");

        out.println("<header class='navbar'>");
        out.println("  <div class='nav-container'>");
        out.println("    <a href='index.html' class='brand'>Campus Green Habit Tracker</a>");
        out.println("    <nav class='nav-links'>");
        out.println("      <a href='index.html'>Home</a>");
        out.println("      <a href='log-habit.html'>+ Log Habit</a>");
        out.println("      <a href='view-habits.html' class='active'>View Records</a>");
        out.println("      <a href='analytics.html'>Analytics & Leaderboard</a>");
        out.println("      <a href='profile.html'>Profile & Rewards</a>");
        if (isAdmin) {
            out.println("      <a href='admin.html' style='color: #ef4444; font-weight: 700;'>Admin Dashboard</a>");
        }
        out.println("      <a href='index.html' class='btn btn-outline' style='padding: 0.35rem 0.8rem; font-size: 0.85rem;'>Switch / Login</a>");
        out.println("    </nav>");
        out.println("  </div>");
        out.println("</header>");

        out.println("<main class='container'>");
        
        // Session Banner (Phase 3 State Management & Role Differentiation)
        out.println("<section class='session-badge-card'>");
        out.println("  <div class='session-info'>");
        if (isAdmin) {
            out.println("    <span class='badge' style='background:#fee2e2; color:#991b1b; font-weight:700;'>ADMINISTRATOR PRIVILEGES</span>");
            out.println("    <h3>Logged in as: " + sessionUser + "</h3>");
            out.println("    <p>Full monitoring authority: You can view, audit, and delete records across all campus zones.</p>");
        } else {
            out.println("    <span class='badge live-badge'>Student User</span>");
            out.println("    <h3>Welcome, " + sessionUser + " " + (!sessionRoll.isEmpty() ? "(" + sessionRoll + ")" : "") + "</h3>");
            out.println("    <p>Role: <strong>User</strong> (Authorized to log habits & view public ledger). Logged: <strong>" + sessionCount + "</strong> | Points: <strong>" + sessionPts + " pts</strong></p>");
        }
        out.println("  </div>");
        out.println("  <div class='session-actions'>");
        out.println("    <a href='log-habit.html' class='btn btn-primary'>+ Log New Habit</a>");
        if (isAdmin) {
            out.println("    <a href='admin.html' class='btn btn-secondary'>Open Admin Control Panel</a>");
        } else {
            out.println("    <a href='profile.html' class='btn btn-outline'>View My Rewards</a>");
        }
        out.println("  </div>");
        out.println("</section>");

        // Filter & Search Controls (Phase 4 Data Operations)
        out.println("<section class='filter-bar-card'>");
        out.println("  <form method='GET' action='view-habits' class='filter-form'>");
        out.println("    <div class='filter-group'>");
        out.println("      <label for='category'>Category:</label>");
        out.println("      <select name='category' id='category' onchange='this.form.submit()'>");
        String[] cats = {"All", "Mobility", "Waste Reduction", "Energy Conservation", "Water Conservation", "Green Diet"};
        for (String c : cats) {
            String selected = (category != null && category.equalsIgnoreCase(c)) ? "selected" : "";
            out.println("        <option value='" + c + "' " + selected + ">" + c + "</option>");
        }
        out.println("      </select>");
        out.println("    </div>");

        out.println("    <div class='filter-group search-group'>");
        out.println("      <label for='search'>Search Student / Activity:</label>");
        out.println("      <input type='text' name='search' id='search' placeholder='Name, Roll ID, Activity...' value='" + (search != null ? search : "") + "'>");
        out.println("    </div>");

        out.println("    <div class='filter-group'>");
        out.println("      <label for='sortBy'>Sort By:</label>");
        out.println("      <select name='sortBy' id='sortBy' onchange='this.form.submit()'>");
        String[] sortOptions = {"Latest", "points", "co2", "date"};
        String[] sortLabels = {"Newest First", "Highest Points", "Highest CO2 Saved", "Date"};
        for (int i = 0; i < sortOptions.length; i++) {
            String sel = (sortBy != null && sortBy.equalsIgnoreCase(sortOptions[i])) ? "selected" : "";
            out.println("        <option value='" + sortOptions[i] + "' " + sel + ">" + sortLabels[i] + "</option>");
        }
        out.println("      </select>");
        out.println("    </div>");

        out.println("    <button type='submit' class='btn btn-secondary'>Apply Filter</button>");
        out.println("    <a href='view-habits' class='btn btn-text'>Reset</a>");
        out.println("  </form>");
        out.println("</section>");

        // Structured Data Table (Phase 3 & Phase 4)
        out.println("<section class='table-container-card'>");
        out.println("  <div class='table-header'>");
        out.println("    <h2>Campus Habit Ledger (" + filteredHabits.size() + " records)</h2>");
        out.println("    <span class='table-subtext'>Persistent SQL Database &bull; Role: <strong>" + sessionRole + "</strong></span>");
        out.println("  </div>");

        if (filteredHabits.isEmpty()) {
            out.println("  <div class='empty-state' style='text-align: center; padding: 3rem;'>");
            out.println("    <p style='font-size: 1.15rem; color: #64748b; margin-bottom: 0.5rem;'>No habits recorded yet.</p>");
            out.println("    <p style='font-size: 0.9rem; color: #94a3b8; margin-bottom: 1.5rem;'>Records submitted via Phase 1 are permanently saved in H2 SQL Database and displayed here in real time.</p>");
            out.println("    <a href='log-habit.html' class='btn btn-primary'>+ Log Your First Green Habit</a>");
            out.println("  </div>");
        } else {
            out.println("  <div class='table-responsive'>");
            out.println("    <table class='data-table'>");
            out.println("      <thead>");
            out.println("        <tr>");
            out.println("          <th>ID</th>");
            out.println("          <th>Date</th>");
            out.println("          <th>Student</th>");
            out.println("          <th>Category</th>");
            out.println("          <th>Activity & Metric</th>");
            out.println("          <th>Campus Zone</th>");
            out.println("          <th>CO<sub>2</sub> Saved</th>");
            out.println("          <th>Green Points</th>");
            out.println("          <th>" + (isAdmin ? "Admin Action" : "Status") + "</th>");
            out.println("        </tr>");
            out.println("      </thead>");
            out.println("      <tbody>");

            for (HabitEntry h : filteredHabits) {
                out.println("        <tr>");
                out.println("          <td>#" + h.getId() + "</td>");
                out.println("          <td>" + h.getDate() + "</td>");
                out.println("          <td><strong>" + h.getStudentName() + "</strong><br><small class='text-muted'>" + h.getRollNumber() + "</small></td>");
                out.println("          <td><span class='category-pill cat-" + h.getCategory().toLowerCase().replaceAll("[^a-z]", "") + "'>" + h.getCategory() + "</span></td>");
                out.println("          <td><strong>" + h.getActivity() + "</strong><br><small class='text-muted'>" + h.getQuantity() + " " + h.getUnit() + "</small></td>");
                out.println("          <td>" + h.getCampusZone() + "</td>");
                out.println("          <td><span class='metric-badge co2-badge'>-" + String.format("%.2f", h.getCo2SavedKg()) + " kg</span></td>");
                out.println("          <td><span class='metric-badge point-badge'>+" + h.getPoints() + " pts</span></td>");
                out.println("          <td>");
                if (isAdmin) {
                    out.println("            <form method='POST' action='view-habits' onsubmit='return confirm(\"ADMIN CONFIRMATION: Delete habit record #" + h.getId() + "?\");' style='display:inline;'>");
                    out.println("              <input type='hidden' name='action' value='delete'>");
                    out.println("              <input type='hidden' name='id' value='" + h.getId() + "'>");
                    out.println("              <button type='submit' class='btn btn-danger-sm' title='Delete Record (Admin Only)'>&times; Delete</button>");
                    out.println("            </form>");
                } else {
                    out.println("            <span class='category-pill cat-greendiet' style='font-size:0.75rem;'>Logged</span>");
                }
                out.println("          </td>");
                out.println("        </tr>");
            }

            out.println("      </tbody>");
            out.println("    </table>");
            out.println("  </div>");
        }
        out.println("</section>");

        out.println("</main>");

        out.println("<footer class='footer'>");
        out.println("  <p>Campus Green Habit Tracker &bull; Role-Based Access: User & Admin &bull; CLO1 - CLO2 - CLO3</p>");
        out.println("</footer>");

        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        boolean isAdmin = session != null && (
                "ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")) ||
                "System Administrator".equalsIgnoreCase((String) session.getAttribute("currentUser"))
        );


        String action = request.getParameter("action");
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            idStr = request.getParameter("recordId");
        }

        String isAjaxHeader = request.getHeader("X-Requested-With");
        String acceptHeader = request.getHeader("Accept");
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(isAjaxHeader) ||
                         "json".equalsIgnoreCase(request.getParameter("format")) ||
                         (acceptHeader != null && acceptHeader.contains("application/json"));

        if ("delete".equalsIgnoreCase(action)) {
            if (!isAdmin) {
                if (isAjax) {
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    PrintWriter out = response.getWriter();
                    out.print("{\"success\":false,\"message\":\"Access Denied: Administrator privileges required to delete records.\"}");
                    return;
                } else {
                    response.sendRedirect("view-habits.html?error=" + java.net.URLEncoder.encode("Permission Denied: Only administrators have authority to delete records.", "UTF-8"));
                    return;
                }
            }

            boolean deleted = false;
            if (idStr != null && !idStr.trim().isEmpty()) {
                try {
                    int id = Integer.parseInt(idStr.trim());
                    deleted = HabitDataStore.getInstance().deleteById(id);
                    System.out.println("[HabitViewServlet] Admin delete request for Habit #" + id + ", deleted: " + deleted);
                } catch (NumberFormatException e) {
                    System.err.println("[HabitViewServlet] Invalid number format for delete ID: " + idStr);
                }
            }

            if (isAjax) {
                response.setContentType("application/json");
                PrintWriter out = response.getWriter();
                if (deleted) {
                    out.print("{\"success\":true,\"deletedId\":\"" + idStr + "\",\"message\":\"Record #" + idStr + " deleted successfully by Administrator.\"}");
                } else {
                    out.print("{\"success\":false,\"message\":\"Record #" + idStr + " not found or could not be deleted.\"}");
                }
                return;
            } else {
                response.sendRedirect("view-habits.html?deleted=" + (idStr != null ? idStr : "1"));
                return;
            }
        }

        response.sendRedirect("view-habits");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}


