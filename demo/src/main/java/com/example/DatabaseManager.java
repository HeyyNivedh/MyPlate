package com.example;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database operations for the fitness tracker, including connections,
 * fetching data, and saving user logs for profiles, meals, exercises, and weight.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/calorie_tracker_db";
    private static final String DB_USER = "root";
    // IMPORTANT: Replace with your actual MySQL root password
    private static final String DB_PASSWORD = "1892";

    public DatabaseManager() {
        // Test the connection on startup
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            if (conn == null) {
                throw new SQLException("Failed to establish a database connection.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database connection error: " + e.getMessage(), e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public UserProfile getUserProfile(String name, String roomNo) {
        String selectSQL = "SELECT * FROM profiles WHERE name = ? AND room_no = ?";
        String insertSQL = "INSERT INTO profiles (name, room_no) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSQL)) {

            selectStmt.setString(1, name);
            selectStmt.setString(2, roomNo);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                // User exists, load profile
                return new UserProfile(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("room_no"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getDouble("weight"),
                        rs.getDouble("height"),
                        rs.getInt("activity_index"),
                        rs.getBoolean("is_profile_set")
                );
            } else {
                // User does not exist, create a new profile
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                    insertStmt.setString(1, name);
                    insertStmt.setString(2, roomNo);
                    insertStmt.executeUpdate();
                    ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int newId = generatedKeys.getInt(1);
                        return new UserProfile(newId, name, roomNo);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void saveUserProfile(UserProfile profile) {
        String sql = "UPDATE profiles SET age = ?, gender = ?, weight = ?, height = ?, activity_index = ?, is_profile_set = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profile.getAge());
            stmt.setString(2, profile.getGender());
            stmt.setDouble(3, profile.getWeight());
            stmt.setDouble(4, profile.getHeight());
            stmt.setInt(5, profile.getActivityIndex());
            stmt.setBoolean(6, profile.isProfileSet());
            stmt.setInt(7, profile.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<MenuItem> getMenuItems(int profileId, String dayOfWeek) {
        List<MenuItem> items = new ArrayList<>();
        // SQL to get general menu items for the day OR custom items for the user
        String sql = "SELECT * FROM menu_items WHERE (day_of_week = ? AND profile_id IS NULL) OR (profile_id = ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dayOfWeek);
            stmt.setInt(2, profileId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                items.add(new MenuItem(
                        rs.getString("food_name"),
                        rs.getDouble("calories"),
                        rs.getDouble("protein")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    public List<ExerciseItem> getDefaultExercises() {
        List<ExerciseItem> exercises = new ArrayList<>();
        String sql = "SELECT * FROM default_exercises ORDER BY exercise_name";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                exercises.add(new ExerciseItem(
                    rs.getString("exercise_name"),
                    rs.getDouble("calories_per_minute")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exercises;
    }

    public void addMenuItem(int profileId, String foodName, double calories, double protein) {
        String sql = "INSERT INTO menu_items (profile_id, food_name, calories, protein, day_of_week) VALUES (?, ?, ?, ?, NULL)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setString(2, foodName);
            stmt.setDouble(3, calories);
            stmt.setDouble(4, protein);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addMealLog(int profileId, LocalDate date, Meal meal) {
        String sql = "INSERT INTO meal_logs (profile_id, log_date, food_name, calories, protein) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setString(3, meal.getFoodName());
            stmt.setDouble(4, meal.getCalories());
            stmt.setDouble(5, meal.getProtein());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Meal> getMealsForDate(int profileId, LocalDate date) {
        List<Meal> meals = new ArrayList<>();
        String sql = "SELECT * FROM meal_logs WHERE profile_id = ? AND log_date = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                meals.add(new Meal(
                        rs.getString("food_name"),
                        rs.getDouble("calories"),
                        rs.getDouble("protein")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return meals;
    }

    public void addExerciseLog(int profileId, LocalDate date, ExerciseLog exercise) {
        String sql = "INSERT INTO exercise_logs (profile_id, log_date, exercise_name, duration_minutes, calories_burned) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setString(3, exercise.getExerciseName());
            stmt.setInt(4, exercise.getDurationMinutes());
            stmt.setDouble(5, exercise.getCaloriesBurned());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ExerciseLog> getExercisesForDate(int profileId, LocalDate date) {
        List<ExerciseLog> exercises = new ArrayList<>();
        String sql = "SELECT * FROM exercise_logs WHERE profile_id = ? AND log_date = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                exercises.add(new ExerciseLog(
                        rs.getString("exercise_name"),
                        rs.getInt("duration_minutes"),
                        rs.getDouble("calories_burned")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exercises;
    }
    
    public void addOrUpdateWeightLog(int profileId, WeightLog log) {
        // This query tries to insert a new log. If a log for that user and date already exists (violating UNIQUE KEY), it updates the existing row instead.
        String sql = "INSERT INTO weight_logs (profile_id, log_date, weight) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE weight = VALUES(weight)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            stmt.setDate(2, Date.valueOf(log.getLogDate()));
            stmt.setDouble(3, log.getWeight());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<WeightLog> getWeightLogs(int profileId) {
        List<WeightLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM weight_logs WHERE profile_id = ? ORDER BY log_date DESC";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profileId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                logs.add(new WeightLog(
                        rs.getDate("log_date").toLocalDate(),
                        rs.getDouble("weight")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }
}

