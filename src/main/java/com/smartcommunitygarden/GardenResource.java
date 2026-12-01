package com.smartcommunitygarden;

public abstract class GardenResource {

    private final String resourceId;
    private String name;
    private boolean underMaintenance;

    // Constructor
    public GardenResource(String resourceId, String name) {

        if (!GardenUtils.isValidResourceId(resourceId)) {
            throw new IllegalArgumentException(
                    "Invalid resource ID. Use G001 or T001 format.");
        }

        this.resourceId = resourceId;
        setName(name);
        this.underMaintenance = false;
    }

    // Getters
    public String getResourceId() {
        return resourceId;
    }

    public String getName() {
        return name;
    }

    public boolean isUnderMaintenance() {
        return underMaintenance;
    }

    // Setters
    public void setName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Resource name cannot be empty.");
        }

        this.name = name.trim();
    }

    public void setUnderMaintenance(boolean underMaintenance) {
        this.underMaintenance = underMaintenance;
    }

    // Abstract method
    public abstract boolean isAvailable();

    // Display resource information
    public void displayInfo() {
        System.out.println("Resource ID: " + resourceId);
        System.out.println("Name: " + name);
        System.out.println("Under Maintenance: " + underMaintenance);
    }
}
