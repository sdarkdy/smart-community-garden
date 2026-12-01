package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class MaintenanceServiceTest {

    private static final String MEMBER_ID = "M994";
    private static final String TOOL_ID = "T994";
    private static final String PLOT_ID = "G994";

    public static void main(String[] args) {

        MemberDAO memberDAO = new MemberDAO();
        ResourceDAO resourceDAO = new ResourceDAO();
        MaintenanceService maintenance = new MaintenanceService();
        LoanService loanService = new LoanService();
        ReservationService reservationService
                = new ReservationService();

        boolean createdMember = false;
        boolean createdTool = false;
        boolean createdPlot = false;

        try {
            System.out.println("=== MAINTENANCE DATABASE TEST ===");

            // Protect existing database data
            if (memberDAO.getMemberById(MEMBER_ID) != null
                    || resourceDAO.getToolById(TOOL_ID) != null
                    || resourceDAO.getPlotById(PLOT_ID) != null) {

                throw new IllegalStateException(
                        "Test IDs already exist. Test stopped.");
            }

            // Create temporary test records
            createdMember = memberDAO.addMember(new Member(
                    MEMBER_ID, "Maintenance Tester",
                    "+971503333333"));

            createdTool = resourceDAO.addTool(new GardeningTool(
                    TOOL_ID, "Test Rake", "Hand Tool"));

            createdPlot = resourceDAO.addPlot(new GardenPlot(
                    PLOT_ID, "Test Plot", 10.0, "Vegetables"));

            check(createdMember && createdTool && createdPlot,
                    "Test records created");

            LocalDate today = LocalDate.now();

            // TEST 1: Report tool maintenance
            int toolMaintenanceId
                    = maintenance.reportMaintenance(
                            "Tool", TOOL_ID, "Broken handle");

            check(toolMaintenanceId > 0,
                    "Tool maintenance reported");

            check(resourceDAO.getToolById(TOOL_ID)
                    .isUnderMaintenance(),
                    "Tool marked under maintenance");

            // TEST 2: Reject duplicate maintenance
            expectRejection("Duplicate tool maintenance", () -> {
                maintenance.reportMaintenance(
                        "Tool", TOOL_ID, "Another problem");
            });

            // TEST 3: Reject borrowing damaged tool
            expectRejection("Borrow damaged tool", () -> {
                loanService.borrowTool(
                        MEMBER_ID, TOOL_ID,
                        today, today.plusDays(7));
            });

            // TEST 4: Start repairing
            check(maintenance.startRepair(toolMaintenanceId),
                    "Tool repair started");

            check("In Progress".equals(
                    getMaintenanceStatus(toolMaintenanceId)),
                    "Tool maintenance is In Progress");

            // TEST 5: Complete tool repair
            check(maintenance.completeMaintenance(
                    toolMaintenanceId, today),
                    "Tool maintenance completed");

            check(!resourceDAO.getToolById(TOOL_ID)
                    .isUnderMaintenance(),
                    "Tool available after repair");

            // TEST 6: Verify tool can now be borrowed
            int loanId = loanService.borrowTool(
                    MEMBER_ID, TOOL_ID,
                    today, today.plusDays(7));

            check(loanId > 0,
                    "Repaired tool can be borrowed");

            check(loanService.returnTool(loanId, today),
                    "Repaired tool returned");

            // TEST 7: Report garden plot maintenance
            int plotMaintenanceId
                    = maintenance.reportMaintenance(
                            "Plot", PLOT_ID, "Irrigation problem");

            check(plotMaintenanceId > 0,
                    "Plot maintenance reported");

            check(resourceDAO.getPlotById(PLOT_ID)
                    .isUnderMaintenance(),
                    "Plot marked under maintenance");

            // TEST 8: Reject reservation during maintenance
            expectRejection("Reserve damaged plot", () -> {
                reservationService.createReservation(
                        MEMBER_ID, PLOT_ID,
                        today.plusDays(1),
                        today.plusDays(5));
            });

            // TEST 9: Complete garden plot maintenance
            check(maintenance.startRepair(plotMaintenanceId),
                    "Plot repair started");

            check(maintenance.completeMaintenance(
                    plotMaintenanceId, today),
                    "Plot maintenance completed");

            check(!resourceDAO.getPlotById(PLOT_ID)
                    .isUnderMaintenance(),
                    "Plot available after repair");

            // TEST 10: Verify plot can be reserved again
            int reservationId
                    = reservationService.createReservation(
                            MEMBER_ID, PLOT_ID,
                            today.plusDays(1),
                            today.plusDays(5));

            check(reservationId > 0,
                    "Repaired plot can be reserved");

            // TEST 11: Verify maintenance records
            check(countMaintenanceRecords() == 2,
                    "Exactly two maintenance records saved");

            System.out.println(
                    "\n=== ALL MAINTENANCE TESTS PASSED ===");

        } catch (SQLException | RuntimeException e) {
            System.out.println("TEST FAILED: " + e.getMessage());

        } finally {
            // Clean only records created by this test
            try (Connection conn
                    = DatabaseConnection.getConnection()) {

                if (createdPlot) {
                    deleteById(conn, "reservations",
                            "plot_id", PLOT_ID);
                }

                if (createdTool) {
                    deleteById(conn, "loans",
                            "tool_id", TOOL_ID);
                }

                if (createdPlot) {
                    deleteMaintenance(conn, "Plot", PLOT_ID);
                    resourceDAO.deletePlot(PLOT_ID);
                }

                if (createdTool) {
                    deleteMaintenance(conn, "Tool", TOOL_ID);
                    resourceDAO.deleteTool(TOOL_ID);
                }

                if (createdMember) {
                    memberDAO.deleteMember(MEMBER_ID);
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

    private static String getMaintenanceStatus(int id)
            throws SQLException {

        String sql = """
                SELECT status FROM maintenance
                WHERE maintenance_id = ?
                """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException(
                            "Maintenance record not found.");
                }
                return rs.getString("status");
            }
        }
    }

    private static int countMaintenanceRecords()
            throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM maintenance
                WHERE (resource_type = 'Tool'
                       AND resource_id = ?)
                   OR (resource_type = 'Plot'
                       AND resource_id = ?)
                """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, TOOL_ID);
            ps.setString(2, PLOT_ID);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void deleteById(
            Connection conn, String table,
            String column, String id) throws SQLException {

        String sql = "DELETE FROM " + table
                + " WHERE " + column + " = ?";

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    private static void deleteMaintenance(
            Connection conn, String type, String id)
            throws SQLException {

        String sql = """
                DELETE FROM maintenance
                WHERE resource_type = ?
                  AND resource_id = ?
                """;

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setString(2, id);
            ps.executeUpdate();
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
