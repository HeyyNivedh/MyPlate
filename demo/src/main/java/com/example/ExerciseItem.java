package com.example;

/**
 * Represents a pre-defined exercise item with an estimated calorie burn rate.
 * This is used to populate the exercise dropdown menu.
 */
public class ExerciseItem {
    private final String exerciseName;
    private final double caloriesPerMinute;

    public ExerciseItem(String exerciseName, double caloriesPerMinute) {
        this.exerciseName = exerciseName;
        this.caloriesPerMinute = caloriesPerMinute;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public double getCaloriesPerMinute() {
        return caloriesPerMinute;
    }

    @Override
    public String toString() {
        // This is what will be displayed in the JComboBox
        return exerciseName;
    }
}
