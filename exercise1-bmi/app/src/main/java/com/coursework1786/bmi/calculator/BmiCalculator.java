package com.coursework1786.bmi.calculator;

import com.coursework1786.bmi.model.BmiMeasurement;

public final class BmiCalculator {

    private BmiCalculator() {

    }


    public static double calculateBmi(BmiMeasurement measurement) {
        double weight = measurement.getWeightInKg();
        double height = measurement.getHeightInCm();

        double heightInMeter = height / 100.0;

        
        return weight / (heightInMeter * heightInMeter);
    }


    public static String getCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight (Thin)";
        }
        if (bmi < 25.0) {
            return "Normal (Average)";
        }
        if (bmi < 30.0) {
            return "Overweight (Above normal)";
        }
        return "Obese";
    }


    public static String getCategoryCode(double bmi) {
        if (bmi < 18.5) {
            return "underweight";
        }
        if (bmi < 25.0) {
            return "normal";
        }
        if (bmi < 30.0) {
            return "overweight";
        }
        return "obese";
    }
}
