package com.example;

import java.time.LocalDate;

/**
 * This class represents a single weight entry for a user on a specific date.
 */
public class WeightLog {
    private LocalDate logDate;
    private double weight;

    public WeightLog(LocalDate logDate, double weight) {
        this.logDate = logDate;
        this.weight = weight;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public double getWeight() {
        return weight;
    }
}

