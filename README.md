# 🌱 Campus Green Habit Tracker
### Web Technology Academic Course Project &bull; CLO1, CLO2, CLO3

A complete, full-stack Java Servlet web application designed to encourage, record, quantify, and analyze sustainable and eco-friendly habits across a college campus (e.g., stair climbing, bicycle commutes, reusable bottle refills, energy conservation, plant-based diets).

---

## 📌 Phase-by-Phase Course Mapping

This project is structured and implemented strictly according to the 4 Course Content phases:

| Phase | Course Content Focus | CLO | Implemented Features & Files in This Project |
|---|---|---|---|
| **Phase 1** | **Basic Web Interface & Data Input** | **CLO1** | &bull; Defined eco-habit tracking use case<br>&bull; Semantic HTML5 layout and sticky navigation bar ([index.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/index.html))<br>&bull; Multi-field data input form with 8 inputs: Student Name, Roll ID, Category, Activity, Quantity, Unit, Date, Campus Zone, Reflection ([log-habit.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/log-habit.html))<br>&bull; Client-side JavaScript validation (empty checks, regex pattern for roll number, positive numeric quantity, future date restriction) and cascading dynamic dropdowns ([app.js](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/js/app.js)) |
| **Phase 2** | **Client-Server Data Flow** | **CLO2** | &bull; Form data submission using HTTP `POST` to `/log-habit`<br>&bull; Querying, filtering, and searches using HTTP `GET`<br>&bull; Java Servlet request processing with parameter extraction, validation, and environmental impact calculation ([HabitLoggerServlet.java](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/src/com/campusgreen/servlet/HabitLoggerServlet.java))<br>&bull; Dynamic HTTP response generation (JSON + HTML views) with deployment descriptor configuration ([web.xml](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/WEB-INF/web.xml)) |
| **Phase 3** | **Data Handling & State Management** | **CLO3** | &bull; Persistent embedded **H2 SQL Database** with JDBC operations ([DatabaseManager.java](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/src/com/campusgreen/database/DatabaseManager.java))<br>&bull; Permanent data storage ensuring records are retained when closed and reopened (`data/campus_green.mv.db`)<br>&bull; **Role-Based Access Control**: Student User vs Administrator authentication ([login.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/login.html), [SessionServlet.java](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/src/com/campusgreen/servlet/SessionServlet.java))<br>&bull; **Administrator Monitoring Console**: Full oversight to monitor, audit, export, and delete records ([admin.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/admin.html))<br>&bull; **Student User Access**: Restricted to recording habits & viewing public records ([view-habits.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/view-habits.html)) |
| **Phase 4** | **Data Processing & Final Integration** | **CLO3** | &bull; Data operations: Filtering by category, full-text student/activity search, sorting by date, points, or CO₂ directly through SQL queries<br>&bull; Aggregated statistics: Total habits logged, active students count, total CO₂ avoided (kg), total green points, average points per student ([HabitAnalyticsServlet.java](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/src/com/campusgreen/servlet/HabitAnalyticsServlet.java), [analytics.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/analytics.html))<br>&bull; Ranked **Campus Green Champions Leaderboard** &amp; real-world environmental equivalents<br>&bull; **Rewards of Appreciation**: Milestone award tiers (Bronze, Silver, Gold, Diamond) &amp; official printable **Certificate of Environmental Appreciation** ([certificate.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/certificate.html), [profile.html](file:///c:/Users/ashia/OneDrive/Desktop/web%20technology/WebContent/profile.html)) |

---

## 📂 Project Directory Structure

```text
web technology/
├── src/
│   └── com/
│       └── campusgreen/
│           ├── model/
│           │   ├── HabitEntry.java             # Entity model (attributes, calculations, JSON converter)
│           │   └── GreenStats.java             # Aggregation model (totals, averages, student ranking)
│           ├── database/
│           │   └── DatabaseManager.java        # H2 SQL Database manager (connection, tables, CRUD, SQL queries)
│           ├── repository/
│           │   └── HabitDataStore.java         # Persistent repository bridging servlets and database
│           └── servlet/
│               ├── HabitLoggerServlet.java     # Handles HTTP POST/GET for logging habits & session updates
│               ├── HabitViewServlet.java       # Handles HTTP GET/POST for structured tabular records & delete
│               ├── HabitAnalyticsServlet.java  # Processes aggregate summaries, KPIs & leaderboard
│               └── SessionServlet.java         # Manages HttpSession lifecycle, User/Admin login, authentication
├── data/
│   └── campus_green.mv.db                      # Persistent H2 SQL Database file (retains all records across restarts)
├── supabase_schema.sql                         # Supabase cloud PostgreSQL schema with tables, RLS & seed data
├── WebContent/
│   ├── index.html                              # Project homepage & phase implementation matrix
│   ├── login.html                              # Tabbed User (Student) & Admin authentication portal
│   ├── admin.html                              # Administrator Monitoring Console & audit table (full access)
│   ├── log-habit.html                          # Phase 1 & 2: Form with client-side JS validation
│   ├── view-habits.html                        # Phase 3 & 4: Structured data table with role differentiation
│   ├── certificate.html                        # Official Certificate of Environmental Appreciation (printable)
│   ├── analytics.html                          # Phase 4: Aggregated metrics, charts & student leaderboard
│   ├── profile.html                            # Student profile & milestone Rewards of Appreciation
│   ├── css/
│   │   └── style.css                           # Modern eco-themed CSS design system & print stylesheet
│   ├── js/
│   │   └── app.js                              # Client validation, cascading selects & live preview
│   └── WEB-INF/
│       ├── web.xml                             # Servlet deployment descriptor mappings
│       ├── classes/                            # Compiled Java bytecode (.class files)
│       └── lib/
│           ├── servlet-api.jar                 # Servlet API library
│           └── h2.jar                          # H2 SQL Database JDBC driver
├── lib/
│   ├── servlet-api.jar                         # Standard Java Servlet API
│   ├── h2.jar                                  # H2 SQL Database JDBC driver
│   └── winstone.jar                            # Embedded standalone servlet engine (zero-install runner)
├── compile.bat                                 # Windows script to compile all Java classes & database
├── run.bat                                     # 1-Click launcher: compiles & starts web server on port 8080
├── run.ps1                                     # PowerShell launcher script
├── build-war.bat                               # Generates deployable 'campus-green-tracker.war' for Tomcat
└── campus-green-tracker.war                    # Deployable WAR archive for Apache Tomcat
```


---

## 🚀 How to Run the Project

### Option A: Instant 1-Click Run (No Tomcat installation required)
Double-click `run.bat` or open PowerShell in this directory and execute:
```powershell
.\run.bat
```
*(or `.\run.ps1`)*

1. The script will automatically compile all Java servlets to `WebContent/WEB-INF/classes`.
2. It starts the embedded Servlet container on **Port 8080**.
3. It automatically opens your browser to:
   👉 **`http://localhost:8080/index.html`**

---

### Option B: Deploy to Apache Tomcat (Classic Web Server)
1. Run `build-war.bat` in this folder. It generates:
   ```text
   campus-green-tracker.war
   ```
2. Copy `campus-green-tracker.war` into your Apache Tomcat `webapps/` folder:
   ```text
   C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\
   ```
3. Start Tomcat and navigate to:
   👉 **`http://localhost:8080/campus-green-tracker/`**

---

## 🧪 Demonstration & Testing Walkthrough

Follow these steps for presentation or lab evaluation:

1. **Phase 1 (Client Validation):**
   - Go to `http://localhost:8080/log-habit.html`.
   - Click "Submit Habit" with empty fields &rarr; Notice immediate red validation error messages.
   - Enter an invalid roll number (e.g. `1`) &rarr; Error displayed.
   - Choose a category (e.g., **Mobility**) &rarr; Notice the "Specific Activity" dropdown dynamically populates with mobility activities (Bicycle, Walking, Carpool).
   - Type a quantity (e.g., `4.5` km) &rarr; Notice the **Live Impact Preview Box** instantly calculates `-0.95 kg CO₂` and `+45 Green Points` before submission!

2. **Phase 2 (HTTP POST & Servlet Processing):**
   - Fill in Student Name: `Rhea Kapoor`, Roll: `22CS402`, Category: `Green Diet`, Activity: `Plant-based Meal`, Quantity: `2`, Date: Today.
   - Click "Submit Habit" &rarr; An HTTP POST request is sent to `HabitLoggerServlet`.
   - The servlet extracts parameters, calculates carbon savings, saves into `HabitDataStore`, records the session, and redirects to the ledger.

3. **Phase 3 (State Management & Structured View):**
   - Click **View Records** (`view-habits.html` or `/view-habits`).
   - Notice the structured data table displaying IDs, timestamps, student details, category badges, CO₂ saved tags, and points.
   - Click **Session Profile** (`profile.html`). Notice the active `HttpSession` remembers `Rhea Kapoor`, how many habits were submitted during this session, and cumulative session points!

4. **Phase 4 (Data Operations, Aggregation & Leaderboard):**
   - On the records page, filter by category **Mobility** or search for student name **Aarav** &rarr; Table filters instantly.
   - Click **Analytics & Leaderboard** (`analytics.html`).
   - See aggregated KPI cards (Total Habits Logged, Total CO₂ Saved, Participating Students, Average Points).
   - Observe the ranked **Campus Green Champions Leaderboard** where top students are ranked with medals (🥇, 🥈, 🥉) by their cumulative points.
   - Review the **Real-World Environmental Equivalents** converting savings into Trees, Car Driving Avoided, and Plastic Bottles Saved.
