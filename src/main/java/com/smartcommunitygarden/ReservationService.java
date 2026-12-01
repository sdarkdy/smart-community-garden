package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class ReservationService {

    public int createReservation(
            String memberId,
            String plotId,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        // Validate inputs before opening a transaction
        new Reservation(
                0, memberId, plotId,
                startDate, endDate, "Active");

        try (Connection conn
                = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock the plot during reservation processing
                String plotSql = """
                    SELECT under_maintenance
                    FROM gardenplots
                    WHERE plot_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(plotSql)) {

                    ps.setString(1, plotId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Garden plot does not exist.");
                        }

                        if (rs.getBoolean("under_maintenance")) {
                            throw new IllegalStateException(
                                    "Garden plot is under maintenance.");
                        }
                    }
                }

                // Verify the member exists and is active
                String memberSql = """
                    SELECT active
                    FROM members
                    WHERE member_id = ?
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(memberSql)) {

                    ps.setString(1, memberId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Member does not exist.");
                        }

                        if (!rs.getBoolean("active")) {
                            throw new IllegalStateException(
                                    "Member is inactive.");
                        }
                    }
                }

                // Check for overlapping active reservations
                String conflictSql = """
                    SELECT COUNT(*) AS total
                    FROM reservations
                    WHERE plot_id = ?
                    AND status = 'Active'
                    AND start_date <= ?
                    AND end_date >= ?
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(conflictSql)) {

                    ps.setString(1, plotId);
                    ps.setDate(2, Date.valueOf(endDate));
                    ps.setDate(3, Date.valueOf(startDate));

                    try (ResultSet rs = ps.executeQuery()) {

                        rs.next();

                        if (rs.getInt("total") > 0) {
                            throw new IllegalStateException(
                                    "Reservation conflict: "
                                    + "plot already booked.");
                        }
                    }
                }

                // Insert approved reservation
                String insertSql = """
                    INSERT INTO reservations
                    (member_id, plot_id, start_date,
                     end_date, status)
                    VALUES (?, ?, ?, ?, 'Active')
                    """;

                int reservationId;

                try (PreparedStatement ps
                        = conn.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, memberId);
                    ps.setString(2, plotId);
                    ps.setDate(3, Date.valueOf(startDate));
                    ps.setDate(4, Date.valueOf(endDate));

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Reservation insert failed.");
                    }

                    try (ResultSet keys
                            = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "No reservation ID returned.");
                        }

                        reservationId = keys.getInt(1);
                    }
                }

                // Save transaction permanently
                conn.commit();

                return reservationId;

            } catch (SQLException | RuntimeException e) {

                // Cancel incomplete database operations
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}
