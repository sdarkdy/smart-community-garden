
package com.smartcommunitygarden;

public final class GardenUtils {

    // Prevent creating objects from this utility class
    private GardenUtils() {
    }

    // Static method: validate resource IDs
    public static boolean isValidResourceId(String id) {

        if (id == null) {
            return false;
        }

        return id.matches("[GT][0-9]{3}");
    }

    // Static method: validate member IDs
    public static boolean isValidMemberId(String id) {

        if (id == null) {
            return false;
        }

        return id.matches("M[0-9]{3}");
    }

    // Method overloading: calculate water usage
    public static double calculateWaterUsage(double litres) {

        if (!Double.isFinite(litres) || litres < 0) {
            throw new IllegalArgumentException(
                    "Water usage cannot be negative or invalid.");
        }

        return litres;
    }

    // Overloaded method: calculate total water usage
    public static double calculateWaterUsage(double[] dailyUsage) {

        if (dailyUsage == null || dailyUsage.length == 0) {
            throw new IllegalArgumentException(
                    "Water usage array cannot be empty.");
        }

        double total = 0;

        for (double usage : dailyUsage) {
            total += calculateWaterUsage(usage);
        }

        return total;
    }

    // Calculate water consumption percentage
    public static double calculateUsagePercentage(
            double actualUsage, double targetUsage) {

        if (!Double.isFinite(actualUsage) || actualUsage < 0
                || !Double.isFinite(targetUsage) || targetUsage <= 0) {

            throw new IllegalArgumentException(
                    "Invalid water usage or target.");
        }

        return (actualUsage / targetUsage) * 100;
    }
}
