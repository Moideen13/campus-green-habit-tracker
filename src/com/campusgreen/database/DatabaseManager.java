package com.campusgreen.database;

import com.campusgreen.model.CertificateRequest;
import com.campusgreen.model.HabitEntry;
import com.campusgreen.model.UserEntry;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager provides persistent SQL database operations for Campus Green Habit Tracker.
 * Uses an embedded H2 SQL Database with persistent storage in the 'data' directory.
 * Ensures habits are saved permanently even when the application is closed and reopened.
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private final String dbUrl;

    private DatabaseManager() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        // Persistent embedded database in data/campus_green.mv.db with AUTO_SERVER enabled
        this.dbUrl = "jdbc:h2:" + dataDir.getAbsolutePath().replace('\\', '/') + "/campus_green;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";
        initDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseManager] H2 Driver not found in classpath: " + e.getMessage());
        }
        return DriverManager.getConnection(dbUrl, "sa", "");
    }

    /**
     * Initializes the database schema.
     * Creates 'habits', 'users', and 'app_settings' tables if they do not exist.
     */
    public void initDatabase() {
        String habitsSql = "CREATE TABLE IF NOT EXISTS habits (" +
                           "  id INT AUTO_INCREMENT PRIMARY KEY," +
                           "  student_name VARCHAR(150) NOT NULL," +
                           "  roll_number VARCHAR(50) NOT NULL," +
                           "  category VARCHAR(100) NOT NULL," +
                           "  activity VARCHAR(150) NOT NULL," +
                           "  quantity DOUBLE NOT NULL," +
                           "  unit VARCHAR(50) NOT NULL," +
                           "  habit_date VARCHAR(50) NOT NULL," +
                           "  campus_zone VARCHAR(100)," +
                           "  notes TEXT," +
                           "  co2_saved DOUBLE NOT NULL," +
                           "  points INT NOT NULL," +
                           "  logged_timestamp VARCHAR(50) NOT NULL" +
                           ")";

        String usersSql = "CREATE TABLE IF NOT EXISTS users (" +
                          "  roll_number VARCHAR(50) PRIMARY KEY," +
                          "  student_name VARCHAR(150) NOT NULL," +
                          "  contact VARCHAR(100) DEFAULT ''," +
                          "  password VARCHAR(100) NOT NULL," +
                          "  created_at VARCHAR(50) NOT NULL," +
                          "  last_login VARCHAR(50) DEFAULT ''" +
                          ")";

        String settingsSql = "CREATE TABLE IF NOT EXISTS app_settings (" +
                             "  setting_key VARCHAR(50) PRIMARY KEY," +
                             "  setting_val VARCHAR(255) NOT NULL" +
                             ")";

        String certReqSql = "CREATE TABLE IF NOT EXISTS certificate_requests (" +
                            "  id INT AUTO_INCREMENT PRIMARY KEY," +
                            "  roll_number VARCHAR(50) NOT NULL," +
                            "  student_name VARCHAR(150) NOT NULL," +
                            "  status VARCHAR(30) NOT NULL," +
                            "  requested_at VARCHAR(50) NOT NULL," +
                            "  approved_at VARCHAR(50) DEFAULT ''," +
                            "  used_at VARCHAR(50) DEFAULT ''" +
                            ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(habitsSql);
            stmt.execute(usersSql);
            stmt.execute(settingsSql);
            stmt.execute(certReqSql);

            // Backward compatibility migrations for existing database files
            try {
                stmt.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS contact VARCHAR(100) DEFAULT ''");
            } catch (SQLException ignored) {}
            try {
                stmt.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login VARCHAR(50) DEFAULT ''");
            } catch (SQLException ignored) {}

            // Seed default admin password if not already set, or update from legacy default admin123 to admin@123
            String checkAdminSql = "SELECT COUNT(*) FROM app_settings WHERE setting_key = 'admin_password'";
            try (ResultSet rs = stmt.executeQuery(checkAdminSql)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO app_settings (setting_key, setting_val) VALUES ('admin_password', 'admin@123')");
                } else {
                    stmt.execute("UPDATE app_settings SET setting_val = 'admin@123' WHERE setting_key = 'admin_password' AND setting_val = 'admin123'");
                }
            }

            System.out.println("[DatabaseManager] Persistent database initialized successfully. DB URL: " + dbUrl);
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets current admin password from persistent database (defaults to admin@123).
     */
    public String getAdminPassword() {
        String sql = "SELECT setting_val FROM app_settings WHERE setting_key = 'admin_password'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("setting_val");
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error getting admin password: " + e.getMessage());
        }
        return "admin@123";
    }

    /**
     * Updates the admin password in the persistent database.
     */
    public boolean setAdminPassword(String newPassword) {
        String sql = "UPDATE app_settings SET setting_val = ? WHERE setting_key = 'admin_password'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                // In case it wasn't there
                String insertSql = "INSERT INTO app_settings (setting_key, setting_val) VALUES ('admin_password', ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setString(1, newPassword);
                    insertPs.executeUpdate();
                }
            }
            System.out.println("[DatabaseManager] Admin password successfully changed and persisted.");
            return true;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error updating admin password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Verifies student credentials or registers new student if first-time login.
     * Records and updates student name, contact info, and password.
     * Returns:
     *  1 = Success (matched password or successfully registered new student)
     *  0 = Incorrect Password (roll number exists but password didn't match)
     * -1 = Database error
     */
    public int verifyOrRegisterStudent(String rollNumber, String studentName, String contact, String password) {
        if (rollNumber == null || password == null) return -1;
        String cleanRoll = rollNumber.trim().toUpperCase();
        String cleanName = (studentName != null && !studentName.trim().isEmpty()) ? studentName.trim() : "Student";
        String cleanContact = (contact != null) ? contact.trim() : "";
        String cleanPass = password.trim();
        String now = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());

        String selectSql = "SELECT password, student_name, contact FROM users WHERE UPPER(roll_number) = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, cleanRoll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPass = rs.getString("password");
                    if (storedPass != null && storedPass.equals(cleanPass)) {
                        // Correct password -> update last_login and contact / name if provided
                        String updateSql = "UPDATE users SET last_login = ?, student_name = ?, contact = CASE WHEN ? <> '' THEN ? ELSE contact END WHERE UPPER(roll_number) = ?";
                        try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                            updatePs.setString(1, now);
                            updatePs.setString(2, cleanName);
                            updatePs.setString(3, cleanContact);
                            updatePs.setString(4, cleanContact);
                            updatePs.setString(5, cleanRoll);
                            updatePs.executeUpdate();
                        }
                        return 1; // Valid login
                    } else {
                        return 0; // Wrong password
                    }
                }
            }

            // Student does not exist yet -> Register new student with their credentials
            String insertSql = "INSERT INTO users (roll_number, student_name, contact, password, created_at, last_login) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, cleanRoll);
                insertPs.setString(2, cleanName);
                insertPs.setString(3, cleanContact);
                insertPs.setString(4, cleanPass);
                insertPs.setString(5, now);
                insertPs.setString(6, now);
                insertPs.executeUpdate();
                System.out.println("[DatabaseManager] New student registered: " + cleanName + " (" + cleanRoll + ") Contact: " + cleanContact);
                return 1;
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error verifying/registering student: " + e.getMessage());
            return -1;
        }
    }

    public int verifyOrRegisterStudent(String rollNumber, String studentName, String password) {
        return verifyOrRegisterStudent(rollNumber, studentName, "", password);
    }

    /**
     * Retrieves all registered users along with their habit submission count and points.
     * Accessible strictly by Administrator for audit and monitoring.
     */
    public List<UserEntry> getAllUsers() {
        List<UserEntry> list = new ArrayList<>();
        String sql = "SELECT u.roll_number, u.student_name, u.contact, u.password, u.created_at, u.last_login, " +
                     "       COUNT(h.id) AS habit_count, " +
                     "       COALESCE(SUM(h.points), 0) AS total_points, " +
                     "       COALESCE(SUM(h.co2_saved), 0.0) AS total_co2 " +
                     "FROM users u " +
                     "LEFT JOIN habits h ON UPPER(u.roll_number) = UPPER(h.roll_number) " +
                     "GROUP BY u.roll_number, u.student_name, u.contact, u.password, u.created_at, u.last_login " +
                     "ORDER BY u.created_at DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new UserEntry(
                    rs.getString("roll_number"),
                    rs.getString("student_name"),
                    rs.getString("contact"),
                    rs.getString("password"),
                    rs.getString("created_at"),
                    rs.getString("last_login"),
                    rs.getInt("habit_count"),
                    rs.getInt("total_points"),
                    rs.getDouble("total_co2")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error fetching all users: " + e.getMessage());
        }
        return list;
    }


    /**
     * Inserts a new habit record into the database and sets its generated ID.
     */
    public HabitEntry insertHabit(HabitEntry entry) {
        String sql = "INSERT INTO habits (student_name, roll_number, category, activity, quantity, unit, habit_date, campus_zone, notes, co2_saved, points, logged_timestamp) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entry.getStudentName());
            ps.setString(2, entry.getRollNumber());
            ps.setString(3, entry.getCategory());
            ps.setString(4, entry.getActivity());
            ps.setDouble(5, entry.getQuantity());
            ps.setString(6, entry.getUnit());
            ps.setString(7, entry.getDate());
            ps.setString(8, entry.getCampusZone());
            ps.setString(9, entry.getNotes() != null ? entry.getNotes() : "");
            ps.setDouble(10, entry.getCo2SavedKg());
            ps.setInt(11, entry.getPoints());
            ps.setString(12, entry.getLoggedTimestamp());

            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entry.setId(generatedKeys.getInt(1));
                }
            }
            System.out.println("[DatabaseManager] Habit #" + entry.getId() + " persistently stored in database for " + entry.getStudentName());
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error inserting habit: " + e.getMessage());
            e.printStackTrace();
        }
        return entry;
    }

    /**
     * Retrieves all habits from the database ordered by newest ID first.
     */
    public List<HabitEntry> getAllHabits() {
        List<HabitEntry> list = new ArrayList<>();
        String sql = "SELECT * FROM habits ORDER BY id DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error fetching all habits: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieves a single habit record by its ID.
     */
    public HabitEntry getHabitById(int id) {
        String sql = "SELECT * FROM habits WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error fetching habit by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Deletes a habit record by its ID.
     */
    public boolean deleteHabit(int id) {
        String sql = "DELETE FROM habits WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error deleting habit #" + id + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves habits recorded by a specific student roll number.
     */
    public List<HabitEntry> getHabitsByRoll(String rollNumber) {
        List<HabitEntry> list = new ArrayList<>();
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            return list;
        }

        String sql = "SELECT * FROM habits WHERE UPPER(roll_number) = UPPER(?) ORDER BY id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error fetching habits by roll: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Filters, searches, and sorts habits directly using SQL queries.
     */
    public List<HabitEntry> filterHabits(String category, String query, String sortBy) {
        List<HabitEntry> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM habits WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category)) {
            sql.append("AND UPPER(category) = UPPER(?) ");
            params.add(category.trim());
        }

        if (query != null && !query.trim().isEmpty()) {
            String pattern = "%" + query.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(student_name) LIKE ? OR LOWER(roll_number) LIKE ? OR LOWER(activity) LIKE ? OR LOWER(campus_zone) LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if ("points".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY points DESC, id DESC");
        } else if ("co2".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY co2_saved DESC, id DESC");
        } else if ("date".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY habit_date DESC, id DESC");
        } else {
            sql.append("ORDER BY id DESC");
        }

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error filtering habits: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Clears all records from the database table (useful for clean reset).
     */
    public void clearAll() {
        String sql = "DELETE FROM habits";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error clearing habits: " + e.getMessage());
        }
    }

    /**
     * Maps a ResultSet row to a HabitEntry model instance.
     */
    private HabitEntry mapRow(ResultSet rs) throws SQLException {
        HabitEntry entry = new HabitEntry(
            rs.getInt("id"),
            rs.getString("student_name"),
            rs.getString("roll_number"),
            rs.getString("category"),
            rs.getString("activity"),
            rs.getDouble("quantity"),
            rs.getString("unit"),
            rs.getString("habit_date"),
            rs.getString("campus_zone"),
            rs.getString("notes"),
            rs.getDouble("co2_saved"),
            rs.getInt("points")
        );
        entry.setLoggedTimestamp(rs.getString("logged_timestamp"));
        return entry;
    }

    /**
     * Gets the latest certificate request status for a student roll number.
     * Returns "NONE", "PENDING", "APPROVED", "USED", or "REJECTED".
     */
    public String getCertificateStatus(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) return "NONE";
        String sql = "SELECT status FROM certificate_requests WHERE UPPER(roll_number) = UPPER(?) ORDER BY id DESC LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error getting cert status: " + e.getMessage());
        }
        return "NONE";
    }

    /**
     * Submits a request for 1-time certificate generation access.
     */
    public boolean requestCertificateAccess(String rollNumber, String studentName) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) return false;
        String currentStatus = getCertificateStatus(rollNumber);
        if ("PENDING".equalsIgnoreCase(currentStatus) || "APPROVED".equalsIgnoreCase(currentStatus)) {
            return true; // Already pending or approved
        }
        String sql = "INSERT INTO certificate_requests (roll_number, student_name, status, requested_at, approved_at, used_at) VALUES (?, ?, 'PENDING', ?, '', '')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber.trim().toUpperCase());
            ps.setString(2, studentName != null ? studentName.trim() : "");
            ps.setString(3, new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error requesting cert access: " + e.getMessage());
            return false;
        }
    }

    /**
     * Approves a certificate request by ID (sets status to APPROVED for 1-time access).
     */
    public boolean approveCertificateRequest(int requestId) {
        String sql = "UPDATE certificate_requests SET status = 'APPROVED', approved_at = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
            ps.setInt(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error approving cert request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Rejects a certificate request by ID.
     */
    public boolean rejectCertificateRequest(int requestId) {
        String sql = "UPDATE certificate_requests SET status = 'REJECTED' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error rejecting cert request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Revokes an approved certificate request before it is used.
     */
    public boolean revokeCertificateRequest(int requestId) {
        String sql = "UPDATE certificate_requests SET status = 'REJECTED' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error revoking cert request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Consumes the single-use certificate access after the student generates/downloads it.
     */
    public boolean consumeCertificateAccess(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) return false;
        String sql = "UPDATE certificate_requests SET status = 'USED', used_at = ? " +
                     "WHERE id = (SELECT MAX(id) FROM certificate_requests WHERE UPPER(roll_number) = UPPER(?) AND status = 'APPROVED')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
            ps.setString(2, rollNumber.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error consuming cert access: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all certificate requests for the administrator dashboard audit table.
     */
    public List<CertificateRequest> getAllCertificateRequests() {
        List<CertificateRequest> list = new ArrayList<>();
        String sql = "SELECT cr.id, cr.roll_number, cr.student_name, cr.status, cr.requested_at, cr.approved_at, cr.used_at, " +
                     "       COALESCE(u.contact, '') AS contact, " +
                     "       COUNT(h.id) AS habit_count, " +
                     "       COALESCE(SUM(h.points), 0) AS total_points, " +
                     "       COALESCE(SUM(h.co2_saved), 0.0) AS total_co2 " +
                     "FROM certificate_requests cr " +
                     "LEFT JOIN users u ON UPPER(cr.roll_number) = UPPER(u.roll_number) " +
                     "LEFT JOIN habits h ON UPPER(cr.roll_number) = UPPER(h.roll_number) " +
                     "GROUP BY cr.id, cr.roll_number, cr.student_name, cr.status, cr.requested_at, cr.approved_at, cr.used_at, u.contact " +
                     "ORDER BY cr.id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CertificateRequest(
                    rs.getInt("id"),
                    rs.getString("roll_number"),
                    rs.getString("student_name"),
                    rs.getString("status"),
                    rs.getString("requested_at"),
                    rs.getString("approved_at"),
                    rs.getString("used_at"),
                    rs.getString("contact"),
                    rs.getInt("habit_count"),
                    rs.getInt("total_points"),
                    rs.getDouble("total_co2")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error fetching all cert requests: " + e.getMessage());
        }
        return list;
    }

    /**
     * Gets the count of pending certificate access requests for administrative notification badge.
     */
    public int getPendingCertificateRequestsCount() {
        String sql = "SELECT COUNT(*) FROM certificate_requests WHERE status = 'PENDING'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error counting pending cert requests: " + e.getMessage());
        }
        return 0;
    }
}
