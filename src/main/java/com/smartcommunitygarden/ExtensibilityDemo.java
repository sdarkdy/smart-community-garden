package com.smartcommunitygarden;

import java.util.ArrayList;

public class ExtensibilityDemo {

    public static void main(String[] args) {

        System.out.println(
                "=== EXTENSIBILITY DEMONSTRATION ===");

        // Different resource types share one parent.
        ArrayList<GardenResource> resources
                = new ArrayList<>();

        resources.add(new GardenPlot(
                "G001", "Vegetable Garden",
                12.0, "Vegetables"));

        resources.add(new GardeningTool(
                "T001", "Garden Shovel", "Hand Tool"));

        // New equipment type added without modifying
        // GardenResource or GardeningTool.
        WateringCan wateringCan
                = new WateringCan(
                        "T099", "Large Watering Can", 10.0);

        resources.add(wateringCan);

        // RUNTIME POLYMORPHISM
        for (GardenResource resource : resources) {

            resource.displayInfo();

            System.out.println("--------------------");
        }

        // INHERITED BORROWING BEHAVIOR
        System.out.println("=== WATERING CAN LOAN TEST ===");

        wateringCan.borrowTool();

        System.out.println(
                "Borrowed: " + wateringCan.isBorrowed());

        System.out.println(
                "Available: " + wateringCan.isAvailable());

        wateringCan.returnTool();

        System.out.println(
                "Returned. Available: "
                + wateringCan.isAvailable());

        System.out.println(
                "Usage Count: "
                + wateringCan.getUsageCount());

        // CONSTRUCTOR VALIDATION
        System.out.println("=== VALIDATION TEST ===");

        try {

            new WateringCan(
                    "T098", "Invalid Can", -5.0);

            System.out.println(
                    "FAIL: Invalid capacity accepted.");

        } catch (IllegalArgumentException ex) {

            System.out.println(
                    "PASS: " + ex.getMessage());
        }

        System.out.println(
                "=== DEMONSTRATION COMPLETED ===");
    }
}
