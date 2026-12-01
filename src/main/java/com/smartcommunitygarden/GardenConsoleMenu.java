package com.smartcommunitygarden;

import java.util.ArrayList;
import java.util.Scanner;

public class GardenConsoleMenu {

    // Store registered members in an ArrayList
    private static final ArrayList<Member> members
            = new ArrayList<>();

    // Store resources using the abstract parent class
    private static final ArrayList<GardenResource> resources
            = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Create sample garden resources
        resources.add(new GardenPlot(
                "G001", "Vegetable Garden", 12.0, "Vegetables"));

        resources.add(new GardeningTool(
                "T001", "Garden Shovel", "Hand Tool"));

        int choice = 0;

        // Repeat the menu until the user exits
        while (choice != 5) {

            System.out.println("\n================================");
            System.out.println(" SMART COMMUNITY GARDEN");
            System.out.println("================================");
            System.out.println("1. Register Member");
            System.out.println("2. View Members");
            System.out.println("3. View Garden Resources");
            System.out.println("4. Calculate Water Usage");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            // Validate numeric menu input
            String input = scanner.nextLine();

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Enter a number from 1 to 5.");
                continue;
            }

            switch (choice) {

                case 1:
                    registerMember(scanner);
                    break;

                case 2:
                    viewMembers();
                    break;

                case 3:
                    viewResources();
                    break;

                case 4:
                    calculateWater(scanner);
                    break;

                case 5:
                    System.out.println(
                            "Thank you for using Smart Community Garden!");
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Select 1 to 5.");
            }
        }

        scanner.close();
    }

    // REGISTER A MEMBER WITH INPUT VALIDATION
    private static void registerMember(Scanner scanner) {

        System.out.println("\n=== REGISTER MEMBER ===");

        System.out.print("Member ID (M001): ");
        String id = scanner.nextLine().trim();

        System.out.print("Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Phone Number: ");
        String phone = scanner.nextLine().trim();

        // Prevent duplicate IDs in this console session
        for (Member existing : members) {

            if (existing.getMemberId().equals(id)) {
                System.out.println(
                        "Member ID already registered.");
                return;
            }
        }

        try {
            // Constructor validates member information
            Member member = new Member(id, name, phone);

            members.add(member);

            System.out.println(
                    "Member registered successfully!");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Validation error: " + e.getMessage());
        }
    }

    // DISPLAY REGISTERED MEMBERS
    private static void viewMembers() {

        System.out.println("\n=== REGISTERED MEMBERS ===");

        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }

        for (Member member : members) {
            member.displayInfo();
            System.out.println("--------------------");
        }
    }

    // DEMONSTRATE RUNTIME POLYMORPHISM
    private static void viewResources() {

        System.out.println("\n=== GARDEN RESOURCES ===");

        // Different child objects accessed through
        // the GardenResource parent reference
        for (GardenResource resource : resources) {

            resource.displayInfo();

            System.out.println("--------------------");
        }
    }

    // DEMONSTRATE STATIC METHODS AND OVERLOADING
    private static void calculateWater(Scanner scanner) {

        System.out.println("\n=== WATER USAGE ===");

        System.out.print("Enter water usage in litres: ");

        try {
            double litres
                    = Double.parseDouble(scanner.nextLine());

            // Calls overloaded method accepting double
            double result
                    = GardenUtils.calculateWaterUsage(litres);

            System.out.println(
                    "Water usage: " + result + " L");

            // Calls overloaded method accepting double[]
            double[] sampleUsage = {20.0, 15.0, 25.0};

            double total
                    = GardenUtils.calculateWaterUsage(sampleUsage);

            System.out.println(
                    "Sample total for 3 days: " + total + " L");

        } catch (NumberFormatException e) {

            System.out.println(
                    "Please enter a valid number.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Validation error: " + e.getMessage());
        }
    }
}
