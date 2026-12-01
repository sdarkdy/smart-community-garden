package com.smartcommunitygarden;

import java.time.LocalDate;

public class WaterUsage {

    private final int usageId;
    private final String plotId;
    private final LocalDate recordDate;
    private final double litres;

    public WaterUsage(int usageId, String plotId,
            LocalDate recordDate, double litres) {

        if (usageId < 0) {
            throw new IllegalArgumentException(
                    "Usage ID cannot be negative.");
        }

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        if (recordDate == null) {
            throw new IllegalArgumentException(
                    "Record date cannot be null.");
        }

        if (!Double.isFinite(litres) || litres < 0) {
            throw new IllegalArgumentException(
                    "Water usage must be a finite, "
                    + "non-negative number.");
        }

        this.usageId = usageId;
        this.plotId = plotId;
        this.recordDate = recordDate;
        this.litres = litres;
    }

    public int getUsageId() {
        return usageId;
    }

    public String getPlotId() {
        return plotId;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public double getLitres() {
        return litres;
    }

    public void displayInfo() {
        System.out.println("Water Usage ID: " + usageId);
        System.out.println("Garden Plot: " + plotId);
        System.out.println("Date: " + recordDate);
        System.out.println("Consumption: " + litres + " L");
    }
}
