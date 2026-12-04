package com.coursework1786.bmi.model;

import com.coursework1786.bmi.BmiUnit;

public class BmiMeasurement {


    private double weightInKg = 0.0;


    private double heightInCm = 0.0;


    private BmiUnit unit = BmiUnit.METRIC;

    public double getWeightInKg() {
        return weightInKg;
    }

    public void setWeightInKg(double weightInKg) {
        this.weightInKg = weightInKg;
    }

    public double getHeightInCm() {
        return heightInCm;
    }

    public void setHeightInCm(double heightInCm) {
        this.heightInCm = heightInCm;
    }

    public BmiUnit getUnit() {
        return unit;
    }

    public void setUnit(BmiUnit unit) {
        this.unit = unit;
    }
}
