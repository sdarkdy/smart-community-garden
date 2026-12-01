package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class MaintenanceService {

    public int reportMaintenance(
            String resourceType,
            String resourceId,
            String issueDescription) throws SQLException {

        LocalDate today = LocalDate.now();

        new MaintenanceRecord(
                0, resourceType, resourceId,
                issueDescription, today);

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                lockAndValidateResource(
                        conn, resourceType, resourceId, true);

                String insertSql = """
                    INSERT INTO maintenance
                    (resource_type, resource_id,
                     issue_description, reported_date, status)
                    VALUES (?, ?, ?, ?, 'Open')
                    """;

                int maintenanceId;

                try (PreparedStatement ps
                        = conn.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, resourceType);
                    ps.setString(2, resourceId);
                    ps.setString(3, issueDescription.trim());
                    ps.setDate(4, Date.valueOf(today));

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to create maintenance record.");
                    }

                    try (ResultSet keys
                            = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Maintenance ID not generated.");
                        }

                        maintenanceId = keys.getInt(1);
                    }
                }

                updateResourceMaintenance(
                        conn, resourceType, resourceId, true);

                conn.commit();
                return maintenanceId;

            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public boolean startRepair(int maintenanceId)
            throws SQLException {

        if (maintenanceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid maintenance ID.");
        }

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                String sql = """
                    UPDATE maintenance
                    SET status = 'In Progress'
                    WHERE maintenance_id = ?
                      AND status = 'Open'
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(sql)) {

                    ps.setInt(1, maintenanceId);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "Maintenance is not open or does not exist.");
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public boolean completeMaintenance(
            int maintenanceId,
            LocalDate completionDate) throws SQLException {

        if (maintenanceId <= 0 || completionDate == null) {
            throw new IllegalArgumentException(
                    "Invalid maintenance ID or completion date.");
        }

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                String resourceType;
                String resourceId;

                // Read resource identity before acquiring locks
                String lookupSql = """
                    SELECT resource_type, resource_id
                    FROM maintenance
                    WHERE maintenance_id = ?
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(lookupSql)) {

                    ps.setInt(1, maintenanceId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Maintenance record not found.");
                        }

                        resourceType = rs.getString("resource_type");
                        resourceId = rs.getString("resource_id");
                    }
                }

                // Lock resource before maintenance record
                lockAndValidateResource(
                        conn, resourceType, resourceId, false);

                String lockSql = """
                    SELECT resource_type, resource_id,
                           reported_date, status
                    FROM maintenance
                    WHERE maintenance_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(lockSql)) {

                    ps.setInt(1, maintenanceId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Maintenance record not found.");
                        }

                        if (!resourceType.equals(
                                rs.getString("resource_type"))
                                || !resourceId.equals(
                                        rs.getString("resource_id"))) {
                            throw new IllegalStateException(
                                    "Maintenance resource changed.");
                        }

                        if ("Completed".equals(
                                rs.getString("status"))) {
                            throw new IllegalStateException(
                                    "Maintenance already completed.");
                        }

                        LocalDate reportedDate
                                = rs.getDate("reported_date")
                                        .toLocalDate();

                        if (completionDate.isBefore(reportedDate)) {
                            throw new IllegalArgumentException(
                                    "Completion precedes reported date.");
                        }
                    }
                }

                String updateSql = """
                    UPDATE maintenance
                    SET status = 'Completed',
                        completion_date = ?
                    WHERE maintenance_id = ?
                      AND status IN ('Open', 'In Progress')
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(updateSql)) {

                    ps.setDate(1, Date.valueOf(completionDate));
                    ps.setInt(2, maintenanceId);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "Unable to complete maintenance.");
                    }
                }

                // Keep blocked if another unfinished issue exists
                String countSql = """
                    SELECT COUNT(*) AS total
                    FROM maintenance
                    WHERE resource_type = ?
                      AND resource_id = ?
                      AND status IN ('Open', 'In Progress')
                    """;

                int remaining;

                try (PreparedStatement ps
                        = conn.prepareStatement(countSql)) {

                    ps.setString(1, resourceType);
                    ps.setString(2, resourceId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        remaining = rs.getInt("total");
                    }
                }

                if (remaining == 0) {
                    updateResourceMaintenance(
                            conn, resourceType, resourceId, false);
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    private void lockAndValidateResource(
            Connection conn,
            String resourceType,
            String resourceId,
            boolean checkAvailability) throws SQLException {

        String sql;

        if ("Plot".equals(resourceType)) {
            sql = """
                SELECT under_maintenance
                FROM gardenplots
                WHERE plot_id = ?
                FOR UPDATE
                """;

        } else if ("Tool".equals(resourceType)) {
            sql = """
                SELECT under_maintenance, borrowed
                FROM gardeningtools
                WHERE tool_id = ?
                FOR UPDATE
                """;

        } else {
            throw new IllegalArgumentException(
                    "Invalid resource type.");
        }

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, resourceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalStateException(
                            "Resource does not exist.");
                }

                if (!checkAvailability) {
                    return;
                }

                if (rs.getBoolean("under_maintenance")) {
                    throw new IllegalStateException(
                            "Resource already under maintenance.");
                }

                if ("Tool".equals(resourceType)
                        && rs.getBoolean("borrowed")) {
                    throw new IllegalStateException(
                            "Borrowed tool must be returned first.");
                }
            }
        }

        if (!checkAvailability) {
            return;
        }

        if ("Tool".equals(resourceType)) {
            String activeLoanSql = """
                SELECT COUNT(*) AS total
                FROM loans
                WHERE tool_id = ?
                  AND status = 'Active'
                """;

            try (PreparedStatement ps
                    = conn.prepareStatement(activeLoanSql)) {

                ps.setString(1, resourceId);

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();

                    if (rs.getInt("total") > 0) {
                        throw new IllegalStateException(
                                "Tool has an outstanding loan.");
                    }
                }
            }

        } else {
            // Do not interrupt active or upcoming reservations
            String activeBookingSql = """
                SELECT COUNT(*) AS total
                FROM reservations
                WHERE plot_id = ?
                  AND status = 'Active'
                  AND end_date >= ?
                """;

            try (PreparedStatement ps
                    = conn.prepareStatement(activeBookingSql)) {

                ps.setString(1, resourceId);
                ps.setDate(2, Date.valueOf(LocalDate.now()));

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();

                    if (rs.getInt("total") > 0) {
                        throw new IllegalStateException(
                                "Plot has active or upcoming reservations.");
                    }
                }
            }
        }
    }

    private void updateResourceMaintenance(
            Connection conn,
            String resourceType,
            String resourceId,
            boolean underMaintenance) throws SQLException {

        String sql;

        if ("Plot".equals(resourceType)) {
            sql = """
                UPDATE gardenplots
                SET under_maintenance = ?
                WHERE plot_id = ?
                """;

        } else if ("Tool".equals(resourceType)) {
            sql = """
                UPDATE gardeningtools
                SET under_maintenance = ?
                WHERE tool_id = ?
                """;

        } else {
            throw new IllegalArgumentException(
                    "Invalid resource type.");
        }

        try (PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setBoolean(1, underMaintenance);
            ps.setString(2, resourceId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Unable to update resource maintenance status.");
            }
        }
    }

    private void rollback(Connection conn, Exception original) {

        try {
            conn.rollback();
        } catch (SQLException e) {
            original.addSuppressed(e);
        }
    }
}
