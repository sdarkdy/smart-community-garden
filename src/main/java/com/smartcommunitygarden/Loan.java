package com.smartcommunitygarden;

import java.time.LocalDate;

public class Loan {

    private final int loanId;
    private final String memberId;
    private final String toolId;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private String status;

    public Loan(int loanId, String memberId, String toolId,
            LocalDate loanDate, LocalDate dueDate) {

        if (loanId < 0) {
            throw new IllegalArgumentException(
                    "Loan ID cannot be negative.");
        }

        if (!GardenUtils.isValidMemberId(memberId)) {
            throw new IllegalArgumentException(
                    "Invalid member ID.");
        }

        if (toolId == null || !toolId.matches("T[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid tool ID.");
        }

        if (loanDate == null || dueDate == null
                || dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException(
                    "Invalid loan dates.");
        }

        this.loanId = loanId;
        this.memberId = memberId;
        this.toolId = toolId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.status = "Active";
    }

    public int getLoanId() {
        return loanId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getToolId() {
        return toolId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isOverdue(LocalDate currentDate) {
        if (currentDate == null) {
            throw new IllegalArgumentException(
                    "Current date cannot be null.");
        }

        return status.equals("Active")
                && currentDate.isAfter(dueDate);
    }

    public void markReturned(LocalDate date) {

        if (!status.equals("Active")) {
            throw new IllegalStateException(
                    "Loan has already been returned.");
        }

        if (date == null || date.isBefore(loanDate)) {
            throw new IllegalArgumentException(
                    "Invalid return date.");
        }

        this.returnDate = date;
        this.status = "Returned";
    }

    public void displayInfo() {
        System.out.println("Loan ID: " + loanId);
        System.out.println("Member: " + memberId);
        System.out.println("Tool: " + toolId);
        System.out.println("Loan Date: " + loanDate);
        System.out.println("Due Date: " + dueDate);
        System.out.println("Return Date: " + returnDate);
        System.out.println("Status: " + status);
    }
}
