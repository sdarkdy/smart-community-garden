package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class LoanService {

    // ISSUE A GARDENING TOOL
    public int borrowTool(String memberId, String toolId,
            LocalDate loanDate, LocalDate dueDate)
            throws SQLException {

        // Validate inputs
        new Loan(0, memberId, toolId, loanDate, dueDate);

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock tool record until transaction finishes
                String toolSql = """
                    SELECT borrowed, under_maintenance
                    FROM gardeningtools
                    WHERE tool_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(toolSql)) {

                    ps.setString(1, toolId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Tool does not exist.");
                        }

                        if (rs.getBoolean("borrowed")) {
                            throw new IllegalStateException(
                                    "Tool is already borrowed.");
                        }

                        if (rs.getBoolean("under_maintenance")) {
                            throw new IllegalStateException(
                                    "Tool is under maintenance.");
                        }
                    }
                }

                // Check member eligibility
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

                // Check that no active loan already exists
                String existingSql = """
                    SELECT COUNT(*) AS total
                    FROM loans
                    WHERE tool_id = ?
                      AND status = 'Active'
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(existingSql)) {

                    ps.setString(1, toolId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();

                        if (rs.getInt("total") > 0) {
                            throw new IllegalStateException(
                                    "Tool has an outstanding loan.");
                        }
                    }
                }

                // Insert loan
                String insertSql = """
                    INSERT INTO loans
                    (member_id, tool_id, loan_date,
                     due_date, status)
                    VALUES (?, ?, ?, ?, 'Active')
                    """;

                int loanId;

                try (PreparedStatement ps
                        = conn.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, memberId);
                    ps.setString(2, toolId);
                    ps.setDate(3, Date.valueOf(loanDate));
                    ps.setDate(4, Date.valueOf(dueDate));

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Loan creation failed.");
                    }

                    try (ResultSet keys
                            = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Loan ID was not generated.");
                        }

                        loanId = keys.getInt(1);
                    }
                }

                // Mark tool borrowed and increment reuse count
                String updateSql = """
                    UPDATE gardeningtools
                    SET borrowed = TRUE,
                        usage_count = usage_count + 1
                    WHERE tool_id = ?
                      AND borrowed = FALSE
                      AND under_maintenance = FALSE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(updateSql)) {

                    ps.setString(1, toolId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to update tool availability.");
                    }
                }

                conn.commit();
                return loanId;

            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    // RETURN A GARDENING TOOL
    public boolean returnTool(int loanId, LocalDate returnDate)
            throws SQLException {

        if (loanId <= 0 || returnDate == null) {
            throw new IllegalArgumentException(
                    "Invalid loan ID or return date.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Locate the tool associated with this loan
                String lookupSql = """
                    SELECT tool_id
                    FROM loans
                    WHERE loan_id = ?
                    """;

                String toolId;

                try (PreparedStatement ps
                        = conn.prepareStatement(lookupSql)) {

                    ps.setInt(1, loanId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Loan does not exist.");
                        }

                        toolId = rs.getString("tool_id");
                    }
                }

                // Lock tool first, matching borrow operation order
                String lockToolSql = """
                    SELECT borrowed
                    FROM gardeningtools
                    WHERE tool_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(lockToolSql)) {

                    ps.setString(1, toolId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "Tool does not exist.");
                        }

                        if (!rs.getBoolean("borrowed")) {
                            throw new IllegalStateException(
                                    "Tool is not marked as borrowed.");
                        }
                    }
                }

                // Lock and verify loan details
                String loanSql = """
                    SELECT loan_date, status
                    FROM loans
                    WHERE loan_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(loanSql)) {

                    ps.setInt(1, loanId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !rs.getString("status")
                                        .equals("Active")) {
                            throw new IllegalStateException(
                                    "Loan is not active.");
                        }

                        LocalDate originalDate
                                = rs.getDate("loan_date").toLocalDate();

                        if (returnDate.isBefore(originalDate)) {
                            throw new IllegalArgumentException(
                                    "Return date precedes loan date.");
                        }
                    }
                }

                // Close active loan
                String returnSql = """
                    UPDATE loans
                    SET return_date = ?,
                        status = 'Returned'
                    WHERE loan_id = ?
                      AND status = 'Active'
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(returnSql)) {

                    ps.setDate(1, Date.valueOf(returnDate));
                    ps.setInt(2, loanId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to complete loan return.");
                    }
                }

                // Make tool available again
                String toolUpdateSql = """
                    UPDATE gardeningtools
                    SET borrowed = FALSE
                    WHERE tool_id = ?
                    """;

                try (PreparedStatement ps
                        = conn.prepareStatement(toolUpdateSql)) {

                    ps.setString(1, toolId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to restore tool availability.");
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

    // Reusable transaction rollback helper
    private void rollback(Connection conn, Exception original) {

        try {
            conn.rollback();
        } catch (SQLException e) {
            original.addSuppressed(e);
        }
    }
}
