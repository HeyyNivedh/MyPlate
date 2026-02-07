package com.example;

/**
 * This class represents a single food item from the menu, including default
 * menu items and custom foods added by the user.
 */
public class MenuItem {
    private String foodName;
    private double calories;
    private double protein;

    public MenuItem(String foodName, double calories, double protein) {
        this.foodName = foodName;
        this.calories = calories;
        this.protein = protein;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    // This is important for the JComboBox to display the name correctly.
    @Override
    public String toString() {
        return foodName;
    }
}

