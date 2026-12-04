package com.coursework1786.bmi.validation;

public final class BmiValidator {

    private BmiValidator() {
    }


    public static String validateWeight(double value, double min, double max) {
        if (value <= 0.0) {
            return "Weight must be greater than 0.";
        }
        if (value < min || value > max) {
            return String.format("Weight must be between %.1f and %.1f.", min, max);
        }
        return "";
    }


    public static String validateHeight(double value, double min, double max) {
        if (value <= 0.0) {
            return "Height must be greater than 0.";
        }
        if (value < min || value > max) {
            return String.format("Height must be between %.1f and %.1f.", min, max);
        }
        return "";
    }


    public static String validateAll(double weight, double height,
                                     double weightMin, double weightMax,
                                     double heightMin, double heightMax) {
        StringBuilder errors = new StringBuilder();
        String w = validateWeight(weight, weightMin, weightMax);
        if (!w.isEmpty()) {
            errors.append(w).append("\n");
        }
        String h = validateHeight(height, heightMin, heightMax);
        if (!h.isEmpty()) {
            errors.append(h).append("\n");
        }
        return errors.toString().trim();
    }
}
