package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

public class SustainabilityService {

    // Save one water usage measurement
    public int recordWaterUsage(
            String plotId,
            LocalDate recordDate,
            double litres) throws SQLException {

        new WaterUsage(0, plotId, recordDate, litres);

        String sql = """
            INSERT INTO waterusage
            (plot_id, record_date, litres)
            VALUES (?, ?, ?)
            """;

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Ensure the garden plot really exists
                String plotSql = """
                    SELECT plot_id
                    FROM gardenplots
                    WHERE plot_id = ?
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(plotSql)) {

                    ps.setString(1, plotId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Garden plot does not exist.");
                        }
                    }
                }

                int usageId;

                try (PreparedStatement ps
                        = conn.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, plotId);
                    ps.setDate(2, Date.valueOf(recordDate));
                    ps.setDouble(3, litres);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Water usage was not saved.");
                    }

                    try (ResultSet keys
                            = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Water usage ID not generated.");
                        }

                        usageId = keys.getInt(1);
                    }
                }

                conn.commit();
                return usageId;

            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // Retrieve records for one garden plot
    public ArrayList<WaterUsage> getWaterUsageByPlot(
            String plotId) throws SQLException {

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        ArrayList<WaterUsage> records = new ArrayList<>();

        String sql = """
            SELECT usage_id, plot_id, record_date, litres
            FROM waterusage
            WHERE plot_id = ?
            ORDER BY record_date, usage_id
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plotId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    records.add(new WaterUsage(
                            rs.getInt("usage_id"),
                            rs.getString("plot_id"),
                            rs.getDate("record_date").toLocalDate(),
                            rs.getDouble("litres")
                    ));
                }
            }
        }

        return records;
    }

    // Calculate total water usage for a plot
    public double getTotalWaterUsage(String plotId)
            throws SQLException {

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        String sql = """
            SELECT COALESCE(SUM(litres), 0) AS total
            FROM waterusage
            WHERE plot_id = ?
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plotId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble("total");
            }
        }
    }

    // Average water consumed per recorded day
    public double getAverageDailyWaterUsage(String plotId)
            throws SQLException {

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        String sql = """
            SELECT COALESCE(
                SUM(litres)
                / NULLIF(COUNT(DISTINCT record_date), 0),
                0
            ) AS daily_average
            FROM waterusage
            WHERE plot_id = ?
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plotId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble("daily_average");
            }
        }
    }

    // Total usage for all garden plots
    public double getGardenTotalWaterUsage()
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(litres), 0) AS total
            FROM waterusage
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getDouble("total");
        }
    }

    // Number of completed tool borrowing events
    public int getToolUsageCount(String toolId)
            throws SQLException {

        if (toolId == null
                || !toolId.matches("T[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid tool ID.");
        }

        String sql = """
            SELECT usage_count
            FROM gardeningtools
            WHERE tool_id = ?
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, toolId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalStateException(
                            "Gardening tool does not exist.");
                }

                return rs.getInt("usage_count");
            }
        }
    }

    // Total borrowing events across all tools
    public int getGardenTotalToolUsage()
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(usage_count), 0) AS total
            FROM gardeningtools
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt("total");
        }
    }

    // Display sustainability indicators
    public void displaySustainabilityReport()
            throws SQLException {

        System.out.println(
                "\n=== GARDEN SUSTAINABILITY REPORT ===");

        System.out.printf(
                "Total Water Usage: %.2f L%n",
                getGardenTotalWaterUsage());

        System.out.println(
                "Total Tool Borrowing Events: "
                + getGardenTotalToolUsage());

        System.out.println(
                "====================================");
    }
}
