package com.smartcommunitygarden;

import java.time.LocalDate;

public class MaintenanceRecord {

    private final int maintenanceId;
    private final String resourceType;
    private final String resourceId;
    private final String issueDescription;
    private final LocalDate reportedDate;

    private LocalDate completionDate;
    private String status;

    public MaintenanceRecord(
            int maintenanceId,
            String resourceType,
            String resourceId,
            String issueDescription,
            LocalDate reportedDate) {

        if (maintenanceId < 0) {
            throw new IllegalArgumentException(
                    "Invalid maintenance ID.");
        }

        if (!"Plot".equals(resourceType)
                && !"Tool".equals(resourceType)) {
            throw new IllegalArgumentException(
                    "Resource type must be Plot or Tool.");
        }

        String expectedPattern = "Plot".equals(resourceType)
                ? "G[0-9]{3}" : "T[0-9]{3}";

        if (resourceId == null
                || !resourceId.matches(expectedPattern)) {
            throw new IllegalArgumentException(
                    "Invalid resource ID for selected type.");
        }

        if (issueDescription == null
                || issueDescription.isBlank()) {
            throw new IllegalArgumentException(
                    "Issue description cannot be empty.");
        }

        if (reportedDate == null) {
            throw new IllegalArgumentException(
                    "Reported date cannot be null.");
        }

        this.maintenanceId = maintenanceId;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.issueDescription = issueDescription.trim();
        this.reportedDate = reportedDate;
        this.status = "Open";
    }

    public int getMaintenanceId() {
        return maintenanceId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public String getStatus() {
        return status;
    }

    public void startRepair() {
        if (!"Open".equals(status)) {
            throw new IllegalStateException(
                    "Only open maintenance can start.");
        }

        status = "In Progress";
    }

    public void completeRepair(LocalDate date) {
        if ("Completed".equals(status)) {
            throw new IllegalStateException(
                    "Maintenance already completed.");
        }

        if (date == null || date.isBefore(reportedDate)) {
            throw new IllegalArgumentException(
                    "Invalid completion date.");
        }

        completionDate = date;
        status = "Completed";
    }

    public void displayInfo() {
        System.out.println("Maintenance ID: " + maintenanceId);
        System.out.println("Resource Type: " + resourceType);
        System.out.println("Resource ID: " + resourceId);
        System.out.println("Issue: " + issueDescription);
        System.out.println("Reported: " + reportedDate);
        System.out.println("Completed: " + completionDate);
        System.out.println("Status: " + status);
    }
}
