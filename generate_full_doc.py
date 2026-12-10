# -*- coding: utf-8 -*-
"""
Main generator script for Campus Green Habit Tracker 60+ Page Documentation
Outputs:
  - Campus_Green_Tracker_MCA_Project_Report.docx (native OpenXML matching template)
  - Campus_Green_Tracker_MCA_Project_Report.html (print-ready CSS paginated)
  - Campus_Green_Tracker_MCA_Project_Report.md   (exhaustive Markdown)
"""

import os
import zipfile
import re
import html
from report_content import get_report_metadata, get_table_of_contents_data
from report_sections import get_chapters_content
from generate_documentation_data import sources

WORKSPACE_DIR = r"c:\Users\ashia\OneDrive\Desktop\web technology"
TEMPLATE_DOCX = r"C:\Users\ashia\.gemini\antigravity\brain\fe068bc1-88c5-41e3-8706-44d415e29f78\.user_uploaded\media_1793800039906_5c197160.docx"
OUTPUT_DOCX = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.docx")
OUTPUT_HTML = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.html")
OUTPUT_MD = os.path.join(WORKSPACE_DIR, "Campus_Green_Tracker_MCA_Project_Report.md")

meta = get_report_metadata()
toc = get_table_of_contents_data()
chapters = get_chapters_content()

def xml_esc(s):
    if not s:
        return ""
    return str(s).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

print("Building Markdown documentation...")
md_lines = []

md_lines.append(f"# {meta['institution']}")
md_lines.append(f"### {meta['department']}")
md_lines.append(f"**Degree:** {meta['degree']} | **Course:** {meta['course_title']} ({meta['course_code']})")
md_lines.append(f"**Academic Year:** {meta['academic_year']} | **Semester:** {meta['semester']}")
md_lines.append("\n---\n")
md_lines.append(f"# PROJECT-BASED PRACTICAL REPORT ON:\n## {meta['title']}")
md_lines.append(f"**Submitted by:** {meta['candidate_name']} ({meta['candidate_reg']})  ")
md_lines.append(f"**Under the Guidance of:** {meta['guide_name']}  ")
md_lines.append("\n---\n")

md_lines.append("## Table of Contents\n")
md_lines.append("| S. No. | Topics | Page No. |")
md_lines.append("| :--- | :--- | :--- |")
for s_no, topic, pg in toc:
    indent = "&nbsp;&nbsp;&nbsp;&nbsp;" if "." in s_no else ""
    md_lines.append(f"| {s_no} | {indent}{topic} | {pg} |")
md_lines.append("\n---\n")

for ch in chapters:
    md_lines.append(f"\n# {ch['title']}\n")
    if "intro" in ch and ch["intro"]:
        md_lines.append(ch["intro"] + "\n")
    if "subsections" in ch:
        for sub in ch["subsections"]:
            md_lines.append(f"\n## {sub['title']}\n")
            md_lines.append(sub["content"] + "\n")
    md_lines.append("\n---\n")

md_lines.append("\n# 8 Appendix\n")
md_lines.append("This appendix provides the complete, verbatim source code listings and deployment configurations for the Campus Green Habit Tracker enterprise web application. All files are fully implemented, compiled, and actively operational on the embedded servlet runtime environment.\n")

appendix_files = [
    ("8.1 Deployment Descriptor (web.xml)", "WebContent/WEB-INF/web.xml", "xml", sources['web_xml']),
    ("8.2 Relational Database Schema (supabase_schema.sql)", "supabase_schema.sql", "sql", sources['sql_schema']),
    ("8.3.1 User Domain Entity (UserEntry.java)", "src/com/campusgreen/model/UserEntry.java", "java", sources['user_entry']),
    ("8.3.2 Habit Ingestion Domain Entity (HabitEntry.java)", "src/com/campusgreen/model/HabitEntry.java", "java", sources['habit_entry']),
    ("8.3.3 Sustainability Statistics Model (GreenStats.java)", "src/com/campusgreen/model/GreenStats.java", "java", sources['green_stats']),
    ("8.3.4 Certificate Request Model (CertificateRequest.java)", "src/com/campusgreen/model/CertificateRequest.java", "java", sources['cert_request']),
    ("8.4.1 In-Memory Fast Cache Store (HabitDataStore.java)", "src/com/campusgreen/repository/HabitDataStore.java", "java", sources['datastore']),
    ("8.4.2 Centralized Relational Persistence Engine (DatabaseManager.java)", "src/com/campusgreen/database/DatabaseManager.java", "java", sources['db_manager']),
    ("8.5.1 Authentication, RBAC & Certificate Approval Controller (SessionServlet.java)", "src/com/campusgreen/servlet/SessionServlet.java", "java", sources['session_servlet']),
    ("8.5.2 Carbon Ingestion & Mitigation Calculation Controller (HabitLoggerServlet.java)", "src/com/campusgreen/servlet/HabitLoggerServlet.java", "java", sources['logger_servlet']),
    ("8.5.3 Historical Ledger & Filtering Controller (HabitViewServlet.java)", "src/com/campusgreen/servlet/HabitViewServlet.java", "java", sources['view_servlet']),
    ("8.5.4 Statistical Aggregation & Leaderboard Analytics Controller (HabitAnalyticsServlet.java)", "src/com/campusgreen/servlet/HabitAnalyticsServlet.java", "java", sources['analytics_servlet']),
    ("8.6.1 Public Landing & Impact Dashboard (index.html)", "WebContent/index.html", "html", sources['index_html']),
    ("8.6.2 Unified Student & Administrative Login Portal (login.html)", "WebContent/login.html", "html", sources['login_html']),
    ("8.6.3 Environmental Activity Ingestion Form (log-habit.html)", "WebContent/log-habit.html", "html", sources['log_habit_html']),
    ("8.6.4 Personal Activity Ledger & Tabular Viewer (view-habits.html)", "WebContent/view-habits.html", "html", sources['view_habits_html']),
    ("8.6.5 Campus-Wide Sustainability Analytics & Leaderboard (analytics.html)", "WebContent/analytics.html", "html", sources['analytics_html']),
    ("8.6.6 Executive Administrative Governance Portal with Masked Passwords (admin.html)", "WebContent/admin.html", "html", sources['admin_html']),
    ("8.6.7 Student Sustainability Profile & Certificate Request Portal (profile.html)", "WebContent/profile.html", "html", sources['profile_html']),
    ("8.6.8 Cryptographic Single-Use Vector Certificate Generator (certificate.html)", "WebContent/certificate.html", "html", sources['certificate_html']),
    ("8.7 Client-Side Event-Driven Controller & DOM Engine (app.js)", "WebContent/js/app.js", "javascript", sources['app_js']),
    ("8.8 Global Responsive Design System & Ecological Theme (style.css)", "WebContent/css/style.css", "css", sources['style_css']),
    ("8.9.1 Java Compilation Script (compile.bat)", "compile.bat", "bat", sources['compile_bat']),
    ("8.9.2 Container Runtime Execution Script (run.bat)", "run.bat", "bat", sources['run_bat'])
]

for title, fpath, lang, code in appendix_files:
    md_lines.append(f"\n### {title}\n")
    md_lines.append(f"**File Location:** `{fpath}`  \n")
    md_lines.append(f"```{lang}\n{code}\n```\n")

full_md_content = "\n".join(md_lines)
with open(OUTPUT_MD, "w", encoding="utf-8") as f:
    f.write(full_md_content)
print(f"Wrote Markdown report ({len(full_md_content)} characters) to {OUTPUT_MD}")

# HTML BUILDER
print("Building Print-Ready Paginated HTML documentation...")
html_parts = []
html_parts.append("""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Campus Green Habit Tracker - MCA Project Report</title>
  <style>
    @page {
      size: A4;
      margin: 20mm;
    }
    body {
      font-family: 'Times New Roman', Times, serif;
      font-size: 12pt;
      line-height: 1.5;
      color: #111111;
      background-color: #FFFFFF;
      margin: 0;
      padding: 0;
    }
    .page {
      width: 210mm;
      min-height: 297mm;
      padding: 20mm;
      margin: 10mm auto;
      box-sizing: border-box;
      background: #FFFFFF;
      box-shadow: 0 0 10px rgba(0,0,0,0.1);
      page-break-after: always;
    }
    @media print {
      body { background: transparent; }
      .page {
        margin: 0;
        box-shadow: none;
        width: 100%;
        min-height: auto;
        padding: 0;
        page-break-after: always;
      }
    }
    .cover-page {
      text-align: center;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      min-height: 250mm;
    }
    .univ-title {
      font-size: 20pt;
      font-weight: bold;
      color: #0B0B0B;
      letter-spacing: 0.5px;
    }
    .dept-title {
      font-size: 14pt;
      font-weight: bold;
      color: #2E7D32;
      margin-bottom: 25px;
    }
    .project-report-tag {
      font-size: 13pt;
      font-style: italic;
      color: #555;
      margin-top: 15px;
    }
    .proj-title {
      font-size: 22pt;
      font-weight: bold;
      color: #1B5E20;
      margin: 20px 0;
      text-transform: uppercase;
      border-top: 2px solid #2E7D32;
      border-bottom: 2px solid #2E7D32;
      padding: 15px 0;
    }
    .sub-meta {
      font-size: 11pt;
      line-height: 1.6;
      margin: 20px auto;
      max-width: 80%;
    }
    .student-block {
      display: flex;
      justify-content: space-between;
      margin-top: 40px;
      text-align: left;
    }
    .h1-title {
      font-size: 18pt;
      font-weight: bold;
      color: #1B5E20;
      border-bottom: 2px solid #2E7D32;
      padding-bottom: 5px;
      margin-top: 30px;
      margin-bottom: 15px;
      page-break-before: always;
    }
    .h2-title {
      font-size: 14pt;
      font-weight: bold;
      color: #2E7D32;
      margin-top: 20px;
      margin-bottom: 10px;
    }
    p {
      text-align: justify;
      margin-bottom: 12px;
      text-indent: 20px;
    }
    .toc-table {
      width: 100%;
      border-collapse: collapse;
      margin: 20px 0;
    }
    .toc-table th, .toc-table td {
      border: 1px solid #CCCCCC;
      padding: 8px 12px;
      font-size: 11pt;
    }
    .toc-table th {
      background-color: #2E7D32;
      color: #FFFFFF;
      text-align: left;
    }
    .code-box {
      background-color: #F8F9FA;
      border: 1px solid #E0E0E0;
      border-left: 4px solid #2E7D32;
      padding: 10px 14px;
      font-family: 'Consolas', monospace;
      font-size: 9pt;
      line-height: 1.35;
      white-space: pre-wrap;
      word-break: break-all;
      margin: 15px 0;
    }
    .callout {
      background-color: #E8F5E9;
      border-left: 5px solid #4CAF50;
      padding: 10px 15px;
      margin: 10px 0;
      font-size: 10.5pt;
    }
  </style>
</head>
<body>
""")

html_parts.append(f"""
<div class="page cover-page">
  <div>
    <div class="univ-title">{meta['institution']}</div>
    <div style="font-size:11pt; color:#666;">{meta['sub_institution']}</div>
    <div class="dept-title">{meta['department']}</div>
    <div style="font-size: 15pt; font-weight: bold;">{meta['degree']}</div>
    <div class="project-report-tag">Project-based Practical Report on</div>
    <div class="proj-title">{meta['title']}</div>
  </div>
  
  <div class="sub-meta">
    Submitted in partial fulfilment of the requirements of <b>{meta['course_title']} ({meta['course_code']})</b> for <b>{meta['semester']} Semester</b> during the academic year <b>{meta['academic_year']}</b>
  </div>

  <div class="student-block">
    <div>
      <b>Submitted by:</b><br>
      {meta['candidate_name']}<br>
      Reg. No: <b>{meta['candidate_reg']}</b><br>
      MCA Batch 2026-2028
    </div>
    <div style="text-align: right;">
      <b>Under the guidance of:</b><br>
      {meta['guide_name']}<br>
      Dept. of Computer Science<br>
      Kristu Jayanti Institute of Technology
    </div>
  </div>
</div>
""")

html_parts.append("""
<div class="page">
  <h1 class="h1-title" style="page-break-before: avoid;">Table of Contents</h1>
  <table class="toc-table">
    <thead>
      <tr>
        <th style="width: 12%;">S. No.</th>
        <th style="width: 73%;">Topics</th>
        <th style="width: 15%;">Page No.</th>
      </tr>
    </thead>
    <tbody>
""")
for s_no, topic, pg in toc:
    is_major = "." not in s_no
    fw = "font-weight: bold; color: #1B5E20;" if is_major else ""
    ind = "&nbsp;&nbsp;&nbsp;&nbsp;&bull;&nbsp;" if not is_major else ""
    html_parts.append(f"""
      <tr>
        <td style="{fw} text-align: center;">{s_no}</td>
        <td style="{fw}">{ind}{topic}</td>
        <td style="{fw} text-align: center;">{pg}</td>
      </tr>
    """)
html_parts.append("""
    </tbody>
  </table>
</div>
""")

for ch in chapters:
    html_parts.append(f'<div class="page">')
    html_parts.append(f'<h1 class="h1-title">{html.escape(ch["title"])}</h1>')
    if "intro" in ch and ch["intro"]:
        for p in ch["intro"].split("\n\n"):
            if p.strip():
                html_parts.append(f'<p>{html.escape(p.strip())}</p>')
    if "subsections" in ch:
        for sub in ch["subsections"]:
            html_parts.append(f'<h2 class="h2-title">{html.escape(sub["title"])}</h2>')
            for p in sub["content"].split("\n\n"):
                p_str = p.strip()
                if not p_str:
                    continue
                if p_str.startswith("```"):
                    clean_code = p_str.replace("```", "").strip()
                    html_parts.append(f'<div class="code-box">{html.escape(clean_code)}</div>')
                elif p_str.startswith("TC") and "Result: PASS" in p_str:
                    html_parts.append(f'<div class="callout">{html.escape(p_str)}</div>')
                else:
                    html_parts.append(f'<p>{html.escape(p_str)}</p>')
    html_parts.append('</div>')

html_parts.append('<div class="page">')
html_parts.append('<h1 class="h1-title">8 Appendix – Complete Source Code & Configuration</h1>')
html_parts.append('<p>This appendix reproduces verbatim all 24 production source code files, configurations, deployment descriptors, database schemas, and compilation scripts governing the Campus Green Habit Tracker web application.</p>')

for title, fpath, lang, code in appendix_files:
    html_parts.append(f'<h2 class="h2-title">{html.escape(title)}</h2>')
    html_parts.append(f'<p><b>File Location:</b> <code>{html.escape(fpath)}</code></p>')
    html_parts.append(f'<div class="code-box">{html.escape(code)}</div>')

html_parts.append('</div>')
html_parts.append("</body></html>")

full_html_content = "".join(html_parts)
with open(OUTPUT_HTML, "w", encoding="utf-8") as f:
    f.write(full_html_content)
print(f"Wrote HTML report ({len(full_html_content)} characters) to {OUTPUT_HTML}")

# DOCX BUILDER
print("Building Word DOCX documentation using template package...")
drawing_xml = ""
if os.path.exists("drawing_snippet.xml"):
    with open("drawing_snippet.xml", "r", encoding="utf-8") as f:
        drawing_xml = f.read()

def docx_p(text, style="BodyText", align="both", bold=False, italic=False, sz=24, color="000000", space_after=120, space_before=0):
    b_tag = "<w:b/>" if bold else ""
    i_tag = "<w:i/>" if italic else ""
    return f"""<w:p>
      <w:pPr>
        <w:pStyle w:val="{style}"/>
        <w:jc w:val="{align}"/>
        <w:spacing w:before="{space_before}" w:after="{space_after}" w:line="280" w:lineRule="auto"/>
      </w:pPr>
      <w:r>
        <w:rPr>
          <w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman"/>
          {b_tag}
          {i_tag}
          <w:color w:val="{color}"/>
          <w:sz w:val="{sz}"/>
        </w:rPr>
        <w:t xml:space="preserve">{xml_esc(text)}</w:t>
      </w:r>
    </w:p>"""

def docx_code_line(text):
    return f"""<w:p>
      <w:pPr>
        <w:spacing w:before="20" w:after="20" w:line="220" w:lineRule="auto"/>
        <w:ind w:left="280" w:right="280"/>
        <w:shd w:val="clear" w:color="auto" w:fill="F4F6F4"/>
      </w:pPr>
      <w:r>
        <w:rPr>
          <w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/>
          <w:sz w:val="18"/>
          <w:color w:val="222222"/>
        </w:rPr>
        <w:t xml:space="preserve">{xml_esc(text)}</w:t>
      </w:r>
    </w:p>"""

def docx_page_break():
    return '<w:p><w:r><w:br w:type="page"/></w:r></w:p>'

doc_xml_parts = []
doc_xml_parts.append('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>')
doc_xml_parts.append('<w:document xmlns:wpc="http://schemas.microsoft.com/office/word/2010/wordprocessingCanvas" xmlns:cx="http://schemas.microsoft.com/office/drawing/2014/chartex" xmlns:mc="http://schemas.openxmlformats.org/markup-compatibility/2006" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:m="http://schemas.openxmlformats.org/officeDocument/2006/math" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:wp14="http://schemas.microsoft.com/office/word/2010/wordprocessingDrawing" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" xmlns:w10="urn:schemas-microsoft-com:office:word" xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:w14="http://schemas.microsoft.com/office/word/2010/wordml" mc:Ignorable="w14 wp14">')
doc_xml_parts.append('<w:body>')

# COVER PAGE
doc_xml_parts.append(docx_p(meta['institution'], style="Heading1", align="center", bold=True, sz=34, color="0B0B0B", space_before=100, space_after=60))
doc_xml_parts.append(docx_p(meta['sub_institution'], style="Normal", align="center", sz=22, color="555555", space_after=60))
doc_xml_parts.append(docx_p(meta['department'], style="Normal", align="center", bold=True, sz=26, color="2E7D32", space_after=180))

if drawing_xml:
    doc_xml_parts.append(f'<w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="120" w:after="180"/></w:pPr><w:r>{drawing_xml}</w:r></w:p>')

doc_xml_parts.append(docx_p(meta['degree'], style="Heading1", align="center", bold=True, sz=32, color="0B0B0B", space_before=100, space_after=80))
doc_xml_parts.append(docx_p("Project-based Practical Report on", style="Normal", align="center", italic=True, sz=26, color="555555", space_after=140))
doc_xml_parts.append(docx_p(meta['title'], style="Heading1", align="center", bold=True, sz=32, color="1B5E20", space_before=100, space_after=180))
doc_xml_parts.append(docx_p(f"Submitted in partial fulfilment of the requirements of {meta['course_title']} ({meta['course_code']}) for {meta['semester']} Semester during the academic year {meta['academic_year']}", style="BodyText", align="center", sz=24, color="222222", space_after=240))
doc_xml_parts.append(docx_p("Submitted by", style="Normal", align="center", bold=True, sz=26, color="000000", space_after=60))
doc_xml_parts.append(docx_p(f"{meta['candidate_name']} ({meta['candidate_reg']})", style="Heading21", align="center", bold=True, sz=26, color="2E7D32", space_after=180))
doc_xml_parts.append(docx_p("Under the guidance of", style="Normal", align="center", bold=True, sz=26, color="000000", space_after=60))
doc_xml_parts.append(docx_p(meta['guide_name'], style="Heading21", align="center", bold=True, sz=26, color="2E7D32", space_after=180))

doc_xml_parts.append(docx_page_break())

# TABLE OF CONTENTS
doc_xml_parts.append(docx_p("Table of Contents", style="Heading1", align="center", bold=True, sz=32, color="1B5E20", space_after=200))
doc_xml_parts.append('<w:tbl><w:tblPr><w:tblStyle w:val="TableGrid"/><w:tblW w:w="9200" w:type="dxa"/><w:tblBorders><w:top w:val="single" w:sz="6" w:space="0" w:color="2E7D32"/><w:left w:val="none"/><w:bottom w:val="single" w:sz="6" w:space="0" w:color="2E7D32"/><w:right w:val="none"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E0E0E0"/><w:insideV w:val="none"/></w:tblBorders></w:tblPr>')
doc_xml_parts.append('<w:tr><w:tc><w:tcPr><w:tcW w:w="1200" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="2E7D32"/></w:tcPr>' + docx_p("S. No.", style="Normal", align="center", bold=True, sz=22, color="FFFFFF", space_after=40, space_before=40) + '</w:tc>')
doc_xml_parts.append('<w:tc><w:tcPr><w:tcW w:w="6800" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="2E7D32"/></w:tcPr>' + docx_p("Topics", style="Normal", align="left", bold=True, sz=22, color="FFFFFF", space_after=40, space_before=40) + '</w:tc>')
doc_xml_parts.append('<w:tc><w:tcPr><w:tcW w:w="1200" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="2E7D32"/></w:tcPr>' + docx_p("Page No.", style="Normal", align="center", bold=True, sz=22, color="FFFFFF", space_after=40, space_before=40) + '</w:tc></w:tr>')

for s_no, topic, pg in toc:
    is_major = "." not in s_no
    row_bg = "F4F8F4" if is_major else "FFFFFF"
    tc_color = "1B5E20" if is_major else "222222"
    tc_bold = True if is_major else False
    ind_str = "    " if not is_major else ""
    doc_xml_parts.append(f'<w:tr><w:tc><w:tcPr><w:tcW w:w="1200" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="{row_bg}"/></w:tcPr>' + docx_p(s_no, style="Normal", align="center", bold=tc_bold, sz=20, color=tc_color, space_after=30, space_before=30) + '</w:tc>')
    doc_xml_parts.append(f'<w:tc><w:tcPr><w:tcW w:w="6800" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="{row_bg}"/></w:tcPr>' + docx_p(ind_str + topic, style="Normal", align="left", bold=tc_bold, sz=20, color=tc_color, space_after=30, space_before=30) + '</w:tc>')
    doc_xml_parts.append(f'<w:tc><w:tcPr><w:tcW w:w="1200" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="{row_bg}"/></w:tcPr>' + docx_p(pg, style="Normal", align="center", bold=tc_bold, sz=20, color=tc_color, space_after=30, space_before=30) + '</w:tc></w:tr>')

doc_xml_parts.append('</w:tbl>')
doc_xml_parts.append(docx_page_break())

for ch in chapters:
    doc_xml_parts.append(docx_p(ch['title'], style="Heading1", align="left", bold=True, sz=32, color="1B5E20", space_before=240, space_after=140))
    if "intro" in ch and ch["intro"]:
        for p in ch["intro"].split("\n\n"):
            if p.strip():
                doc_xml_parts.append(docx_p(p.strip(), style="BodyText", align="both", sz=24, space_after=120))
    if "subsections" in ch:
        for sub in ch["subsections"]:
            doc_xml_parts.append(docx_p(sub['title'], style="Heading21", align="left", bold=True, sz=26, color="2E7D32", space_before=180, space_after=100))
            for p in sub["content"].split("\n\n"):
                p_str = p.strip()
                if not p_str:
                    continue
                if p_str.startswith("```"):
                    for c_line in p_str.replace("```", "").split("\n"):
                        if c_line.strip():
                            doc_xml_parts.append(docx_code_line(c_line))
                else:
                    doc_xml_parts.append(docx_p(p_str, style="BodyText", align="both", sz=24, space_after=120))
    doc_xml_parts.append(docx_page_break())

doc_xml_parts.append(docx_p("8 Appendix", style="Heading1", align="left", bold=True, sz=32, color="1B5E20", space_before=240, space_after=140))
doc_xml_parts.append(docx_p("This appendix provides the complete, verbatim source code listings and deployment configurations for the Campus Green Habit Tracker enterprise web application. All files are fully implemented, compiled, and actively operational on the embedded servlet runtime environment.", style="BodyText", align="both", sz=24, space_after=140))

for title, fpath, lang, code in appendix_files:
    doc_xml_parts.append(docx_p(title, style="Heading21", align="left", bold=True, sz=26, color="2E7D32", space_before=180, space_after=80))
    doc_xml_parts.append(docx_p(f"File Location: {fpath}", style="Normal", italic=True, sz=20, color="555555", space_after=100))
    lines = code.split("\n")
    for l in lines:
        doc_xml_parts.append(docx_code_line(l))
    doc_xml_parts.append(docx_page_break())

doc_xml_parts.append('<w:sectPr w:rsidR="00552EC4" w:rsidSect="00F22BFB"><w:footerReference w:type="default" r:id="rId8"/><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440" w:header="708" w:footer="708" w:gutter="0"/><w:cols w:space="708"/><w:docGrid w:linePitch="360"/></w:sectPr>')
doc_xml_parts.append('</w:body></w:document>')

full_doc_xml = "".join(doc_xml_parts)

footer_xml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:ftr xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:p>
    <w:pPr>
      <w:pStyle w:val="Footer"/>
      <w:jc w:val="center"/>
    </w:pPr>
    <w:r>
      <w:rPr>
        <w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman"/>
        <w:sz w:val="20"/>
        <w:color w:val="777777"/>
      </w:rPr>
      <w:t xml:space="preserve">Campus Green Habit Tracker | Page </w:t>
    </w:r>
    <w:fldSimple w:instr="PAGE"/>
    <w:r>
      <w:rPr>
        <w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman"/>
        <w:sz w:val="20"/>
        <w:color w:val="777777"/>
      </w:rPr>
      <w:t xml:space="preserve"> of </w:t>
    </w:r>
    <w:fldSimple w:instr="NUMPAGES"/>
  </w:p>
</w:ftr>"""

with zipfile.ZipFile(TEMPLATE_DOCX, 'r') as zin:
    with zipfile.ZipFile(OUTPUT_DOCX, 'w', compression=zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            if item.filename == 'word/document.xml':
                zout.writestr(item.filename, full_doc_xml.encode('utf-8'))
            elif item.filename == 'word/footer1.xml':
                zout.writestr(item.filename, footer_xml.encode('utf-8'))
            else:
                zout.writestr(item.filename, zin.read(item.filename))

print(f"Successfully created: {OUTPUT_DOCX}")
print(f"File size: {os.path.getsize(OUTPUT_DOCX)} bytes")
print("All documentation artifacts generated successfully!")
