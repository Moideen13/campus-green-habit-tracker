package com.campusgreen.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Model representing aggregated green analytics, satisfying Phase 4 (CLO3).
 */
public class GreenStats implements Serializable {
    private static final long serialVersionUID = 1L;

    public static class StudentScore implements Serializable {
        private String studentName;
        private String rollNumber;
        private int totalPoints;
        private int habitCount;
        private double co2SavedKg;

        public StudentScore(String studentName, String rollNumber, int totalPoints, int habitCount, double co2SavedKg) {
            this.studentName = studentName;
            this.rollNumber = rollNumber;
            this.totalPoints = totalPoints;
            this.habitCount = habitCount;
            this.co2SavedKg = co2SavedKg;
        }

        public String getStudentName() { return studentName; }
        public String getRollNumber() { return rollNumber; }
        public int getTotalPoints() { return totalPoints; }
        public int getHabitCount() { return habitCount; }
        public double getCo2SavedKg() { return co2SavedKg; }

        public String toJson() {
            return String.format(
                "{\"studentName\":\"%s\",\"rollNumber\":\"%s\",\"totalPoints\":%d,\"habitCount\":%d,\"co2SavedKg\":%.2f}",
                studentName, rollNumber, totalPoints, habitCount, co2SavedKg
            );
        }
    }

    private int totalEntries;
    private int totalStudents;
    private double totalCo2SavedKg;
    private int totalPoints;
    private double avgPointsPerStudent;
    private String mostPopularActivity;
    private Map<String, Integer> categoryDistribution;
    private List<StudentScore> leaderboard;

    public GreenStats(int totalEntries, int totalStudents, double totalCo2SavedKg,
                      int totalPoints, double avgPointsPerStudent,
                      String mostPopularActivity, Map<String, Integer> categoryDistribution,
                      List<StudentScore> leaderboard) {
        this.totalEntries = totalEntries;
        this.totalStudents = totalStudents;
        this.totalCo2SavedKg = totalCo2SavedKg;
        this.totalPoints = totalPoints;
        this.avgPointsPerStudent = avgPointsPerStudent;
        this.mostPopularActivity = mostPopularActivity;
        this.categoryDistribution = categoryDistribution;
        this.leaderboard = leaderboard;
    }

    public int getTotalEntries() { return totalEntries; }
    public int getTotalStudents() { return totalStudents; }
    public double getTotalCo2SavedKg() { return totalCo2SavedKg; }
    public int getTotalPoints() { return totalPoints; }
    public double getAvgPointsPerStudent() { return avgPointsPerStudent; }
    public String getMostPopularActivity() { return mostPopularActivity; }
    public Map<String, Integer> getCategoryDistribution() { return categoryDistribution; }
    public List<StudentScore> getLeaderboard() { return leaderboard; }

    public String toJson() {
        StringBuilder catJson = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Integer> entry : categoryDistribution.entrySet()) {
            if (i > 0) catJson.append(",");
            catJson.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
            i++;
        }
        catJson.append("}");

        StringBuilder leadJson = new StringBuilder("[");
        for (int j = 0; j < leaderboard.size(); j++) {
            if (j > 0) leadJson.append(",");
            leadJson.append(leaderboard.get(j).toJson());
        }
        leadJson.append("]");

        return String.format(
            "{\"totalEntries\":%d,\"totalStudents\":%d,\"totalCo2SavedKg\":%.2f,\"totalPoints\":%d,\"avgPointsPerStudent\":%.2f,\"mostPopularActivity\":\"%s\",\"categories\":%s,\"leaderboard\":%s}",
            totalEntries, totalStudents, totalCo2SavedKg, totalPoints, avgPointsPerStudent,
            mostPopularActivity != null ? mostPopularActivity : "None", catJson.toString(), leadJson.toString()
        );
    }
}
