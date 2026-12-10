package com.campusgreen.model;

import java.io.Serializable;

/**
 * Model representing a registered student user, including their login credentials,
 * contact information, and sustainability contribution summary.
 */
public class UserEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String rollNumber;
    private String studentName;
    private String contact;
    private String password;
    private String createdAt;
    private String lastLogin;
    private int habitCount;
    private int totalPoints;
    private double totalCo2;

    public UserEntry() {}

    public UserEntry(String rollNumber, String studentName, String contact, String password,
                     String createdAt, String lastLogin, int habitCount, int totalPoints, double totalCo2) {
        this.rollNumber = rollNumber;
        this.studentName = studentName;
        this.contact = contact != null ? contact : "";
        this.password = password != null ? password : "";
        this.createdAt = createdAt != null ? createdAt : "";
        this.lastLogin = lastLogin != null ? lastLogin : "";
        this.habitCount = habitCount;
        this.totalPoints = totalPoints;
        this.totalCo2 = totalCo2;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(String lastLogin) {
        this.lastLogin = lastLogin;
    }

    public int getHabitCount() {
        return habitCount;
    }

    public void setHabitCount(int habitCount) {
        this.habitCount = habitCount;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public double getTotalCo2() {
        return totalCo2;
    }

    public void setTotalCo2(double totalCo2) {
        this.totalCo2 = totalCo2;
    }

    public String toJson() {
        return String.format(
            "{\"rollNumber\":\"%s\",\"studentName\":\"%s\",\"contact\":\"%s\",\"password\":\"%s\",\"createdAt\":\"%s\",\"lastLogin\":\"%s\",\"habitCount\":%d,\"totalPoints\":%d,\"totalCo2\":%.2f}",
            escapeJson(rollNumber),
            escapeJson(studentName),
            escapeJson(contact),
            "••••••••",
            escapeJson(createdAt),
            escapeJson(lastLogin),
            habitCount,
            totalPoints,
            totalCo2
        );
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
