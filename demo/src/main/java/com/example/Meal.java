package com.example;

public class Meal {
    private String foodName;
    private double calories;
    private double protein;

    public Meal(String foodName, double calories, double protein) {
        this.foodName = foodName;
        this.calories = calories;
        this.protein = protein;
    }

    // --- Getters ---
    public String getFoodName() {
        return foodName;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }
}

