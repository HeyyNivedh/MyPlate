package com.example;

public class UserProfile {
    private int id;
    private String name;
    private String roomNo;
    private int age;
    private double weight;
    private double height;
    private String gender;
    private int activityIndex;
    private boolean isProfileSet;
    private double dailyCalorieGoal;
    private double dailyProteinGoal;

    // Constructor for creating a new, empty profile for a new user
    public UserProfile(int id, String name, String roomNo) {
        this.id = id;
        this.name = name;
        this.roomNo = roomNo;
        this.isProfileSet = false;
    }

    // Constructor for loading a complete profile from the database
    public UserProfile(int id, String name, String roomNo, int age, String gender, double weight, double height, int activityIndex, boolean isProfileSet) {
        this.id = id;
        this.name = name;
        this.roomNo = roomNo;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.height = height;
        this.activityIndex = activityIndex;
        this.isProfileSet = isProfileSet;
    }

    // --- Getters ---
    public int getId() { return id; }
    public String getName() { return name; }
    public String getRoomNo() { return roomNo; }
    public int getAge() { return age; }
    public double getWeight() { return weight; }
    public double getHeight() { return height; }
    public String getGender() { return gender; }
    public int getActivityIndex() { return activityIndex; }
    public boolean isProfileSet() { return isProfileSet; }
    public double getDailyCalorieGoal() { return dailyCalorieGoal; }
    public double getDailyProteinGoal() { return dailyProteinGoal; }

    // --- Setters ---
    public void setAge(int age) { this.age = age; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setHeight(double height) { this.height = height; }
    public void setGender(String gender) { this.gender = gender; }
    public void setActivityIndex(int activityIndex) { this.activityIndex = activityIndex; }
    public void setProfileSet(boolean profileSet) { isProfileSet = profileSet; }
    public void setDailyCalorieGoal(double dailyCalorieGoal) { this.dailyCalorieGoal = dailyCalorieGoal; }
    public void setDailyProteinGoal(double dailyProteinGoal) { this.dailyProteinGoal = dailyProteinGoal; }
}

