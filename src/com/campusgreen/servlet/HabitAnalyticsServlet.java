package com.campusgreen.servlet;

import com.campusgreen.model.GreenStats;
import com.campusgreen.repository.HabitDataStore;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Servlet for Phase 4: Aggregated Results, Summaries, Averages, and Leaderboard.
 */
public class HabitAnalyticsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HabitDataStore store = HabitDataStore.getInstance();
        GreenStats stats = store.getAggregatedStats();

        String format = request.getParameter("format");
        if ("json".equalsIgnoreCase(format) || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
            response.setContentType("application/json");
            PrintWriter out = response.getWriter();
            out.print(stats.toJson());
            return;
        }

        // Generate dynamic HTML Analytics & Leaderboard view
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Campus Green Analytics & Leaderboard</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");

        out.println("<header class='navbar'>");
        out.println("  <div class='nav-container'>");
        out.println("    <a href='index.html' class='brand'>Campus Green Habit Tracker</a>");
        out.println("    <nav class='nav-links'>");
        out.println("      <a href='index.html'>Home</a>");
        out.println("      <a href='log-habit.html'>+ Log Habit</a>");
        out.println("      <a href='view-habits.html'>View Records</a>");
        out.println("      <a href='analytics.html' class='active'>Analytics & Leaderboard</a>");
        out.println("      <a href='profile.html'>Session Profile</a>");
        out.println("    </nav>");
        out.println("  </div>");
        out.println("</header>");

        out.println("<main class='container'>");
        out.println("  <div class='page-heading'>");
        out.println("    <h1>Campus Sustainability Dashboard</h1>");
        out.println("    <p>Phase 4: Data Processing, Statistical Summaries, & Leaderboard Integration</p>");
        out.println("  </div>");

        // Aggregated KPI Cards
        out.println("  <div class='stats-grid'>");
        out.println("    <div class='stat-card'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3>" + stats.getTotalEntries() + "</h3>");
        out.println("        <p>Total Habits Logged</p>");
        out.println("      </div>");
        out.println("    </div>");

        out.println("    <div class='stat-card highlight'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3>" + String.format("%.2f", stats.getTotalCo2SavedKg()) + " kg</h3>");
        out.println("        <p>Total CO<sub>2</sub> Emissions Saved</p>");
        out.println("      </div>");
        out.println("    </div>");

        out.println("    <div class='stat-card'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3>" + stats.getTotalPoints() + "</h3>");
        out.println("        <p>Total Green Points</p>");
        out.println("      </div>");
        out.println("    </div>");

        out.println("    <div class='stat-card'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3>" + stats.getTotalStudents() + "</h3>");
        out.println("        <p>Active Students</p>");
        out.println("      </div>");
        out.println("    </div>");

        out.println("    <div class='stat-card'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3>" + String.format("%.1f", stats.getAvgPointsPerStudent()) + "</h3>");
        out.println("        <p>Avg Points / Student</p>");
        out.println("      </div>");
        out.println("    </div>");

        out.println("    <div class='stat-card'>");
        out.println("      <div class='stat-content'>");
        out.println("        <h3 class='text-truncate'>" + stats.getMostPopularActivity() + "</h3>");
        out.println("        <p>Top Campus Activity</p>");
        out.println("      </div>");
        out.println("    </div>");
        out.println("  </div>");

        // Two Column Layout: Category Distribution & Ecological Equivalents
        out.println("  <div class='grid-2-col'>");

        // Category Breakdown Card
        out.println("    <div class='card'>");
        out.println("      <div class='card-header'>");
        out.println("        <h2>Category Distribution</h2>");
        out.println("      </div>");
        out.println("      <div class='category-breakdown-list'>");
        if (stats.getTotalEntries() == 0 || stats.getCategoryDistribution().isEmpty()) {
            out.println("        <p style='color: #64748b; padding: 1.5rem 0; text-align: center;'>No habits logged yet. <a href='log-habit.html'>Log a green habit</a> to see category distribution.</p>");
        } else {
            int total = stats.getTotalEntries();
            for (Map.Entry<String, Integer> entry : stats.getCategoryDistribution().entrySet()) {
                int pct = (int) Math.round((entry.getValue() * 100.0) / total);
                out.println("        <div class='breakdown-item'>");
                out.println("          <div class='breakdown-label'>");
                out.println("            <span>" + entry.getKey() + "</span>");
                out.println("            <span><strong>" + entry.getValue() + "</strong> (" + pct + "%)</span>");
                out.println("          </div>");
                out.println("          <div class='progress-bar-bg'>");
                out.println("            <div class='progress-bar-fill' style='width: " + pct + "%;'></div>");
                out.println("          </div>");
                out.println("        </div>");
            }
        }
        out.println("      </div>");
        out.println("    </div>");

        // Campus Real-World Equivalents
        double co2 = stats.getTotalCo2SavedKg();
        double trees = Math.round((co2 / 21.0) * 100.0) / 100.0; // 1 tree absorbs ~21kg CO2/year
        double carKm = Math.round((co2 / 0.19) * 10.0) / 10.0;   // ~0.19kg CO2/km
        int bottles = (int) Math.round(co2 * 12.5);

        out.println("    <div class='card'>");
        out.println("      <div class='card-header'>");
        out.println("        <h2>Real-World Environmental Impact</h2>");
        out.println("      </div>");
        out.println("      <div class='impact-equivalents'>");
        out.println("        <div class='equiv-item'>");
        out.println("          <div>");
        out.println("            <h4>" + trees + " Trees Worth</h4>");
        out.println("            <p>Annual carbon absorption equivalent of " + trees + " urban trees.</p>");
        out.println("          </div>");
        out.println("        </div>");
        out.println("        <div class='equiv-item'>");
        out.println("          <div>");
        out.println("            <h4>" + carKm + " km Driving Avoided</h4>");
        out.println("            <p>Gasoline car exhaust miles eliminated from local campus atmosphere.</p>");
        out.println("          </div>");
        out.println("        </div>");
        out.println("        <div class='equiv-item'>");
        out.println("          <div>");
        out.println("            <h4>~" + bottles + " Plastic Bottles</h4>");
        out.println("            <p>Single-use items prevented from heading to local landfills.</p>");
        out.println("          </div>");
        out.println("        </div>");
        out.println("      </div>");
        out.println("    </div>");
        out.println("  </div>");

        // Leaderboard Table
        out.println("  <div class='card'>");
        out.println("    <div class='card-header'>");
        out.println("      <h2>Campus Green Champions (Leaderboard)</h2>");
        out.println("      <span class='text-muted'>Ranked by Cumulative Green Points</span>");
        out.println("    </div>");
        out.println("    <div class='table-responsive'>");
        out.println("      <table class='data-table'>");
        out.println("        <thead>");
        out.println("          <tr>");
        out.println("            <th>Rank</th>");
        out.println("            <th>Student Name</th>");
        out.println("            <th>Roll Number</th>");
        out.println("            <th>Habits Logged</th>");
        out.println("            <th>CO<sub>2</sub> Saved</th>");
        out.println("            <th>Green Points</th>");
        out.println("          </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");

        if (stats.getLeaderboard().isEmpty()) {
            out.println("          <tr>");
            out.println("            <td colspan='6' style='text-align:center; padding: 2.5rem; color: #64748b;'>");
            out.println("              <p style='font-size: 1.05rem; margin-bottom: 0.5rem;'>No students on the leaderboard yet.</p>");
            out.println("              <a href='log-habit.html' class='btn btn-primary btn-sm'>+ Log a Green Habit to Rank #1</a>");
            out.println("            </td>");
            out.println("          </tr>");
        } else {
            int rank = 1;
            for (GreenStats.StudentScore sc : stats.getLeaderboard()) {
                String medal = rank == 1 ? "1st" : (rank == 2 ? "2nd" : (rank == 3 ? "3rd" : "#" + rank));
                out.println("          <tr>");
                out.println("            <td><strong>" + medal + "</strong></td>");
                out.println("            <td>" + sc.getStudentName() + "</td>");
                out.println("            <td><code>" + sc.getRollNumber() + "</code></td>");
                out.println("            <td>" + sc.getHabitCount() + "</td>");
                out.println("            <td>" + String.format("%.2f", sc.getCo2SavedKg()) + " kg</td>");
                out.println("            <td><span class='metric-badge point-badge'>+" + sc.getTotalPoints() + " pts</span></td>");
                out.println("          </tr>");
                rank++;
            }
        }
        out.println("        </tbody>");
        out.println("      </table>");
        out.println("    </div>");
        out.println("  </div>");

        out.println("</main>");

        out.println("<footer class='footer'>");
        out.println("  <p>Campus Green Habit Tracker &bull; Aggregated Metrics & Dynamic Processing &bull; Phase 4</p>");
        out.println("</footer>");

        out.println("</body>");
        out.println("</html>");
    }
}
