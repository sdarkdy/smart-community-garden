package com.smartcommunitygarden;

import java.sql.SQLException;

public class MemberDAOTest {

    public static void main(String[] args) {

        MemberDAO dao = new MemberDAO();

        String testId = "M999";

        try {
            System.out.println("=== MYSQL CRUD TEST ===");

            // CREATE
            Member member = new Member(
                    testId, "Test Member", "+971501234567");

            if (dao.getMemberById(testId) != null) {
                System.out.println(
                        "Test ID already exists. Stop to avoid changing existing data.");
                return;
            }

            System.out.println("CREATE: " + dao.addMember(member));

            // READ
            Member savedMember = dao.getMemberById(testId);

            if (savedMember == null) {
                throw new IllegalStateException(
                        "Member was not saved.");
            }

            System.out.println("READ: " + savedMember.getFullName());

            // UPDATE
            savedMember.setFullName("Updated Test Member");

            System.out.println(
                    "UPDATE: " + dao.updateMember(savedMember));

            Member updatedMember = dao.getMemberById(testId);

            System.out.println(
                    "UPDATED NAME: " + updatedMember.getFullName());

            // DELETE
            System.out.println("DELETE: " + dao.deleteMember(testId));

            // VERIFY DELETION
            System.out.println(
                    "MEMBER REMOVED: "
                    + (dao.getMemberById(testId) == null));

            System.out.println("=== CRUD TEST COMPLETED ===");

        } catch (SQLException | IllegalStateException e) {
            System.out.println("TEST FAILED: " + e.getMessage());
        }
    }
}
