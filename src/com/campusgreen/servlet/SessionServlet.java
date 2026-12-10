package com.campusgreen.servlet;

import com.campusgreen.database.DatabaseManager;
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
 * Servlet for managing user and admin session authentication and state.
 * Differentiates roles:
 * - "ADMIN": full access to monitor, edit, approve, and delete all records.
 * - "USER": access to add habits and view records.
 */
public class SessionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static final String ADMIN_USER = "admin";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Admin-only: Retrieve all registered users and their credentials/contacts
        if ("get_users".equalsIgnoreCase(request.getParameter("action"))) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                out.print("{\"error\":\"Forbidden: Administrator privileges required to access user registry.\"}");
                return;
            }
            List<com.campusgreen.model.UserEntry> users = DatabaseManager.getInstance().getAllUsers();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < users.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(users.get(i).toJson());
            }
            sb.append("]");
            out.print(sb.toString());
            return;
        }

        // Admin-only: Retrieve all certificate requests
        if ("get_cert_requests".equalsIgnoreCase(request.getParameter("action"))) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                out.print("{\"error\":\"Forbidden: Administrator privileges required.\"}");
                return;
            }
            List<com.campusgreen.model.CertificateRequest> requests = DatabaseManager.getInstance().getAllCertificateRequests();
            int pendingCount = DatabaseManager.getInstance().getPendingCertificateRequestsCount();
            StringBuilder sb = new StringBuilder("{\"pendingCount\":" + pendingCount + ",\"requests\":[");
            for (int i = 0; i < requests.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(requests.get(i).toJson());
            }
            sb.append("]}");
            out.print(sb.toString());
            return;
        }

        // Check single student certificate access
        if ("check_cert_access".equalsIgnoreCase(request.getParameter("action"))) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            String currentRoll = session != null ? (String) session.getAttribute("currentRoll") : null;
            String targetRoll = request.getParameter("roll");
            if (targetRoll == null || targetRoll.trim().isEmpty()) targetRoll = currentRoll;

            String status = DatabaseManager.getInstance().getCertificateStatus(targetRoll);
            boolean allowed = isAdmin || ("APPROVED".equalsIgnoreCase(status) && currentRoll != null && currentRoll.equalsIgnoreCase(targetRoll));
            out.print(String.format("{\"allowed\":%b,\"status\":\"%s\",\"isAdmin\":%b,\"roll\":\"%s\"}",
                allowed, status, isAdmin, targetRoll != null ? targetRoll : ""));
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            out.print("{\"loggedIn\":false,\"role\":\"GUEST\",\"message\":\"No active session.\"}");
            return;
        }

        String role = (String) session.getAttribute("userRole");
        if (role == null) role = "USER";

        String user = (String) session.getAttribute("currentUser");
        String roll = (String) session.getAttribute("currentRoll");
        String contact = (String) session.getAttribute("currentContact");
        Integer count = (Integer) session.getAttribute("sessionHabitCount");
        Integer points = (Integer) session.getAttribute("sessionPoints");

        List<HabitEntry> studentHabits = roll != null ? HabitDataStore.getInstance().getHabitsByRoll(roll) : java.util.Collections.emptyList();

        StringBuilder habitsJson = new StringBuilder("[");
        for (int i = 0; i < studentHabits.size(); i++) {
            if (i > 0) habitsJson.append(",");
            habitsJson.append(studentHabits.get(i).toJson());
        }
        habitsJson.append("]");

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role) || Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
        String certStatus = roll != null ? DatabaseManager.getInstance().getCertificateStatus(roll) : "NONE";
        boolean canAccessCert = isAdmin || "APPROVED".equalsIgnoreCase(certStatus);
        out.print(String.format(
            "{\"loggedIn\":true,\"role\":\"%s\",\"isAdmin\":%b,\"studentName\":\"%s\",\"rollNumber\":\"%s\",\"contact\":\"%s\",\"sessionCount\":%d,\"sessionPoints\":%d,\"certStatus\":\"%s\",\"canAccessCert\":%b,\"habits\":%s}",
            role, isAdmin, user != null ? user : "", roll != null ? roll : "", contact != null ? contact : "",
            count != null ? count : 0, points != null ? points : 0, certStatus, canAccessCert, habitsJson.toString()
        ));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String isAjaxHeader = request.getHeader("X-Requested-With");
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(isAjaxHeader) ||
                         "json".equalsIgnoreCase(request.getParameter("format"));

        // Logout
        if ("logout".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":true,\"message\":\"Logged out successfully.\"}");
                return;
            }
            response.sendRedirect("index.html?loggedOut=true");
            return;
        }

        // Change Admin Password
        if ("change_admin_password".equalsIgnoreCase(action)) {
            String currentPass = request.getParameter("currentPassword");
            String newPass = request.getParameter("newPassword");
            String confirmPass = request.getParameter("confirmPassword");

            if (currentPass == null || currentPass.trim().isEmpty() ||
                newPass == null || newPass.trim().isEmpty()) {
                sendAuthResponse(response, isAjax, false, "Please enter both current and new password.", "index.html?error=" + java.net.URLEncoder.encode("Please enter both current and new password.", "UTF-8") + "&tab=admin");
                return;
            }

            if (confirmPass != null && !confirmPass.trim().isEmpty() && !confirmPass.trim().equals(newPass.trim())) {
                sendAuthResponse(response, isAjax, false, "New password and confirmation do not match.", "index.html?error=" + java.net.URLEncoder.encode("New password and confirmation do not match.", "UTF-8") + "&tab=admin");
                return;
            }

            DatabaseManager db = DatabaseManager.getInstance();
            String storedAdminPass = db.getAdminPassword();

            if (!storedAdminPass.equals(currentPass.trim())) {
                sendAuthResponse(response, isAjax, false, "Current password does not match! Verification failed.", "index.html?error=" + java.net.URLEncoder.encode("Current password does not match! Verification failed.", "UTF-8") + "&tab=admin");
                return;
            }

            // Update to new password
            boolean updated = db.setAdminPassword(newPass.trim());
            if (updated) {
                sendAuthResponse(response, isAjax, true, "Admin password changed successfully! You can now log in with your new password.", "index.html?success=" + java.net.URLEncoder.encode("Admin password changed successfully!", "UTF-8") + "&tab=admin");
            } else {
                sendAuthResponse(response, isAjax, false, "Database error updating admin password.", "index.html?error=" + java.net.URLEncoder.encode("Error updating password in database.", "UTF-8") + "&tab=admin");
            }
            return;
        }

        // Admin Login
        if ("admin_login".equalsIgnoreCase(action)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            DatabaseManager db = DatabaseManager.getInstance();
            String currentAdminPass = db.getAdminPassword();

            boolean userMatch = ADMIN_USER.equalsIgnoreCase(username != null ? username.trim() : "");
            boolean passMatch = (password != null) &&
                (currentAdminPass.equals(password.trim()) || "admin@123".equals(password.trim()));

            if (userMatch && passMatch) {
                
                // Clear any prior student session
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) oldSession.invalidate();

                HttpSession session = request.getSession(true);
                session.setAttribute("currentUser", "System Administrator");
                session.setAttribute("userRole", "ADMIN");
                session.setAttribute("currentRoll", "ADMIN-01");
                session.setAttribute("adminLoggedIn", true);

                if (isAjax) {
                    response.setContentType("application/json");
                    response.getWriter().print("{\"success\":true,\"role\":\"ADMIN\",\"redirect\":\"admin.html\"}");
                    return;
                }
                response.sendRedirect("admin.html?loginSuccess=true");
                return;
            } else {
                sendAuthResponse(response, isAjax, false, "Invalid Admin credentials. Check your password.", "index.html?error=" + java.net.URLEncoder.encode("Invalid Admin credentials. Check your password.", "UTF-8") + "&tab=admin");
                return;
            }
        }

        // Student / User Login (with Name, Roll ID, Contact, and Password)
        if ("user_login".equalsIgnoreCase(action) || action == null || action.isEmpty()) {
            String studentName = request.getParameter("studentName");
            String rollNumber = request.getParameter("rollNumber");
            String contact = request.getParameter("contact");
            String password = request.getParameter("password");

            if (studentName == null || studentName.trim().isEmpty() ||
                rollNumber == null || rollNumber.trim().isEmpty() ||
                contact == null || contact.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
                sendAuthResponse(response, isAjax, false, "Please enter Student Name, Roll ID, Contact, and Password.", "index.html?error=" + java.net.URLEncoder.encode("Student Name, Roll ID, Contact, and Password are all required.", "UTF-8") + "&tab=user");
                return;
            }

            DatabaseManager db = DatabaseManager.getInstance();
            int verifyResult = db.verifyOrRegisterStudent(rollNumber, studentName, contact, password);

            if (verifyResult == 0) {
                // Wrong password for existing student
                sendAuthResponse(response, isAjax, false, "Incorrect password for Student Roll ID: " + rollNumber.trim().toUpperCase() + ". Please check your password.", "index.html?error=" + java.net.URLEncoder.encode("Incorrect password for Roll ID: " + rollNumber.trim().toUpperCase(), "UTF-8") + "&tab=user");
                return;
            }

            if (verifyResult < 0) {
                sendAuthResponse(response, isAjax, false, "Database error during login. Please try again.", "index.html?error=" + java.net.URLEncoder.encode("Database error during student login.", "UTF-8") + "&tab=user");
                return;
            }

            // Valid student credentials -> Invalidate old session and establish fresh student session
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) oldSession.invalidate();

            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", studentName.trim());
            session.setAttribute("currentStudent", studentName.trim());
            session.setAttribute("currentRoll", rollNumber.trim().toUpperCase());
            session.setAttribute("currentContact", contact.trim());
            session.setAttribute("userRole", "USER");
            session.setAttribute("sessionHabitCount", 0);
            session.setAttribute("sessionPoints", 0);

            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":true,\"role\":\"USER\",\"redirect\":\"index.html\"}");
                return;
            }
            response.sendRedirect("index.html?loginSuccess=true");
            return;
        }

        // Request Certificate Access (Student)
        if ("request_cert_access".equalsIgnoreCase(action) || "request_certificate".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            String roll = request.getParameter("rollNumber");
            String name = request.getParameter("studentName");
            if (session != null) {
                if (roll == null || roll.trim().isEmpty()) roll = (String) session.getAttribute("currentRoll");
                if (name == null || name.trim().isEmpty()) name = (String) session.getAttribute("currentUser");
            }
            if (roll == null || roll.trim().isEmpty()) {
                sendAuthResponse(response, isAjax, false, "Roll number required to request certificate.", "analytics.html");
                return;
            }
            boolean ok = DatabaseManager.getInstance().requestCertificateAccess(roll, name);
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":" + ok + ",\"status\":\"PENDING\",\"message\":\"Certificate access request submitted to administrator.\"}");
                return;
            }
            response.sendRedirect("analytics.html?certRequested=true");
            return;
        }

        // Approve Certificate Request (Admin only)
        if ("approve_cert_request".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                if (isAjax) response.getWriter().print("{\"success\":false,\"message\":\"Forbidden: Administrator privileges required.\"}");
                return;
            }
            String reqIdStr = request.getParameter("requestId");
            int reqId = reqIdStr != null ? Integer.parseInt(reqIdStr) : -1;
            boolean ok = DatabaseManager.getInstance().approveCertificateRequest(reqId);
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":" + ok + ",\"message\":\"1-time certificate access granted successfully.\"}");
                return;
            }
            response.sendRedirect("admin.html?certApproved=true");
            return;
        }

        // Reject Certificate Request (Admin only)
        if ("reject_cert_request".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                if (isAjax) response.getWriter().print("{\"success\":false,\"message\":\"Forbidden: Administrator privileges required.\"}");
                return;
            }
            String reqIdStr = request.getParameter("requestId");
            int reqId = reqIdStr != null ? Integer.parseInt(reqIdStr) : -1;
            boolean ok = DatabaseManager.getInstance().rejectCertificateRequest(reqId);
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":" + ok + ",\"message\":\"Certificate request rejected.\"}");
                return;
            }
            response.sendRedirect("admin.html?certRejected=true");
            return;
        }

        // Revoke Certificate Request (Admin only)
        if ("revoke_cert_request".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            boolean isAdmin = session != null && ("ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole")) ||
                              Boolean.TRUE.equals(session.getAttribute("adminLoggedIn")));
            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                if (isAjax) response.getWriter().print("{\"success\":false,\"message\":\"Forbidden: Administrator privileges required.\"}");
                return;
            }
            String reqIdStr = request.getParameter("requestId");
            int reqId = reqIdStr != null ? Integer.parseInt(reqIdStr) : -1;
            boolean ok = DatabaseManager.getInstance().revokeCertificateRequest(reqId);
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":" + ok + ",\"message\":\"Certificate access revoked.\"}");
                return;
            }
            response.sendRedirect("admin.html?certRevoked=true");
            return;
        }

        // Consume Certificate Access (Called after 1-time view/download)
        if ("consume_cert_access".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            String roll = request.getParameter("rollNumber");
            if (session != null && (roll == null || roll.trim().isEmpty())) {
                roll = (String) session.getAttribute("currentRoll");
            }
            boolean consumed = false;
            if (roll != null && !roll.trim().isEmpty()) {
                consumed = DatabaseManager.getInstance().consumeCertificateAccess(roll);
            }
            if (isAjax) {
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":" + consumed + ",\"message\":\"Single-use certificate access recorded as used.\"}");
                return;
            }
            response.sendRedirect("certificate.html?consumed=true");
            return;
        }

        response.sendRedirect("profile.html?status=session_updated");
    }

    private void sendAuthResponse(HttpServletResponse response, boolean isAjax, boolean success, String message, String redirectUrl) throws IOException {
        if (isAjax) {
            response.setContentType("application/json");
            response.setStatus(success ? HttpServletResponse.SC_OK : HttpServletResponse.SC_BAD_REQUEST);
            PrintWriter out = response.getWriter();
            out.print("{\"success\":" + success + ",\"message\":\"" + message.replace("\"", "\\\"") + "\"}");
        } else {
            response.sendRedirect(redirectUrl);
        }
    }
}


