package com.smartcommunitygarden;

public class GardeningTool extends GardenResource {

    private String toolType;
    private boolean borrowed;
    private int usageCount;

    // Constructor for new tools
    public GardeningTool(String resourceId, String name,
            String toolType) {
        this(resourceId, name, toolType, false, 0, false);
    }

    // Constructor for loading existing tools from MySQL
    public GardeningTool(String resourceId, String name,
            String toolType, boolean borrowed,
            int usageCount, boolean underMaintenance) {

        super(resourceId, name);

        if (!resourceId.matches("T[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Tool ID must use T001 format.");
        }

        setToolType(toolType);

        if (usageCount < 0) {
            throw new IllegalArgumentException(
                    "Usage count cannot be negative.");
        }

        this.borrowed = borrowed;
        this.usageCount = usageCount;
        setUnderMaintenance(underMaintenance);
    }

    public String getToolType() {
        return toolType;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setToolType(String toolType) {

        if (toolType == null || toolType.isBlank()) {
            throw new IllegalArgumentException(
                    "Tool type cannot be empty.");
        }

        this.toolType = toolType.trim();
    }

    @Override
    public boolean isAvailable() {
        return !borrowed && !isUnderMaintenance();
    }

    public void borrowTool() {

        if (!isAvailable()) {
            throw new IllegalStateException(
                    "Tool is unavailable for borrowing.");
        }

        borrowed = true;
        usageCount++;
    }

    public void returnTool() {

        if (!borrowed) {
            throw new IllegalStateException(
                    "Tool has not been borrowed.");
        }

        borrowed = false;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println("Tool Type: " + toolType);
        System.out.println("Borrowed: " + borrowed);
        System.out.println("Usage Count: " + usageCount);
        System.out.println("Available: " + isAvailable());
    }
}
