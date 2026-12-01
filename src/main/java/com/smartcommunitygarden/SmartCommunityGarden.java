package com.smartcommunitygarden;

import java.time.LocalDate;
import java.util.ArrayList;

public class SmartCommunityGarden {

    public static void main(String[] args) {

        System.out.println("=== SMART COMMUNITY GARDEN ===");

        // 1. Create garden resources
        GardenPlot plot = new GardenPlot(
                "G001", "Vegetable Garden", 12.0, "Vegetables");

        GardeningTool tool = new GardeningTool(
                "T001", "Garden Shovel", "Hand Tool");

        // 2. Runtime polymorphism with ArrayList
        ArrayList<GardenResource> resources = new ArrayList<>();
        resources.add(plot);
        resources.add(tool);

        System.out.println("\n=== RESOURCE INFORMATION ===");

        for (GardenResource resource : resources) {
            resource.displayInfo();
            System.out.println("--------------------");
        }

        // 3. Reservation testing
        System.out.println("\n=== RESERVATION TEST ===");

        plot.reserve(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 15));

        System.out.println("Plot reserved successfully.");

        boolean overlapAllowed = plot.canReserve(
                LocalDate.of(2026, 12, 5),
                LocalDate.of(2026, 12, 10));

        System.out.println(
                "Overlapping booking allowed? " + overlapAllowed);

        // 4. Tool borrowing and returning
        System.out.println("\n=== TOOL BORROWING TEST ===");

        tool.borrowTool();
        System.out.println("Tool borrowed: " + tool.isBorrowed());

        tool.returnTool();
        System.out.println("Tool returned successfully.");
        System.out.println("Usage count: " + tool.getUsageCount());

        // 5. Maintenance restriction
        System.out.println("\n=== MAINTENANCE TEST ===");

        tool.setUnderMaintenance(true);

        System.out.println(
                "Tool available during maintenance? "
                + tool.isAvailable());

        // 6. Member registration and updates
        System.out.println("\n=== MEMBER TEST ===");

        Member member = new Member(
                "M001", "Ahmed Ali", "+971501234567");

        member.displayInfo();

        member.setFullName("Ahmed Mohammed Ali");
        member.setActive(false);

        System.out.println("\nAfter updating member:");
        member.displayInfo();

        // 7. Member validation
        System.out.println("\n=== MEMBER VALIDATION TEST ===");

        try {
            new Member("M002", "", "123");
            System.out.println("ERROR: Invalid member accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + e.getMessage());
        }

        try {
            member.setPhoneNumber("ABC123");
            System.out.println("ERROR: Invalid phone accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + e.getMessage());
        }

        // 8. Static method and ID validation
        System.out.println("\n=== ID VALIDATION TEST ===");

        String[] resourceIds = {"G001", "T001", "GABC", "X999"};

        for (String id : resourceIds) {
            System.out.println(id + " valid? "
                    + GardenUtils.isValidResourceId(id));
        }

        System.out.println("M001 valid? "
                + GardenUtils.isValidMemberId("M001"));

        System.out.println("ABC valid member ID? "
                + GardenUtils.isValidMemberId("ABC"));

        // 9. Method overloading and array processing
        System.out.println("\n=== WATER USAGE TEST ===");

        double singleUsage
                = GardenUtils.calculateWaterUsage(25.0);

        double[] dailyUsage = {20.0, 15.0, 25.0};

        double totalUsage
                = GardenUtils.calculateWaterUsage(dailyUsage);

        double percentage
                = GardenUtils.calculateUsagePercentage(
                        totalUsage, 100.0);

        System.out.println("Single usage: "
                + singleUsage + " L");

        System.out.println("Total usage: "
                + totalUsage + " L");

        System.out.println("Target utilization: "
                + percentage + "%");

        // 10. Invalid water usage test
        System.out.println("\n=== WATER VALIDATION TEST ===");

        try {
            GardenUtils.calculateWaterUsage(-10.0);
            System.out.println("ERROR: Negative usage accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + e.getMessage());
        }

        System.out.println("\n=== CONSTRUCTOR ID VALIDATION TEST ===");

        try {
            new Member("ABC", "Ahmed Ali", "+971501234567");
            System.out.println("FAIL: Invalid member ID accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + e.getMessage());
        }

        try {
            new GardenPlot("X999", "Invalid Plot", 12.0, "Herbs");
            System.out.println("FAIL: Invalid plot ID accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + e.getMessage());
        }

        System.out.println("\n=== ALL CONSOLE TESTS COMPLETED ===");
    }
}
