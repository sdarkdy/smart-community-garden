package com.smartcommunitygarden;

import java.time.LocalDate;

public class Reservation {

    private final int reservationId;
    private final String memberId;
    private final String plotId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String status;

    public Reservation(int reservationId, String memberId,
            String plotId, LocalDate startDate,
            LocalDate endDate, String status) {

        if (reservationId < 0) {
            throw new IllegalArgumentException(
                    "Reservation ID cannot be negative.");
        }

        if (!GardenUtils.isValidMemberId(memberId)) {
            throw new IllegalArgumentException(
                    "Invalid member ID.");
        }

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Invalid reservation dates.");
        }

        if (!"Active".equals(status)
                && !"Cancelled".equals(status)
                && !"Completed".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid reservation status.");
        }

        this.reservationId = reservationId;
        this.memberId = memberId;
        this.plotId = plotId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getPlotId() {
        return plotId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getStatus() {
        return status;
    }

    public void displayInfo() {
        System.out.println("Reservation ID: " + reservationId);
        System.out.println("Member: " + memberId);
        System.out.println("Plot: " + plotId);
        System.out.println("Start: " + startDate);
        System.out.println("End: " + endDate);
        System.out.println("Status: " + status);
    }
}
