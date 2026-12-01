package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ResourceDAO {

    // ==================== GARDEN PLOTS ====================
    // CREATE
    public boolean addPlot(GardenPlot plot) throws SQLException {

        String sql = """
            INSERT INTO gardenplots
            (plot_id, name, size, crop_type, under_maintenance)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plot.getResourceId());
            ps.setString(2, plot.getName());
            ps.setDouble(3, plot.getSize());
            ps.setString(4, plot.getCropType());
            ps.setBoolean(5, plot.isUnderMaintenance());

            return ps.executeUpdate() == 1;
        }
    }

    // READ - Single plot
    public GardenPlot getPlotById(String plotId)
            throws SQLException {

        String sql = "SELECT * FROM gardenplots WHERE plot_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plotId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapPlot(rs);
                }
            }
        }

        return null;
    }

    // READ - All plots
    public ArrayList<GardenPlot> getAllPlots()
            throws SQLException {

        ArrayList<GardenPlot> plots = new ArrayList<>();

        String sql = "SELECT * FROM gardenplots ORDER BY plot_id";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                plots.add(mapPlot(rs));
            }
        }

        return plots;
    }

    // UPDATE
    public boolean updatePlot(GardenPlot plot)
            throws SQLException {

        String sql = """
            UPDATE gardenplots
            SET name = ?, size = ?, crop_type = ?,
                under_maintenance = ?
            WHERE plot_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plot.getName());
            ps.setDouble(2, plot.getSize());
            ps.setString(3, plot.getCropType());
            ps.setBoolean(4, plot.isUnderMaintenance());
            ps.setString(5, plot.getResourceId());

            return ps.executeUpdate() == 1;
        }
    }

    // DELETE
    public boolean deletePlot(String plotId)
            throws SQLException {

        String sql = "DELETE FROM gardenplots WHERE plot_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plotId);

            return ps.executeUpdate() == 1;
        }
    }

    // Convert SQL result into a GardenPlot object
    private GardenPlot mapPlot(ResultSet rs)
            throws SQLException {

        GardenPlot plot = new GardenPlot(
                rs.getString("plot_id"),
                rs.getString("name"),
                rs.getDouble("size"),
                rs.getString("crop_type")
        );

        plot.setUnderMaintenance(
                rs.getBoolean("under_maintenance"));

        return plot;
    }

    // ==================== GARDENING TOOLS ====================
    // CREATE
    public boolean addTool(GardeningTool tool)
            throws SQLException {

        String sql = """
            INSERT INTO gardeningtools
            (tool_id, name, tool_type, borrowed,
             under_maintenance, usage_count)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tool.getResourceId());
            ps.setString(2, tool.getName());
            ps.setString(3, tool.getToolType());
            ps.setBoolean(4, tool.isBorrowed());
            ps.setBoolean(5, tool.isUnderMaintenance());
            ps.setInt(6, tool.getUsageCount());

            return ps.executeUpdate() == 1;
        }
    }

    // READ - Single tool
    public GardeningTool getToolById(String toolId)
            throws SQLException {

        String sql = "SELECT * FROM gardeningtools WHERE tool_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, toolId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapTool(rs);
                }
            }
        }

        return null;
    }

    // READ - All tools
    public ArrayList<GardeningTool> getAllTools()
            throws SQLException {

        ArrayList<GardeningTool> tools = new ArrayList<>();

        String sql = "SELECT * FROM gardeningtools ORDER BY tool_id";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tools.add(mapTool(rs));
            }
        }

        return tools;
    }

    // UPDATE
    public boolean updateTool(GardeningTool tool)
            throws SQLException {

        String sql = """
            UPDATE gardeningtools
            SET name = ?, tool_type = ?, borrowed = ?,
                under_maintenance = ?, usage_count = ?
            WHERE tool_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tool.getName());
            ps.setString(2, tool.getToolType());
            ps.setBoolean(3, tool.isBorrowed());
            ps.setBoolean(4, tool.isUnderMaintenance());
            ps.setInt(5, tool.getUsageCount());
            ps.setString(6, tool.getResourceId());

            return ps.executeUpdate() == 1;
        }
    }

    // DELETE
    public boolean deleteTool(String toolId)
            throws SQLException {

        String sql = "DELETE FROM gardeningtools WHERE tool_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, toolId);

            return ps.executeUpdate() == 1;
        }
    }

    // Convert SQL result into a GardeningTool object
    private GardeningTool mapTool(ResultSet rs)
            throws SQLException {

        return new GardeningTool(
                rs.getString("tool_id"),
                rs.getString("name"),
                rs.getString("tool_type"),
                rs.getBoolean("borrowed"),
                rs.getInt("usage_count"),
                rs.getBoolean("under_maintenance")
        );
    }
}
