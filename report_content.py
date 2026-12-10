# -*- coding: utf-8 -*-
"""
Report content provider for Campus Green Habit Tracker
Kristu Jayanti Institute of Technology - MCA Web Technologies Lab Report
"""

def get_report_metadata():
    return {
        "institution": "KRISTU JAYANTI INSTITUTE OF TECHNOLOGY",
        "sub_institution": "(Affiliated to Bengaluru North University / Deemed to be University)",
        "department": "DEPARTMENT OF COMPUTER SCIENCE (MCA)",
        "degree": "Master of Computer Applications",
        "title": "CAMPUS GREEN HABIT TRACKER – SUSTAINABLE CAMPUS INITIATIVE",
        "course_title": "Web Technologies Lab",
        "course_code": "MCA204P1",
        "semester": "II",
        "academic_year": "2026–27",
        "candidate_name": "Raghav (and Project Contributors)",
        "candidate_reg": "26MDTA47",
        "guide_name": "Faculty Coordinator, Dept. of Computer Science",
        "lab_incharge": "Course Instructor & Lab In-charge"
    }

def get_table_of_contents_data():
    return [
        ("1", "Introduction", "6"),
        ("1.1", "Objectives", "7"),
        ("1.2", "Project Description", "9"),
        ("2", "Phase I – Basic Web Interface and Data Input", "12"),
        ("2.1", "Problem Statement and Use-Case Definition", "12"),
        ("2.2", "HTML Page Structure and Navigation", "16"),
        ("2.3", "Form Design and Input Fields", "21"),
        ("2.4", "Client-Side Validation Using JavaScript", "25"),
        ("3", "Phase II – Client–Server Data Flow", "29"),
        ("3.1", "Form Submission Using HTTP GET/POST", "29"),
        ("3.2", "Request Processing Using Servlets", "33"),
        ("3.3", "Dynamic Response Generation", "37"),
        ("3.4", "Application Deployment and Execution", "41"),
        ("4", "Phase III – Data Handling and State Management", "45"),
        ("4.1", "Data Storage and Management", "45"),
        ("4.2", "Dynamic Data Display", "50"),
        ("4.3", "Session Management", "54"),
        ("4.4", "Structured Output and Tabular Presentation", "58"),
        ("5", "Phase IV – Data Processing and Final Integration", "62"),
        ("5.1", "Data Filtering, Counting and Summary Operations", "62"),
        ("5.2", "Aggregated Results: Totals and Averages", "66"),
        ("5.3", "End-to-End Application Integration", "70"),
        ("5.4", "Testing, Execution and Results", "75"),
        ("6", "Conclusion", "83"),
        ("7", "References", "85"),
        ("8", "Appendix", "87"),
        ("8.1", "Deployment Descriptor (web.xml)", "87"),
        ("8.2", "Relational Database Schema (supabase_schema.sql)", "89"),
        ("8.3", "Domain Models (UserEntry, HabitEntry, GreenStats, CertificateRequest)", "91"),
        ("8.4", "Persistence & Access Layer (DatabaseManager, HabitDataStore)", "98"),
        ("8.5", "Controller Servlets (Session, Logger, View, Analytics)", "108"),
        ("8.6", "Web Interface Presentation Pages (HTML5 Suites)", "120"),
        ("8.7", "Client-Side Logic & Certificate Generation (app.js)", "138"),
        ("8.8", "Responsive Design System (style.css)", "146"),
        ("8.9", "Compilation & Server Runtime Scripts", "158")
    ]

