package com.sportflow.athlete.entity;

public enum AgeCategory {
    JUNIOR,
    SENIOR,
    VETERAN;

    public static AgeCategory fromAge(int age) {
        if (age < 18) {
            return JUNIOR;
        }
        if (age <= 35) {
            return SENIOR;
        }
        return VETERAN;
    }
}
