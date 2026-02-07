package com.example;

/**
 * Represents a single exercise entry.
 */
public class ExerciseLog {
    private String exerciseName;
    private int durationMinutes;
    private double caloriesBurned;

    public ExerciseLog(String exerciseName, int durationMinutes, double caloriesBurned) {
        this.exerciseName = exerciseName;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getCaloriesBurned() {
        return caloriesBurned;
    }
}
