package com.plasticsegregation.utils;

public class InputValidator {

    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter an item name.");
        }
        return name.trim();
    }

    public static double validateWeight(String text) {
        try {
            double weight = Double.parseDouble(text.trim());
            if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0) {
                throw new NumberFormatException();
            }
            return weight;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Please enter a valid weight greater than 0.");
        }
    }
}