package com.sportflow.athlete.entity;

public enum WeightCategory {
    LIGHTWEIGHT,
    MIDDLEWEIGHT,
    HEAVYWEIGHT;

    public static WeightCategory fromWeight(double weight) {
        if (weight < 65.0) {
            return LIGHTWEIGHT;
        }
        if (weight <= 85.0) {
            return MIDDLEWEIGHT;
        }
        return HEAVYWEIGHT;
    }
}
