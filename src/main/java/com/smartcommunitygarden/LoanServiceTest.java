package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class LoanServiceTest {

    private static final String MEMBER_A = "M995";
    private static final String MEMBER_B = "M996";
    private static final String TOOL_ID = "T995";

    public static void main(String[] args) {

        MemberDAO memberDAO = new MemberDAO();
        ResourceDAO resourceDAO = new ResourceDAO();
        LoanService service = new LoanService();

        boolean createdA = false;
        boolean createdB = false;
        boolean createdTool = false;

        try {
            System.out.println("=== LOAN DATABASE TEST ===");

            // Prevent changes to existing records
            if (memberDAO.getMemberById(MEMBER_A) != null
                    || memberDAO.getMemberById(MEMBER_B) != null
                    || resourceDAO.getToolById(TOOL_ID) != null) {

                throw new IllegalStateException(
                        "Test IDs already exist. No changes made.");
            }

            // Create temporary test data
            createdA = memberDAO.addMember(new Member(
                    MEMBER_A, "Test Ahmed", "+971501111111"));

            createdB = memberDAO.addMember(new Member(
                    MEMBER_B, "Test Sara", "+971502222222"));

            createdTool = resourceDAO.addTool(new GardeningTool(
                    TOOL_ID, "Test Shovel", "Hand Tool"));

            check(createdA && createdB && createdTool,
                    "Test data created");

            LocalDate loanDate = LocalDate.of(2026, 12, 1);
            LocalDate dueDate = LocalDate.of(2026, 12, 10);

            // TEST 1: Successful borrowing
            int loanId = service.borrowTool(
                    MEMBER_A, TOOL_ID, loanDate, dueDate);

            check(loanId > 0, "Valid loan created");

            GardeningTool tool = resourceDAO.getToolById(TOOL_ID);

            check(tool.isBorrowed(),
                    "Tool marked as borrowed");

            check(tool.getUsageCount() == 1,
                    "Usage count increased to 1");

            // TEST 2: Reject duplicate borrowing
            expectRejection("Duplicate borrowing", () -> {
                service.borrowTool(
                        MEMBER_B, TOOL_ID, loanDate, dueDate);
            });

            check(countActiveLoans() == 1,
                    "Exactly one active loan exists");

            // TEST 3: Return the tool
            check(service.returnTool(
                    loanId, LocalDate.of(2026, 12, 5)),
                    "Tool returned successfully");

            tool = resourceDAO.getToolById(TOOL_ID);

            check(!tool.isBorrowed(),
                    "Tool available after return");

            check(countActiveLoans() == 0,
                    "No active loans remain");

            // TEST 4: Inactive member
            Member memberB = memberDAO.getMemberById(MEMBER_B);
            memberB.setActive(false);

            check(memberDAO.updateMember(memberB),
                    "Member deactivated");

            expectRejection("Inactive member", () -> {
                service.borrowTool(
                        MEMBER_B, TOOL_ID, loanDate, dueDate);
            });

            // TEST 5: Tool under maintenance
            tool.setUnderMaintenance(true);

            check(resourceDAO.updateTool(tool),
                    "Tool marked under maintenance");

            expectRejection("Maintenance restriction", () -> {
                service.borrowTool(
                        MEMBER_A, TOOL_ID, loanDate, dueDate);
            });

            // TEST 6: Verify database consistency
            check(countAllLoans() == 1,
                    "Rejected loans created no extra records");

            check(resourceDAO.getToolById(TOOL_ID)
                    .getUsageCount() == 1,
                    "Rejected loans did not increase usage count");

            System.out.println(
                    "\n=== ALL LOAN TESTS PASSED ===");

        } catch (SQLException | RuntimeException e) {
            System.out.println("TEST FAILED: " + e.getMessage());

        } finally {
            // Clean up temporary test records
            try (Connection conn
                    = DatabaseConnection.getConnection()) {

                if (createdTool) {
                    try (PreparedStatement ps
                            = conn.prepareStatement(
                                    "DELETE FROM loans WHERE tool_id = ?")) {

                        ps.setString(1, TOOL_ID);
                        ps.executeUpdate();
                    }

                    resourceDAO.deleteTool(TOOL_ID);
                }

                if (createdA) {
                    memberDAO.deleteMember(MEMBER_A);
                }

                if (createdB) {
                    memberDAO.deleteMember(MEMBER_B);
                }

                System.out.println("Test cleanup completed.");

            } catch (SQLException e) {
                System.out.println(
                        "CLEANUP FAILED: " + e.getMessage());
                System.out.println(
                        "Inspect temporary records in MySQL.");
            }
        }
    }

    private static int countActiveLoans() throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM loans
                WHERE tool_id = ? AND status = 'Active'
                """;

        return countLoans(sql);
    }

    private static int countAllLoans() throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM loans
                WHERE tool_id = ?
                """;

        return countLoans(sql);
    }

    private static int countLoans(String sql) throws SQLException {

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, TOOL_ID);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void check(
            boolean condition, String description) {

        if (!condition) {
            throw new IllegalStateException(
                    "FAILED: " + description);
        }

        System.out.println("PASS: " + description);
    }

    private static void expectRejection(
            String description, DatabaseAction action)
            throws SQLException {

        try {
            action.execute();

        } catch (IllegalStateException e) {
            System.out.println(
                    "PASS: " + description
                    + " rejected - " + e.getMessage());
            return;
        }

        throw new IllegalStateException(
                "FAILED: " + description + " was accepted.");
    }

    @FunctionalInterface
    private interface DatabaseAction {

        void execute() throws SQLException;
    }
}
