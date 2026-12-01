package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReservationServiceTest {

    private static final String MEMBER_A = "M997";
    private static final String MEMBER_B = "M998";
    private static final String PLOT_ID = "G997";

    public static void main(String[] args) {

        MemberDAO memberDAO = new MemberDAO();
        ResourceDAO resourceDAO = new ResourceDAO();
        ReservationService service = new ReservationService();

        boolean createdA = false;
        boolean createdB = false;
        boolean createdPlot = false;

        try {
            System.out.println("=== RESERVATION DATABASE TEST ===");

            // Protect existing database records
            if (memberDAO.getMemberById(MEMBER_A) != null
                    || memberDAO.getMemberById(MEMBER_B) != null
                    || resourceDAO.getPlotById(PLOT_ID) != null) {

                throw new IllegalStateException(
                        "Test IDs already exist. No changes made.");
            }

            // Create temporary test records
            createdA = memberDAO.addMember(new Member(
                    MEMBER_A, "Test Ahmed", "+971501111111"));

            createdB = memberDAO.addMember(new Member(
                    MEMBER_B, "Test Sara", "+971502222222"));

            createdPlot = resourceDAO.addPlot(new GardenPlot(
                    PLOT_ID, "Test Garden", 12.0, "Vegetables"));

            check(createdA && createdB && createdPlot,
                    "Test data creation");

            // TEST 1: Successful reservation
            int firstId = service.createReservation(
                    MEMBER_A, PLOT_ID,
                    LocalDate.of(2026, 12, 1),
                    LocalDate.of(2026, 12, 15));

            check(firstId > 0, "Valid reservation");

            // TEST 2: Overlapping reservation
            expectRejection("Overlapping reservation", () -> {
                service.createReservation(
                        MEMBER_B, PLOT_ID,
                        LocalDate.of(2026, 12, 5),
                        LocalDate.of(2026, 12, 10));
            });

            // TEST 3: Non-overlapping reservation
            int secondId = service.createReservation(
                    MEMBER_B, PLOT_ID,
                    LocalDate.of(2026, 12, 16),
                    LocalDate.of(2026, 12, 20));

            check(secondId > 0, "Non-overlapping reservation");

            // TEST 4: Inactive member
            Member sara = memberDAO.getMemberById(MEMBER_B);
            sara.setActive(false);
            check(memberDAO.updateMember(sara),
                    "Deactivate test member");

            expectRejection("Inactive member", () -> {
                service.createReservation(
                        MEMBER_B, PLOT_ID,
                        LocalDate.of(2026, 12, 21),
                        LocalDate.of(2026, 12, 25));
            });

            // TEST 5: Maintenance restriction
            GardenPlot plot = resourceDAO.getPlotById(PLOT_ID);
            plot.setUnderMaintenance(true);
            check(resourceDAO.updatePlot(plot),
                    "Activate maintenance restriction");

            expectRejection("Plot under maintenance", () -> {
                service.createReservation(
                        MEMBER_A, PLOT_ID,
                        LocalDate.of(2026, 12, 26),
                        LocalDate.of(2026, 12, 30));
            });

            // TEST 6: Verify rejected requests saved nothing
            check(countReservations() == 2,
                    "Database contains exactly 2 reservations");

            System.out.println(
                    "\n=== ALL RESERVATION TESTS PASSED ===");

        } catch (SQLException | RuntimeException e) {
            System.out.println("TEST FAILED: " + e.getMessage());

        } finally {
            // Remove only temporary data created by this test
            try (Connection conn
                    = DatabaseConnection.getConnection()) {

                if (createdPlot) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM reservations WHERE plot_id = ?")) {

                        ps.setString(1, PLOT_ID);
                        ps.executeUpdate();
                    }

                    resourceDAO.deletePlot(PLOT_ID);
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
                        "Inspect temporary test records in MySQL.");
            }
        }
    }

    private static int countReservations() throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM reservations
                WHERE plot_id = ?
                """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, PLOT_ID);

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
            System.out.println("PASS: " + description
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
