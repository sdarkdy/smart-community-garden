package com.smartcommunitygarden;

// =====================================================
// WATERING CAN - NEW EQUIPMENT TYPE
// =====================================================
// Demonstrates extensibility through inheritance.
// WateringCan inherits borrowing, returning,
// availability, and usage tracking from GardeningTool.
public class WateringCan extends GardeningTool {

    // ENCAPSULATION
    private double capacityLitres;

    // CONSTRUCTOR
    public WateringCan(
            String resourceId,
            String name,
            double capacityLitres) {

        // Reuse the existing GardeningTool constructor
        super(resourceId, name, "Watering Can");

        setCapacityLitres(capacityLitres);
    }

    // GETTER
    public double getCapacityLitres() {
        return capacityLitres;
    }

    // SETTER WITH VALIDATION
    public void setCapacityLitres(double capacityLitres) {

        if (!Double.isFinite(capacityLitres)
                || capacityLitres <= 0) {

            throw new IllegalArgumentException(
                    "Capacity must be a positive number.");
        }

        this.capacityLitres = capacityLitres;
    }

    // METHOD OVERRIDING
    @Override
    public void displayInfo() {

        // Reuse the parent class implementation
        super.displayInfo();

        // Add information specific to WateringCan
        System.out.println(
                "Capacity: " + capacityLitres + " L");
    }
}
