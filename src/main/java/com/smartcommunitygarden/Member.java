package com.smartcommunitygarden;

public class Member {

    private final String memberId;
    private String fullName;
    private String phoneNumber;
    private boolean active;

    // Constructor
    public Member(String memberId, String fullName,
            String phoneNumber) {

        if (!GardenUtils.isValidMemberId(memberId)) {
            throw new IllegalArgumentException(
                    "Invalid member ID. Use M001 format.");
        }

        this.memberId = memberId;
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
        this.active = true;
    }

    // Getters
    public String getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isActive() {
        return active;
    }

    // Setters
    public void setFullName(String fullName) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Member name cannot be empty.");
        }

        this.fullName = fullName.trim();
    }

    public void setPhoneNumber(String phoneNumber) {

        if (phoneNumber == null
                || !phoneNumber.matches("\\+?[0-9]{7,15}")) {

            throw new IllegalArgumentException(
                    "Invalid phone number.");
        }

        this.phoneNumber = phoneNumber;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Display member details
    public void displayInfo() {

        System.out.println("Member ID: " + memberId);
        System.out.println("Name: " + fullName);
        System.out.println("Phone: " + phoneNumber);
        System.out.println("Active: " + active);
    }
}
