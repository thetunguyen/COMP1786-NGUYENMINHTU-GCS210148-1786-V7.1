package com.coursework1786.bmi;

public enum BmiUnit {
    METRIC("Metric (kg/cm)"),
    IMPERIAL("Imperial (lb/in)");

    private final String displayName;

    BmiUnit(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    public static BmiUnit from(String code) {
        if (code == null) {
            return METRIC;
        }
        for (BmiUnit unit : values()) {
            if (unit.name().equals(code)) {
                return unit;
            }
        }
        return METRIC;
    }
}
