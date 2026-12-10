package com.campusgreen.model;

import java.io.Serializable;

/**
 * Model representing a student's request for single-use access to generate/download
 * an official Certificate of Appreciation.
 */
public class CertificateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String rollNumber;
    private String studentName;
    private String status; // "PENDING", "APPROVED", "USED", "REJECTED"
    private String requestedAt;
    private String approvedAt;
    private String usedAt;
    private String contact;
    private int habitCount;
    private int totalPoints;
    private double totalCo2;

    public CertificateRequest() {}

    public CertificateRequest(int id, String rollNumber, String studentName, String status,
                              String requestedAt, String approvedAt, String usedAt,
                              String contact, int habitCount, int totalPoints, double totalCo2) {
        this.id = id;
        this.rollNumber = rollNumber;
        this.studentName = studentName;
        this.status = status != null ? status : "PENDING";
        this.requestedAt = requestedAt != null ? requestedAt : "";
        this.approvedAt = approvedAt != null ? approvedAt : "";
        this.usedAt = usedAt != null ? usedAt : "";
        this.contact = contact != null ? contact : "";
        this.habitCount = habitCount;
        this.totalPoints = totalPoints;
        this.totalCo2 = totalCo2;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(String requestedAt) {
        this.requestedAt = requestedAt;
    }

    public String getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(String approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(String usedAt) {
        this.usedAt = usedAt;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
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
            "{\"id\":%d,\"rollNumber\":\"%s\",\"studentName\":\"%s\",\"status\":\"%s\",\"requestedAt\":\"%s\",\"approvedAt\":\"%s\",\"usedAt\":\"%s\",\"contact\":\"%s\",\"habitCount\":%d,\"totalPoints\":%d,\"totalCo2\":%.2f}",
            id,
            escapeJson(rollNumber),
            escapeJson(studentName),
            escapeJson(status),
            escapeJson(requestedAt),
            escapeJson(approvedAt),
            escapeJson(usedAt),
            escapeJson(contact),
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

