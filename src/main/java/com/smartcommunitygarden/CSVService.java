package com.smartcommunitygarden;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class CSVService {

    // =====================================================
    // DATABASE ACCESS OBJECTS
    // =====================================================
    private final MemberDAO memberDAO
            = new MemberDAO();

    private final ResourceDAO resourceDAO
            = new ResourceDAO();

    // =====================================================
    // EXPORT MEMBERS TO CSV
    // =====================================================
    public int exportMembers(Path file)
            throws IOException, SQLException {

        // Retrieve members from MySQL
        ArrayList<Member> members
                = memberDAO.getAllMembers();

        // Create CSV file using UTF-8 encoding
        try (BufferedWriter writer
                = Files.newBufferedWriter(
                        file,
                        StandardCharsets.UTF_8)) {

            // CSV COLUMN HEADERS
            writer.write(
                    "member_id,full_name,phone_number,active");

            writer.newLine();

            // Write each member to the CSV file
            for (Member member : members) {

                writer.write(String.join(",",
                        csv(member.getMemberId()),
                        csv(member.getFullName()),
                        csv(member.getPhoneNumber()),
                        csv(Boolean.toString(
                                member.isActive()))));

                writer.newLine();
            }
        }

        return members.size();
    }

    // =====================================================
    // EXPORT GARDEN PLOTS TO CSV
    // =====================================================
    public int exportPlots(Path file)
            throws IOException, SQLException {

        // Retrieve garden plots from MySQL
        ArrayList<GardenPlot> plots
                = resourceDAO.getAllPlots();

        try (BufferedWriter writer
                = Files.newBufferedWriter(
                        file,
                        StandardCharsets.UTF_8)) {

            // CSV COLUMN HEADERS
            writer.write(
                    "plot_id,name,size,crop_type,under_maintenance");

            writer.newLine();

            // Write each garden plot
            for (GardenPlot plot : plots) {

                writer.write(String.join(",",
                        csv(plot.getResourceId()),
                        csv(plot.getName()),
                        csv(Double.toString(
                                plot.getSize())),
                        csv(plot.getCropType()),
                        csv(Boolean.toString(
                                plot.isUnderMaintenance()))));

                writer.newLine();
            }
        }

        return plots.size();
    }

    // =====================================================
    // EXPORT GARDENING TOOLS TO CSV
    // =====================================================
    public int exportTools(Path file)
            throws IOException, SQLException {

        // Retrieve gardening tools from MySQL
        ArrayList<GardeningTool> tools
                = resourceDAO.getAllTools();

        try (BufferedWriter writer
                = Files.newBufferedWriter(
                        file,
                        StandardCharsets.UTF_8)) {

            // CSV COLUMN HEADERS
            writer.write(
                    "tool_id,name,tool_type,borrowed,"
                    + "under_maintenance,usage_count");

            writer.newLine();

            // Write each gardening tool
            for (GardeningTool tool : tools) {

                writer.write(String.join(",",
                        csv(tool.getResourceId()),
                        csv(tool.getName()),
                        csv(tool.getToolType()),
                        csv(Boolean.toString(
                                tool.isBorrowed())),
                        csv(Boolean.toString(
                                tool.isUnderMaintenance())),
                        csv(Integer.toString(
                                tool.getUsageCount()))));

                writer.newLine();
            }
        }

        return tools.size();
    }

    // =====================================================
    // IMPORT MEMBERS - INSERT NEW OR UPDATE EXISTING
    // =====================================================
    public int importMembers(Path file)
            throws IOException, SQLException {

        // -------------------------------------------------
        // VALIDATE CSV FILE
        // -------------------------------------------------
        if (file == null || !Files.isRegularFile(file)) {

            throw new IOException(
                    "CSV file does not exist.");
        }

        // Open CSV file and database connection
        try (BufferedReader reader
                = Files.newBufferedReader(
                        file,
                        StandardCharsets.UTF_8); Connection conn
                = DatabaseConnection.getConnection()) {

            // -------------------------------------------------
            // VALIDATE CSV HEADER
            // -------------------------------------------------
            String header = reader.readLine();

            if (header == null) {

                throw new IOException(
                        "CSV file is empty.");
            }

            // Remove UTF-8 BOM if added by Excel
            if (header.startsWith("\uFEFF")) {

                header = header.substring(1);
            }

            // Ensure correct column names and order
            if (!header.equals(
                    "member_id,full_name,phone_number,active")) {

                throw new IOException(
                        "Invalid member CSV header.\n"
                        + "Expected:\n"
                        + "member_id,full_name,phone_number,active");
            }

            // -------------------------------------------------
            // BEGIN DATABASE TRANSACTION
            // -------------------------------------------------
            conn.setAutoCommit(false);

            int imported = 0;
            int lineNumber = 1;

            // -------------------------------------------------
            // SQL INSERT OR UPDATE (UPSERT)
            // -------------------------------------------------
            // New member ID:
            // INSERT a new member into MySQL.
            //
            // Existing member ID:
            // UPDATE the member's name, phone, and active status.
            //
            // Other members not included in the file:
            // Remain unchanged.
            String sql = """
                INSERT INTO members
                    (member_id, full_name, phone_number, active)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    full_name = ?,
                    phone_number = ?,
                    active = ?
                """;

            try (PreparedStatement ps
                    = conn.prepareStatement(sql)) {

                String line;

                // -------------------------------------------------
                // READ CSV ROWS
                // -------------------------------------------------
                while ((line = reader.readLine()) != null) {

                    lineNumber++;

                    // Skip empty lines
                    if (line.isBlank()) {
                        continue;
                    }

                    List<String> values;

                    // -------------------------------------------------
                    // PARSE CSV RECORD
                    // -------------------------------------------------
                    try {

                        values = parseCSVLine(line);

                    } catch (IllegalArgumentException e) {

                        throw new IOException(
                                "Invalid CSV at line "
                                + lineNumber + ": "
                                + e.getMessage(), e);
                    }

                    // Each member must contain four fields
                    if (values.size() != 4) {

                        throw new IOException(
                                "Expected 4 columns at line "
                                + lineNumber);
                    }

                    // -------------------------------------------------
                    // VALIDATE MEMBER DATA
                    // -------------------------------------------------
                    Member member;

                    try {

                        String memberId
                                = values.get(0).trim();

                        String fullName
                                = values.get(1).trim();

                        String phoneNumber
                                = values.get(2).trim();

                        String activeValue
                                = values.get(3).trim();

                        // Use Member constructor validation
                        member = new Member(
                                memberId,
                                fullName,
                                phoneNumber);

                        // Validate active status
                        if (!activeValue.equalsIgnoreCase("true")
                                && !activeValue.equalsIgnoreCase("false")) {

                            throw new IllegalArgumentException(
                                    "Active must be true or false.");
                        }

                        member.setActive(
                                Boolean.parseBoolean(activeValue));

                    } catch (IllegalArgumentException e) {

                        throw new IOException(
                                "Validation failed at line "
                                + lineNumber + ": "
                                + e.getMessage(), e);
                    }

                    // -------------------------------------------------
                    // SET VALUES FOR INSERT
                    // -------------------------------------------------
                    ps.setString(
                            1, member.getMemberId());

                    ps.setString(
                            2, member.getFullName());

                    ps.setString(
                            3, member.getPhoneNumber());

                    ps.setBoolean(
                            4, member.isActive());

                    // -------------------------------------------------
                    // SET VALUES FOR UPDATE
                    // -------------------------------------------------
                    // These fields are updated only when
                    // the member ID already exists.
                    ps.setString(
                            5, member.getFullName());

                    ps.setString(
                            6, member.getPhoneNumber());

                    ps.setBoolean(
                            7, member.isActive());

                    // -------------------------------------------------
                    // EXECUTE INSERT OR UPDATE
                    // -------------------------------------------------
                    ps.executeUpdate();

                    // Count CSV records processed
                    imported++;
                }

                // -------------------------------------------------
                // COMMIT ALL CHANGES
                // -------------------------------------------------
                // Changes become permanent only after
                // every row has been processed successfully.
                conn.commit();

                return imported;

            } catch (SQLException | IOException
                    | RuntimeException e) {

                // -------------------------------------------------
                // ROLLBACK IF ANY RECORD FAILS
                // -------------------------------------------------
                // Undo all inserts and updates from
                // this import if an error occurs.
                try {

                    conn.rollback();

                } catch (SQLException rollbackError) {

                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }


    // =====================================================
    // IMPORT GARDEN PLOTS - TRANSACTIONAL INSERT OR UPDATE
    // =====================================================
    public int importPlots(Path file) throws IOException, SQLException {
        String sql = """
                INSERT INTO gardenplots
                    (plot_id, name, size, crop_type, under_maintenance)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = ?, size = ?, crop_type = ?, under_maintenance = ?
                """;

        return importResources(file,
                "plot_id,name,size,crop_type,under_maintenance", 5, sql,
                (ps, fields, lineNumber) -> {
                    String id = required(fields.get(0), "Plot ID", 4);
                    if (!id.matches("G[0-9]{3}")) {
                        throw new IllegalArgumentException("Plot ID must match G001 format.");
                    }
                    String name = required(fields.get(1), "Plot name", 100);
                    String sizeText = required(fields.get(2), "Plot size", 30);
                    java.math.BigDecimal size;
                    try {
                        size = new java.math.BigDecimal(sizeText);
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("Plot size must be numeric.", ex);
                    }
                    if (size.signum() <= 0 || size.scale() > 2
                            || size.compareTo(new java.math.BigDecimal("99999999.99")) > 0) {
                        throw new IllegalArgumentException(
                                "Plot size must be positive with up to 2 decimal places.");
                    }
                    String crop = required(fields.get(3), "Crop type", 50);
                    boolean maintenance = strictBoolean(fields.get(4), "Under maintenance");

                    ps.setString(1, id);
                    ps.setString(2, name);
                    ps.setBigDecimal(3, size);
                    ps.setString(4, crop);
                    ps.setBoolean(5, maintenance);
                    ps.setString(6, name);
                    ps.setBigDecimal(7, size);
                    ps.setString(8, crop);
                    ps.setBoolean(9, maintenance);
                });
    }

    // =====================================================
    // IMPORT GARDENING TOOLS - TRANSACTIONAL INSERT OR UPDATE
    // =====================================================
    public int importTools(Path file) throws IOException, SQLException {
        String sql = """
                INSERT INTO gardeningtools
                    (tool_id, name, tool_type, borrowed,
                     under_maintenance, usage_count)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = ?, tool_type = ?, borrowed = ?,
                    under_maintenance = ?, usage_count = ?
                """;

        return importResources(file,
                "tool_id,name,tool_type,borrowed,under_maintenance,usage_count",
                6, sql,
                (ps, fields, lineNumber) -> {
                    String id = required(fields.get(0), "Tool ID", 4);
                    if (!id.matches("T[0-9]{3}")) {
                        throw new IllegalArgumentException("Tool ID must match T001 format.");
                    }
                    String name = required(fields.get(1), "Tool name", 100);
                    String type = required(fields.get(2), "Tool type", 50);
                    boolean borrowed = strictBoolean(fields.get(3), "Borrowed");
                    boolean maintenance = strictBoolean(fields.get(4), "Under maintenance");
                    int count;
                    try {
                        count = Integer.parseInt(fields.get(5).trim());
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException(
                                "Usage count must be a whole number.", ex);
                    }
                    if (count < 0) {
                        throw new IllegalArgumentException("Usage count cannot be negative.");
                    }
                    ps.setString(1, id);
                    ps.setString(2, name);
                    ps.setString(3, type);
                    ps.setBoolean(4, borrowed);
                    ps.setBoolean(5, maintenance);
                    ps.setInt(6, count);
                    ps.setString(7, name);
                    ps.setString(8, type);
                    ps.setBoolean(9, borrowed);
                    ps.setBoolean(10, maintenance);
                    ps.setInt(11, count);
                });
    }

    @FunctionalInterface
    private interface ResourceRowBinder {
        void bind(PreparedStatement statement, List<String> fields, int lineNumber)
                throws SQLException;
    }

    private int importResources(Path file, String expectedHeader,
            int expectedColumns, String sql, ResourceRowBinder binder)
            throws IOException, SQLException {
        if (file == null || !Files.isRegularFile(file)) {
            throw new IOException("CSV file does not exist.");
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                Connection conn = DatabaseConnection.getConnection()) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("CSV file is empty.");
            }
            if (header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!expectedHeader.equals(header)) {
                throw new IOException("Invalid CSV header. Expected:\n" + expectedHeader);
            }

            conn.setAutoCommit(false);
            int imported = 0;
            int lineNumber = 1;
            java.util.Set<String> ids = new java.util.HashSet<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    if (line.isBlank()) {
                        continue;
                    }
                    List<String> values;
                    try {
                        values = parseCSVLine(line);
                    } catch (IllegalArgumentException ex) {
                        throw new IOException("Invalid CSV on line " + lineNumber
                                + ": " + ex.getMessage(), ex);
                    }
                    if (values.size() != expectedColumns) {
                        throw new IOException("Expected " + expectedColumns
                                + " columns on line " + lineNumber + ".");
                    }
                    try {
                        binder.bind(ps, values, lineNumber);
                    } catch (IllegalArgumentException ex) {
                        throw new IOException("Validation failed on line " + lineNumber
                                + ": " + ex.getMessage(), ex);
                    }
                    if (!ids.add(values.get(0).trim())) {
                        throw new IOException("Duplicate ID within CSV at line "
                                + lineNumber + ": " + values.get(0).trim());
                    }
                    ps.executeUpdate();
                    imported++;
                }
                conn.commit();
                return imported;
            } catch (SQLException | IOException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private String required(String value, String fieldName, int maxLength) {
        String result = value.trim();
        if (result.isEmpty() || result.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " must contain 1-"
                    + maxLength + " characters.");
        }
        return result;
    }

    private boolean strictBoolean(String value, String fieldName) {
        String cleaned = value.trim();
        if (!cleaned.equalsIgnoreCase("true")
                && !cleaned.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException(fieldName + " must be true or false.");
        }
        return Boolean.parseBoolean(cleaned);
    }

    // =====================================================
    // ESCAPE SPECIAL CSV CHARACTERS
    // =====================================================
    private String csv(String value) {

        if (value == null) {
            return "";
        }

        // This CSV format supports one physical
        // line per member or resource record.
        if (value.contains("\n")
                || value.contains("\r")) {

            throw new IllegalArgumentException(
                    "CSV fields cannot contain line breaks.");
        }

        // Escape commas and double quotation marks
        if (value.contains(",")
                || value.contains("\"")) {

            return "\""
                    + value.replace("\"", "\"\"")
                    + "\"";
        }

        return value;
    }

    // =====================================================
    // PARSE CSV LINE INCLUDING QUOTED COMMAS
    // =====================================================
    private List<String> parseCSVLine(String line) {

        List<String> fields
                = new ArrayList<>();

        StringBuilder field
                = new StringBuilder();

        boolean inQuotes = false;
        boolean quotedField = false;
        boolean afterQuote = false;

        // -------------------------------------------------
        // READ EACH CHARACTER
        // -------------------------------------------------
        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (inQuotes) {

                // -------------------------------------------------
                // HANDLE QUOTED VALUES
                // -------------------------------------------------
                if (ch == '"') {

                    // Two quotation marks represent
                    // one quotation mark inside a field.
                    if (i + 1 < line.length()
                            && line.charAt(i + 1) == '"') {

                        field.append('"');
                        i++;

                    } else {

                        // End of quoted value
                        inQuotes = false;
                        afterQuote = true;
                    }

                } else {

                    field.append(ch);
                }

            } else if (ch == ',') {

                // -------------------------------------------------
                // END CURRENT FIELD
                // -------------------------------------------------
                fields.add(field.toString());

                field.setLength(0);

                quotedField = false;
                afterQuote = false;

            } else if (ch == '"') {

                // -------------------------------------------------
                // BEGIN QUOTED FIELD
                // -------------------------------------------------
                if (field.length() != 0
                        || quotedField
                        || afterQuote) {

                    throw new IllegalArgumentException(
                            "Unexpected quotation mark.");
                }

                inQuotes = true;
                quotedField = true;

            } else {

                // -------------------------------------------------
                // NORMAL FIELD CHARACTER
                // -------------------------------------------------
                if (afterQuote) {

                    throw new IllegalArgumentException(
                            "Unexpected text after closing quote.");
                }

                field.append(ch);
            }
        }

        // -------------------------------------------------
        // VALIDATE QUOTATION MARKS
        // -------------------------------------------------
        if (inQuotes) {

            throw new IllegalArgumentException(
                    "Unclosed quoted field.");
        }

        // Add the final CSV field
        fields.add(field.toString());

        return fields;
    }
}
