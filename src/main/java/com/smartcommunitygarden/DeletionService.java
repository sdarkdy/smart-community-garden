package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeSet;

public class DeletionService {

    // DELETE MEMBER AND ALL RELATED HISTORY
    public boolean deleteMemberWithHistory(String memberId)
            throws SQLException {

        if (!GardenUtils.isValidMemberId(memberId)) {
            throw new IllegalArgumentException(
                    "Invalid member ID.");
        }

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock the member to protect the deletion
                if (!recordExistsAndLock(
                        conn,
                        "SELECT member_id FROM members "
                        + "WHERE member_id = ? FOR UPDATE",
                        memberId)) {

                    conn.rollback();
                    return false;
                }

                // Find tools currently borrowed by this member
                TreeSet<String> activeToolIds = new TreeSet<>();

                String activeLoansSql = """
                    SELECT tool_id
                    FROM loans
                    WHERE member_id = ?
                      AND status = 'Active'
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(activeLoansSql)) {

                    ps.setString(1, memberId);

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            activeToolIds.add(
                                    rs.getString("tool_id"));
                        }
                    }
                }

                // Lock affected tools before changing their status
                String lockToolSql = """
                    SELECT tool_id
                    FROM gardeningtools
                    WHERE tool_id = ?
                    FOR UPDATE
                    """;

                for (String toolId : activeToolIds) {
                    try (PreparedStatement ps
                            = conn.prepareStatement(lockToolSql)) {

                        ps.setString(1, toolId);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException(
                                        "Borrowed tool no longer exists: "
                                        + toolId);
                            }
                        }
                    }
                }

                // Remove member reservation history
                executeDelete(conn,
                        "DELETE FROM reservations "
                        + "WHERE member_id = ?",
                        memberId);

                // Remove member loan history
                executeDelete(conn,
                        "DELETE FROM loans WHERE member_id = ?",
                        memberId);

                // Recalculate borrowed flags for affected tools
                String updateToolSql = """
                    UPDATE gardeningtools
                    SET borrowed = EXISTS (
                        SELECT 1
                        FROM loans
                        WHERE loans.tool_id = gardeningtools.tool_id
                          AND loans.status = 'Active'
                    )
                    WHERE tool_id = ?
                    """;

                for (String toolId : activeToolIds) {

                    try (PreparedStatement ps
                            = conn.prepareStatement(updateToolSql)) {

                        ps.setString(1, toolId);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Failed to release tool: " + toolId);
                        }
                    }
                }

                // Finally delete the member
                int deleted = executeDelete(conn,
                        "DELETE FROM members WHERE member_id = ?",
                        memberId);

                if (deleted != 1) {
                    throw new SQLException(
                            "Member deletion failed.");
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException ex) {
                rollback(conn, ex);
                throw ex;
            }
        }
    }

    // DELETE PLOT AND ALL RELATED HISTORY
    public boolean deletePlotWithHistory(String plotId)
            throws SQLException {

        if (plotId == null
                || !plotId.matches("G[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid garden plot ID.");
        }

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock the plot during deletion
                if (!recordExistsAndLock(
                        conn,
                        "SELECT plot_id FROM gardenplots "
                        + "WHERE plot_id = ? FOR UPDATE",
                        plotId)) {

                    conn.rollback();
                    return false;
                }

                // Remove reservation history
                executeDelete(conn,
                        "DELETE FROM reservations "
                        + "WHERE plot_id = ?",
                        plotId);

                // Remove water usage history
                executeDelete(conn,
                        "DELETE FROM waterusage "
                        + "WHERE plot_id = ?",
                        plotId);

                // Remove maintenance history
                String maintenanceSql = """
                    DELETE FROM maintenance
                    WHERE resource_type = 'Plot'
                      AND resource_id = ?
                    """;

                executeDelete(conn, maintenanceSql, plotId);

                // Finally delete the garden plot
                int deleted = executeDelete(conn,
                        "DELETE FROM gardenplots WHERE plot_id = ?",
                        plotId);

                if (deleted != 1) {
                    throw new SQLException(
                            "Garden plot deletion failed.");
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException ex) {
                rollback(conn, ex);
                throw ex;
            }
        }
    }

    // CHECK WHETHER A RECORD EXISTS AND LOCK IT
    private boolean recordExistsAndLock(
            Connection conn,
            String sql,
            String id) throws SQLException {

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // EXECUTE A PARAMETERIZED DELETE
    private int executeDelete(
            Connection conn,
            String sql,
            String id) throws SQLException {

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate();
        }
    }

    // ROLLBACK ON FAILURE
    private void rollback(
            Connection conn,
            Exception original) {

        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    // DELETE TOOL AND ITS RELATED HISTORY
    public boolean deleteToolWithHistory(String toolId)
            throws java.sql.SQLException {

        if (toolId == null
                || !toolId.matches("T[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "Invalid gardening tool ID.");
        }

        try (java.sql.Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock the tool before deletion
                String lockSql
                        = "SELECT tool_id FROM gardeningtools "
                        + "WHERE tool_id = ? FOR UPDATE";

                try (java.sql.PreparedStatement ps
                        = conn.prepareStatement(lockSql)) {

                    ps.setString(1, toolId);

                    try (java.sql.ResultSet rs
                            = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // Delete all equipment loan history
                String deleteLoans
                        = "DELETE FROM loans WHERE tool_id = ?";

                try (java.sql.PreparedStatement ps
                        = conn.prepareStatement(deleteLoans)) {

                    ps.setString(1, toolId);
                    ps.executeUpdate();
                }

                // Delete all maintenance history for this tool
                String deleteMaintenance
                        = "DELETE FROM maintenance "
                        + "WHERE resource_type = 'Tool' "
                        + "AND resource_id = ?";

                try (java.sql.PreparedStatement ps
                        = conn.prepareStatement(deleteMaintenance)) {

                    ps.setString(1, toolId);
                    ps.executeUpdate();
                }

                // Delete the gardening tool itself
                String deleteTool
                        = "DELETE FROM gardeningtools "
                        + "WHERE tool_id = ?";

                int deleted;

                try (java.sql.PreparedStatement ps
                        = conn.prepareStatement(deleteTool)) {

                    ps.setString(1, toolId);
                    deleted = ps.executeUpdate();
                }

                if (deleted != 1) {
                    throw new java.sql.SQLException(
                            "Gardening tool deletion failed.");
                }

                // Commit all deletions together
                conn.commit();

                return true;

            } catch (java.sql.SQLException
                    | RuntimeException ex) {

                try {
                    conn.rollback();
                } catch (java.sql.SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }

                throw ex;
            }
        }
    }

}
