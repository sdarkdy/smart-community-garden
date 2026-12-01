package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class SustainabilityServiceTest {

    private static final String PLOT_ID = "G993";
    private static final String TOOL_ID = "T993";
    private static final String MEMBER_ID = "M993";

    public static void main(String[] args) {

        ResourceDAO resourceDAO = new ResourceDAO();
        MemberDAO memberDAO = new MemberDAO();
        SustainabilityService sustainability
                = new SustainabilityService();
        LoanService loanService = new LoanService();

        boolean createdPlot = false;
        boolean createdTool = false;
        boolean createdMember = false;

        int passed = 0;

        try {
            System.out.println(
                    "=== SUSTAINABILITY DATABASE TEST ===");

            // Protect existing database records
            if (resourceDAO.getPlotById(PLOT_ID) != null
                    || resourceDAO.getToolById(TOOL_ID) != null
                    || memberDAO.getMemberById(MEMBER_ID) != null) {

                throw new IllegalStateException(
                        "Temporary test IDs already exist.");
            }

            double baselineWater
                    = sustainability.getGardenTotalWaterUsage();

            int baselineToolUsage
                    = sustainability.getGardenTotalToolUsage();

            // Create temporary database records
            createdPlot = resourceDAO.addPlot(
                    new GardenPlot(
                            PLOT_ID, "Sustainability Test Plot",
                            10.0, "Vegetables"));

            createdTool = resourceDAO.addTool(
                    new GardeningTool(
                            TOOL_ID, "Test Watering Can",
                            "Watering Tool"));

            createdMember = memberDAO.addMember(
                    new Member(
                            MEMBER_ID, "Sustainability Tester",
                            "+971504444444"));

            check(createdPlot && createdTool && createdMember,
                    "Temporary records created");
            passed++;

            // TEST 1: Record water consumption
            LocalDate day1 = LocalDate.of(2026, 12, 1);
            LocalDate day2 = LocalDate.of(2026, 12, 2);

            int id1 = sustainability.recordWaterUsage(
                    PLOT_ID, day1, 20.0);

            int id2 = sustainability.recordWaterUsage(
                    PLOT_ID, day1, 10.0);

            int id3 = sustainability.recordWaterUsage(
                    PLOT_ID, day2, 30.0);

            check(id1 > 0 && id2 > 0 && id3 > 0,
                    "Three water usage records saved");
            passed++;

            // TEST 2: Retrieve records
            ArrayList<WaterUsage> records
                    = sustainability.getWaterUsageByPlot(PLOT_ID);

            check(records.size() == 3,
                    "All three water records retrieved");
            passed++;

            // TEST 3: Calculate total
            check(closeTo(
                    sustainability.getTotalWaterUsage(PLOT_ID),
                    60.0),
                    "Plot total equals 60 litres");
            passed++;

            // TEST 4: Average across recorded days
            // Day 1 = 30 L, Day 2 = 30 L
            check(closeTo(
                    sustainability.getAverageDailyWaterUsage(PLOT_ID),
                    30.0),
                    "Daily average equals 30 litres");
            passed++;

            // TEST 5: Global water total
            check(closeTo(
                    sustainability.getGardenTotalWaterUsage(),
                    baselineWater + 60.0),
                    "Garden water total increased by 60 litres");
            passed++;

            // TEST 6: Reject negative consumption
            expectValidationFailure(
                    "Negative water consumption", () -> {
                        sustainability.recordWaterUsage(
                                PLOT_ID, day2, -5.0);
                    });
            passed++;

            // TEST 7: Reject NaN
            expectValidationFailure(
                    "Invalid numeric consumption", () -> {
                        sustainability.recordWaterUsage(
                                PLOT_ID, day2, Double.NaN);
                    });
            passed++;

            // TEST 8: Verify invalid records were not saved
            check(
                    sustainability.getWaterUsageByPlot(PLOT_ID)
                            .size() == 3,
                    "Invalid water records not saved");
            passed++;

            // TEST 9: Record equipment reuse
            int loanId1 = loanService.borrowTool(
                    MEMBER_ID, TOOL_ID, day1, day1.plusDays(5));

            check(loanId1 > 0,
                    "First tool loan created");
            passed++;

            check(loanService.returnTool(
                    loanId1, day1.plusDays(2)),
                    "First tool loan returned");
            passed++;

            int loanId2 = loanService.borrowTool(
                    MEMBER_ID, TOOL_ID, day2, day2.plusDays(5));

            check(loanId2 > 0,
                    "Second tool loan created");
            passed++;

            check(loanService.returnTool(
                    loanId2, day2.plusDays(2)),
                    "Second tool loan returned");
            passed++;

            // TEST 10: Check tool usage count
            check(sustainability.getToolUsageCount(TOOL_ID) == 2,
                    "Tool usage count equals 2");
            passed++;

            // TEST 11: Check garden reuse total
            check(sustainability.getGardenTotalToolUsage()
                    == baselineToolUsage + 2,
                    "Garden tool usage increased by 2");
            passed++;

            // TEST 12: Display sustainability report
            sustainability.displaySustainabilityReport();

            System.out.println(
                    "\n=== ALL " + passed + " CHECKS PASSED ===");

        } catch (SQLException | RuntimeException e) {
            System.out.println(
                    "TEST FAILED: " + e.getMessage());

        } finally {

            // Clean temporary records only
            try (Connection conn
                    = DatabaseConnection.getConnection()) {

                if (createdPlot) {
                    deleteRecords(
                            conn, "waterusage", "plot_id", PLOT_ID);
                }

                if (createdTool) {
                    deleteRecords(
                            conn, "loans", "tool_id", TOOL_ID);
                }

                if (createdPlot) {
                    resourceDAO.deletePlot(PLOT_ID);
                }

                if (createdTool) {
                    resourceDAO.deleteTool(TOOL_ID);
                }

                if (createdMember) {
                    memberDAO.deleteMember(MEMBER_ID);
                }

                System.out.println(
                        "Test cleanup completed.");

            } catch (SQLException e) {
                System.out.println(
                        "CLEANUP FAILED: " + e.getMessage());
            }
        }
    }

    private static boolean closeTo(double actual, double expected) {
        return Math.abs(actual - expected) < 0.0001;
    }

    private static void deleteRecords(
            Connection conn, String table,
            String column, String id) throws SQLException {

        // Table and column are fixed by this test code
        String sql = "DELETE FROM " + table
                + " WHERE " + column + " = ?";

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, id);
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

    private static void expectValidationFailure(
            String description, DatabaseAction action)
            throws SQLException {

        try {
            action.execute();

        } catch (IllegalArgumentException e) {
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
