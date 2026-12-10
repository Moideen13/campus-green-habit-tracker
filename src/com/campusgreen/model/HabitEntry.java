package com.campusgreen.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model representing a single student eco-friendly habit submission.
 * Satisfies Phase 1, Phase 2, and Phase 3 data structures.
 */
public class HabitEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String studentName;
    private String rollNumber;
    private String category;
    private String activity;
    private double quantity;
    private String unit;
    private String date;
    private String campusZone;
    private String notes;
    private double co2SavedKg;
    private int points;
    private String loggedTimestamp;

    public HabitEntry() {
        this.loggedTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public HabitEntry(int id, String studentName, String rollNumber, String category,
                      String activity, double quantity, String unit, String date,
                      String campusZone, String notes, double co2SavedKg, int points) {
        this.id = id;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.category = category;
        this.activity = activity;
        this.quantity = quantity;
        this.unit = unit;
        this.date = date;
        this.campusZone = campusZone;
        this.notes = notes;
        this.co2SavedKg = co2SavedKg;
        this.points = points;
        this.loggedTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getActivity() { return activity; }
    public void setActivity(String activity) { this.activity = activity; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getCampusZone() { return campusZone; }
    public void setCampusZone(String campusZone) { this.campusZone = campusZone; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getCo2SavedKg() { return co2SavedKg; }
    public void setCo2SavedKg(double co2SavedKg) { this.co2SavedKg = co2SavedKg; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getLoggedTimestamp() { return loggedTimestamp; }
    public void setLoggedTimestamp(String loggedTimestamp) { this.loggedTimestamp = loggedTimestamp; }

    /**
     * Converts model to JSON representation for AJAX/dynamic UI consumption.
     */
    public String toJson() {
        return String.format(
            "{\"id\":%d,\"studentName\":\"%s\",\"rollNumber\":\"%s\",\"category\":\"%s\",\"activity\":\"%s\",\"quantity\":%.2f,\"unit\":\"%s\",\"date\":\"%s\",\"campusZone\":\"%s\",\"notes\":\"%s\",\"co2SavedKg\":%.2f,\"points\":%d,\"loggedTimestamp\":\"%s\"}",
            id, escapeJson(studentName), escapeJson(rollNumber), escapeJson(category),
            escapeJson(activity), quantity, escapeJson(unit), escapeJson(date),
            escapeJson(campusZone), escapeJson(notes), co2SavedKg, points, escapeJson(loggedTimestamp)
        );
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }
}
