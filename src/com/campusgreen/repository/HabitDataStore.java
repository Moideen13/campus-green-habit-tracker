package com.campusgreen.repository;

import com.campusgreen.database.DatabaseManager;
import com.campusgreen.model.HabitEntry;
import com.campusgreen.model.GreenStats;

import java.util.*;

/**
 * Repository layer for managing habit entries.
 * Persistently stores and retrieves habits via DatabaseManager (H2 SQL Database).
 * Guarantees that habits remain saved even when the browser or server is closed and reopened.
 */
public class HabitDataStore {
    private static HabitDataStore instance;
    private final DatabaseManager dbManager;

    private HabitDataStore() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public static synchronized HabitDataStore getInstance() {
        if (instance == null) {
            instance = new HabitDataStore();
        }
        return instance;
    }

    /**
     * Clears all habits from the database.
     */
    public synchronized void clearAll() {
        dbManager.clearAll();
    }

    /**
     * Adds a new habit, computes environmental impact and points,
     * and persistently stores it in the SQL database.
     */
    public synchronized HabitEntry addHabit(String studentName, String rollNumber, String category,
                                           String activity, double quantity, String unit, String date,
                                           String campusZone, String notes) {
        double co2Saved = calculateCo2(category, activity, quantity);
        int points = calculatePoints(category, activity, quantity);

        HabitEntry entry = new HabitEntry(0, studentName, rollNumber, category, activity,
                                         quantity, unit, date, campusZone, notes, co2Saved, points);

        // Store directly into persistent SQL database
        return dbManager.insertHabit(entry);
    }

    public void addEntry(HabitEntry entry) {
        dbManager.insertHabit(entry);
    }

    public List<HabitEntry> getAllHabits() {
        return dbManager.getAllHabits();
    }

    public HabitEntry getById(int id) {
        return dbManager.getHabitById(id);
    }

    public boolean deleteById(int id) {
        return dbManager.deleteHabit(id);
    }

    /**
     * Phase 4: Simple Data Operations - Filtering, Searching, and Sorting via SQL
     */
    public List<HabitEntry> filterHabits(String category, String query, String sortBy) {
        return dbManager.filterHabits(category, query, sortBy);
    }

    /**
     * Filter habits by specific student roll number (for Session / Profile tracking).
     */
    public List<HabitEntry> getHabitsByRoll(String rollNumber) {
        return dbManager.getHabitsByRoll(rollNumber);
    }

    /**
     * Phase 4: Data Processing & Aggregated Results (Totals, Averages, Leaderboard)
     */
    public GreenStats getAggregatedStats() {
        List<HabitEntry> habitList = dbManager.getAllHabits();
        int totalEntries = habitList.size();
        Set<String> uniqueStudents = new HashSet<>();
        double totalCo2 = 0.0;
        int totalPoints = 0;
        Map<String, Integer> catCounts = new HashMap<>();
        Map<String, Integer> activityCounts = new HashMap<>();
        Map<String, GreenStats.StudentScore> studentTotals = new HashMap<>();

        for (HabitEntry h : habitList) {
            uniqueStudents.add(h.getRollNumber().toUpperCase());
            totalCo2 += h.getCo2SavedKg();
            totalPoints += h.getPoints();

            catCounts.put(h.getCategory(), catCounts.getOrDefault(h.getCategory(), 0) + 1);
            activityCounts.put(h.getActivity(), activityCounts.getOrDefault(h.getActivity(), 0) + 1);

            String rollKey = h.getRollNumber().toUpperCase();
            GreenStats.StudentScore current = studentTotals.get(rollKey);
            if (current == null) {
                studentTotals.put(rollKey, new GreenStats.StudentScore(
                    h.getStudentName(), rollKey, h.getPoints(), 1, h.getCo2SavedKg()
                ));
            } else {
                studentTotals.put(rollKey, new GreenStats.StudentScore(
                    current.getStudentName(), rollKey,
                    current.getTotalPoints() + h.getPoints(),
                    current.getHabitCount() + 1,
                    current.getCo2SavedKg() + h.getCo2SavedKg()
                ));
            }
        }

        int studentCount = uniqueStudents.size();
        double avgPoints = studentCount == 0 ? 0.0 : ((double) totalPoints / studentCount);

        // Most popular activity
        String popularActivity = activityCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("None");

        // Leaderboard sorted by totalPoints descending
        List<GreenStats.StudentScore> leaderboard = new ArrayList<>(studentTotals.values());
        leaderboard.sort((a, b) -> Integer.compare(b.getTotalPoints(), a.getTotalPoints()));

        return new GreenStats(
            totalEntries, uniqueStudents.size(), totalCo2, totalPoints,
            Math.round(avgPoints * 100.0) / 100.0,
            popularActivity, catCounts, leaderboard
        );
    }

    // Impact Calculation Multipliers
    public static double calculateCo2(String category, String activity, double quantity) {
        if (quantity <= 0) return 0.0;
        double factor = 0.2; // default
        if (activity != null) {
            String act = activity.toLowerCase();
            if (act.contains("bicycle") || act.contains("cycling") || act.contains("walk")) {
                factor = 0.21; // 0.21 kg CO2 saved per km avoided by car
            } else if (act.contains("water bottle") || act.contains("refill")) {
                factor = 0.08; // 0.08 kg CO2 per 500ml plastic bottle avoided
            } else if (act.contains("stair")) {
                factor = 0.05; // 0.05 kg CO2 saved per floor elevator ride avoided
            } else if (act.contains("plant-based") || act.contains("meal") || act.contains("meatless")) {
                factor = 0.90; // 0.9 kg CO2 saved per plant-based campus meal
            } else if (act.contains("lights") || act.contains("ac") || act.contains("turn-off")) {
                factor = 0.60; // 0.6 kg CO2 saved per hour
            } else if (act.contains("recycling") || act.contains("e-waste")) {
                factor = 0.40; // 0.4 kg CO2 per kg recycled
            }
        }
        return Math.round(quantity * factor * 100.0) / 100.0;
    }

    public static int calculatePoints(String category, String activity, double quantity) {
        if (quantity <= 0) return 0;
        int rate = 10;
        if (activity != null) {
            String act = activity.toLowerCase();
            if (act.contains("bicycle") || act.contains("cycling")) {
                rate = 10; // 10 pts per km
            } else if (act.contains("water bottle")) {
                rate = 10; // 10 pts per refill
            } else if (act.contains("stair")) {
                rate = 5;  // 5 pts per floor
            } else if (act.contains("plant-based")) {
                rate = 25; // 25 pts per meal
            } else if (act.contains("lights") || act.contains("ac")) {
                rate = 20; // 20 pts per hour
            } else if (act.contains("recycling")) {
                rate = 25; // 25 pts per kg
            }
        }
        return (int) Math.round(quantity * rate);
    }
}
