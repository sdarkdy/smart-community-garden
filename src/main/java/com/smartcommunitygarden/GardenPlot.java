package com.smartcommunitygarden;

import java.time.LocalDate;

public class GardenPlot extends GardenResource implements Reservable {

    private double size;
    private String cropType;
    private LocalDate reservationStart;
    private LocalDate reservationEnd;

    // Constructor
    public GardenPlot(String resourceId, String name,
            double size, String cropType) {

        super(resourceId, name);
        setSize(size);
        setCropType(cropType);
    }

    // Getters
    public double getSize() {
        return size;
    }

    public String getCropType() {
        return cropType;
    }

    // Setters with validation
    public void setSize(double size) {
        if (!Double.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException(
                    "Plot size must be a positive number.");
        }
        this.size = size;
    }

    public void setCropType(String cropType) {
        if (cropType == null || cropType.isBlank()) {
            throw new IllegalArgumentException(
                    "Crop type cannot be empty.");
        }
        this.cropType = cropType.trim();
    }

    // Check current availability
    @Override
    public boolean isAvailable() {
        return !isUnderMaintenance()
                && reservationStart == null;
    }

    // Check whether requested dates are available
    @Override
    public boolean canReserve(LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)) {
            return false;
        }

        if (isUnderMaintenance()) {
            return false;
        }

        if (reservationStart == null) {
            return true;
        }

        // No overlap when the new booking is entirely
        // before or after the existing reservation
        return endDate.isBefore(reservationStart)
                || startDate.isAfter(reservationEnd);
    }

    // Reserve the garden plot
    @Override
    public void reserve(LocalDate startDate, LocalDate endDate) {

        if (!canReserve(startDate, endDate)) {
            throw new IllegalStateException(
                    "Garden plot is unavailable for these dates.");
        }

        reservationStart = startDate;
        reservationEnd = endDate;
    }

    // Cancel the reservation
    @Override
    public void cancelReservation() {
        reservationStart = null;
        reservationEnd = null;
    }

    // Display plot information
    @Override
    public void displayInfo() {
        super.displayInfo();

        System.out.println("Size: " + size + " m2");
        System.out.println("Crop Type: " + cropType);
        System.out.println("Available: " + isAvailable());
    }
}
