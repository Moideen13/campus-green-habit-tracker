# -*- coding: utf-8 -*-
"""
Campus Green Habit Tracker - Full 60+ Page Documentation Generator
"""
import os
import zipfile
import re
import html

WORKSPACE_DIR = r"c:\Users\ashia\OneDrive\Desktop\web technology"
TEMPLATE_DOCX = r"C:\Users\ashia\.gemini\antigravity\brain\fe068bc1-88c5-41e3-8706-44d415e29f78\.user_uploaded\media_1793800039906_5c197160.docx"
OUTPUT_DOCX = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.docx")
OUTPUT_HTML = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.html")
OUTPUT_MD = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.md")

def read_file_safe(path):
    full_path = os.path.join(WORKSPACE_DIR, path)
    if os.path.exists(full_path):
        with open(full_path, 'r', encoding='utf-8', errors='ignore') as f:
            return f.read()
    return f"// File not found: {path}"

print("Reading source files for Appendix...")
sources = {
    'web_xml': read_file_safe('WebContent/WEB-INF/web.xml'),
    'sql_schema': read_file_safe('supabase_schema.sql'),
    'user_entry': read_file_safe('src/com/campusgreen/model/UserEntry.java'),
    'habit_entry': read_file_safe('src/com/campusgreen/model/HabitEntry.java'),
    'green_stats': read_file_safe('src/com/campusgreen/model/GreenStats.java'),
    'cert_request': read_file_safe('src/com/campusgreen/model/CertificateRequest.java'),
    'datastore': read_file_safe('src/com/campusgreen/repository/HabitDataStore.java'),
    'db_manager': read_file_safe('src/com/campusgreen/database/DatabaseManager.java'),
    'session_servlet': read_file_safe('src/com/campusgreen/servlet/SessionServlet.java'),
    'logger_servlet': read_file_safe('src/com/campusgreen/servlet/HabitLoggerServlet.java'),
    'view_servlet': read_file_safe('src/com/campusgreen/servlet/HabitViewServlet.java'),
    'analytics_servlet': read_file_safe('src/com/campusgreen/servlet/HabitAnalyticsServlet.java'),
    'index_html': read_file_safe('WebContent/index.html'),
    'login_html': read_file_safe('WebContent/login.html'),
    'log_habit_html': read_file_safe('WebContent/log-habit.html'),
    'view_habits_html': read_file_safe('WebContent/view-habits.html'),
    'analytics_html': read_file_safe('WebContent/analytics.html'),
    'admin_html': read_file_safe('WebContent/admin.html'),
    'profile_html': read_file_safe('WebContent/profile.html'),
    'certificate_html': read_file_safe('WebContent/certificate.html'),
    'app_js': read_file_safe('WebContent/js/app.js'),
    'style_css': read_file_safe('WebContent/css/style.css'),
    'compile_bat': read_file_safe('compile.bat'),
    'run_bat': read_file_safe('run.bat')
}
print(f"Loaded {len(sources)} source files successfully.")

