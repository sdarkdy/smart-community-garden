package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.text.DecimalFormat;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class SustainabilityPanel extends JPanel {

    // ======================================================
    // APPLICATION COLORS
    // ======================================================
    private static final Color DARK_GREEN
            = new Color(24, 61, 49);

    private static final Color GREEN
            = new Color(39, 137, 94);

    private static final Color LIGHT_GREEN
            = new Color(225, 241, 231);

    private static final Color BACKGROUND
            = new Color(245, 248, 246);

    private static final Color BORDER
            = new Color(224, 233, 227);

    private static final Color MUTED_TEXT
            = new Color(105, 122, 113);

    // ======================================================
    // DATABASE SERVICE
    // ======================================================
    private final SustainabilityService sustainabilityService
            = new SustainabilityService();

    private final DecimalFormat numberFormat
            = new DecimalFormat("#,##0.##");

    // ======================================================
    // DASHBOARD STATISTICS
    // ======================================================
    private final JLabel totalWaterLabel
            = new JLabel("0 L");

    private final JLabel averageWaterLabel
            = new JLabel("0 L");

    private final JLabel totalToolUsesLabel
            = new JLabel("0");

    // ======================================================
    // TABLE MODELS
    // ======================================================
    private final DefaultTableModel waterModel
            = new DefaultTableModel(
                    new String[]{
                        "Record ID",
                        "Plot ID",
                        "Date",
                        "Water Used (L)"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel toolModel
            = new DefaultTableModel(
                    new String[]{
                        "Tool ID",
                        "Tool Name",
                        "Usage Count"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }
    };

    private final JTable waterTable
            = new JTable(waterModel);

    private final JTable toolTable
            = new JTable(toolModel);

    private final TableRowSorter<DefaultTableModel> waterSorter
            = new TableRowSorter<>(waterModel);

    private final TableRowSorter<DefaultTableModel> toolSorter
            = new TableRowSorter<>(toolModel);

    // ======================================================
    // GUI CONTROLS
    // ======================================================
    private final JTextField searchField
            = new JTextField();

    private final JButton recordButton
            = new JButton("Record Water Usage");

    private final JButton refreshButton
            = new JButton("Refresh Data");

    private final JLabel statusLabel
            = new JLabel("Loading sustainability data...");

    private final JTabbedPane tabs
            = new JTabbedPane();

    // ======================================================
    // DATA HOLDER FOR BACKGROUND LOADING
    // ======================================================
    private static class SustainabilityData {

        double totalWater;
        double totalToolUses;
        int recordedDays;

        ArrayList<Object[]> waterRecords
                = new ArrayList<>();

        ArrayList<Object[]> toolRecords
                = new ArrayList<>();
    }

    // ======================================================
    // CONSTRUCTOR
    // ======================================================
    public SustainabilityPanel() {

        initializeUI();

        loadSustainability();
    }

    // ======================================================
    // INITIALIZE GUI
    // ======================================================
    private void initializeUI() {

        setLayout(new BorderLayout(0, 20));

        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 34, 28, 34));

        // --------------------------------------------------
        // HEADER
        // --------------------------------------------------
        JPanel header
                = new JPanel(new BorderLayout(15, 0));

        header.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new javax.swing.BoxLayout(
                        headingPanel,
                        javax.swing.BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        JLabel heading
                = new JLabel("Sustainability Dashboard");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        JLabel subtitle = new JLabel(
                "Monitor water consumption and shared "
                + "gardening equipment usage");

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        subtitle.setForeground(MUTED_TEXT);

        headingPanel.add(heading);

        headingPanel.add(
                javax.swing.Box.createVerticalStrut(8));

        headingPanel.add(subtitle);

        header.add(
                headingPanel, BorderLayout.WEST);

        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadSustainability());

        JPanel refreshWrapper
                = new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 0, 0));

        refreshWrapper.setOpaque(false);
        refreshWrapper.add(refreshButton);

        header.add(
                refreshWrapper, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // --------------------------------------------------
        // MAIN DASHBOARD CONTENT
        // --------------------------------------------------
        JPanel center
                = new JPanel(new BorderLayout(0, 20));

        center.setOpaque(false);

        JPanel statistics
                = new JPanel(new GridLayout(1, 3, 15, 0));

        statistics.setOpaque(false);

        statistics.add(
                createStatCard(
                        "Total Water Used",
                        totalWaterLabel,
                        "All recorded garden water usage"));

        statistics.add(
                createStatCard(
                        "Average Per Recorded Day",
                        averageWaterLabel,
                        "Average across days with water records"));

        statistics.add(
                createStatCard(
                        "Total Tool Uses",
                        totalToolUsesLabel,
                        "Combined gardening tool usage count"));

        center.add(
                statistics, BorderLayout.NORTH);

        // --------------------------------------------------
        // SEARCH AND TABLE AREA
        // --------------------------------------------------
        JPanel recordsPanel
                = new JPanel(new BorderLayout(0, 12));

        recordsPanel.setOpaque(false);

        JPanel searchPanel
                = new JPanel(new BorderLayout(12, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Search Records:");

        searchLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        searchLabel.setForeground(DARK_GREEN);

        searchPanel.add(
                searchLabel, BorderLayout.WEST);

        searchField.setPreferredSize(
                new Dimension(230, 36));

        searchPanel.add(
                searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterRecords();
            }
        });

        recordsPanel.add(
                searchPanel, BorderLayout.NORTH);

        // --------------------------------------------------
        // WATER USAGE TABLE
        // --------------------------------------------------
        styleTable(waterTable);

        waterTable.setRowSorter(waterSorter);

        JScrollPane waterScroll
                = new JScrollPane(waterTable);

        waterScroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        // --------------------------------------------------
        // TOOL USAGE TABLE
        // --------------------------------------------------
        styleTable(toolTable);

        toolTable.setRowSorter(toolSorter);

        JScrollPane toolScroll
                = new JScrollPane(toolTable);

        toolScroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        // --------------------------------------------------
        // TABBED TABLES
        // --------------------------------------------------
        tabs.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab(
                "Water Usage History", waterScroll);

        tabs.addTab(
                "Gardening Tool Usage", toolScroll);

        recordsPanel.add(
                tabs, BorderLayout.CENTER);

        center.add(
                recordsPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // --------------------------------------------------
        // BOTTOM ACTIONS
        // --------------------------------------------------
        JPanel bottom
                = new JPanel(new BorderLayout(0, 12));

        bottom.setOpaque(false);

        JPanel actions
                = new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 0, 0));

        actions.setOpaque(false);

        styleButton(recordButton, true);

        recordButton.addActionListener(
                e -> showWaterUsageForm());

        actions.add(recordButton);

        bottom.add(
                actions, BorderLayout.NORTH);

        statusLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        statusLabel.setForeground(MUTED_TEXT);

        bottom.add(
                statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    // ======================================================
    // CREATE STATISTICS CARD
    // ======================================================
    private JPanel createStatCard(
            String title,
            JLabel numberLabel,
            String description) {

        JPanel card
                = new JPanel(new BorderLayout(0, 10));

        card.setBackground(Color.WHITE);

        card.setPreferredSize(
                new Dimension(220, 145));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                19, 18, 19, 18)));

        JLabel titleLabel
                = new JLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        titleLabel.setForeground(DARK_GREEN);

        card.add(
                titleLabel, BorderLayout.NORTH);

        numberLabel.setFont(
                new Font("SansSerif", Font.BOLD, 30));

        numberLabel.setForeground(GREEN);

        card.add(
                numberLabel, BorderLayout.CENTER);

        JLabel descriptionLabel
                = new JLabel(description);

        descriptionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        descriptionLabel.setForeground(MUTED_TEXT);

        card.add(
                descriptionLabel, BorderLayout.SOUTH);

        return card;
    }

    // ======================================================
    // STYLE TABLES
    // ======================================================
    private void styleTable(JTable table) {

        table.setRowHeight(34);

        table.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        table.getTableHeader()
                .setReorderingAllowed(false);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setSelectionBackground(
                new Color(211, 234, 219));

        table.setSelectionForeground(DARK_GREEN);

        table.setGridColor(BORDER);

        table.setShowVerticalLines(false);

        table.setFillsViewportHeight(true);
    }

    // ======================================================
    // STYLE ACTION BUTTONS
    // ======================================================
    private void styleButton(
            JButton button, boolean primary) {

        button.setUI(new BasicButtonUI());

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBackground(
                primary ? GREEN : LIGHT_GREEN);

        button.setForeground(
                primary ? Color.WHITE : DARK_GREEN);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        11, 17, 11, 17));

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));
    }

    // ======================================================
    // SEARCH THE CURRENTLY DISPLAYED TABLE
    // ======================================================
    private void filterRecords() {

        String search
                = searchField.getText().trim();

        RowFilter<DefaultTableModel, Object> filter
                = search.isEmpty()
                ? null
                : RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(search));

        waterSorter.setRowFilter(filter);
        toolSorter.setRowFilter(filter);
    }

    // ======================================================
    // LOAD SUSTAINABILITY DATA FROM MYSQL
    // ======================================================
    public void loadSustainability() {

        runTask(() -> {

            SustainabilityData data
                    = new SustainabilityData();

            // Reuse tested sustainability calculations.
            data.totalWater
                    = sustainabilityService
                            .getGardenTotalWaterUsage();

            data.totalToolUses
                    = sustainabilityService
                            .getGardenTotalToolUsage();

            try (Connection conn
                    = DatabaseConnection.getConnection()) {

                // ------------------------------------------
                // LOAD WATER USAGE HISTORY
                // ------------------------------------------
                String waterSql
                        = "SELECT usage_id, plot_id, "
                        + "record_date, litres "
                        + "FROM waterusage "
                        + "ORDER BY record_date DESC, "
                        + "usage_id DESC";

                try (PreparedStatement ps
                        = conn.prepareStatement(waterSql); ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        data.waterRecords.add(new Object[]{
                            rs.getInt("usage_id"),
                            rs.getString("plot_id"),
                            rs.getDate("record_date").toString(),
                            rs.getDouble("litres")
                        });
                    }
                }

                // ------------------------------------------
                // COUNT DISTINCT RECORDED DAYS
                // ------------------------------------------
                String daysSql
                        = "SELECT COUNT(DISTINCT record_date) "
                        + "FROM waterusage";

                try (PreparedStatement ps
                        = conn.prepareStatement(daysSql); ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        data.recordedDays = rs.getInt(1);
                    }
                }

                // ------------------------------------------
                // LOAD GARDENING TOOL USAGE
                // ------------------------------------------
                String toolSql
                        = "SELECT tool_id, name, usage_count "
                        + "FROM gardeningtools "
                        + "ORDER BY usage_count DESC, tool_id";

                try (PreparedStatement ps
                        = conn.prepareStatement(toolSql); ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        data.toolRecords.add(new Object[]{
                            rs.getString("tool_id"),
                            rs.getString("name"),
                            rs.getInt("usage_count")
                        });
                    }
                }
            }

            return data;

        }, data -> {

            // ----------------------------------------------
            // UPDATE STATISTICS CARDS
            // ----------------------------------------------
            totalWaterLabel.setText(
                    numberFormat.format(data.totalWater)
                    + " L");

            double average = data.recordedDays == 0
                    ? 0
                    : data.totalWater / data.recordedDays;

            averageWaterLabel.setText(
                    numberFormat.format(average)
                    + " L");

            totalToolUsesLabel.setText(
                    numberFormat.format(data.totalToolUses));

            // ----------------------------------------------
            // UPDATE WATER USAGE TABLE
            // ----------------------------------------------
            waterModel.setRowCount(0);

            for (Object[] record : data.waterRecords) {
                waterModel.addRow(record);
            }

            // ----------------------------------------------
            // UPDATE TOOL USAGE TABLE
            // ----------------------------------------------
            toolModel.setRowCount(0);

            for (Object[] record : data.toolRecords) {
                toolModel.addRow(record);
            }

            statusLabel.setText(
                    data.waterRecords.size()
                    + " water record(s) | "
                    + data.toolRecords.size()
                    + " tool(s) | "
                    + data.recordedDays
                    + " recorded day(s)");
        });
    }

    // ======================================================
    // SHOW RECORD WATER USAGE FORM
    // ======================================================
    private void showWaterUsageForm() {

        JTextField plotField
                = new JTextField(18);

        JTextField dateField
                = new JTextField(18);

        JTextField litresField
                = new JTextField(18);

        dateField.setText(
                LocalDate.now().toString());

        JPanel form
                = new JPanel(new GridLayout(3, 2, 12, 12));

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        form.add(new JLabel("Garden Plot ID:"));
        form.add(plotField);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Water Used (Litres):"));
        form.add(litresField);

        while (true) {

            int choice
                    = JOptionPane.showConfirmDialog(
                            this,
                            form,
                            "Record Garden Water Usage",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String plotId
                        = plotField.getText().trim();

                LocalDate date
                        = LocalDate.parse(
                                dateField.getText().trim());

                double litres
                        = Double.parseDouble(
                                litresField.getText().trim());

                // ------------------------------------------
                // INPUT VALIDATION
                // ------------------------------------------
                if (plotId.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Garden Plot ID is required.");
                }

                if (date.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Water usage date cannot "
                            + "be in the future.");
                }

                if (!Double.isFinite(litres)
                        || litres <= 0) {

                    throw new IllegalArgumentException(
                            "Water usage must be "
                            + "a positive number.");
                }

                // ------------------------------------------
                // SAVE USING EXISTING SERVICE
                // ------------------------------------------
                runTask(() -> {

                    sustainabilityService.recordWaterUsage(
                            plotId, date, litres);

                    return true;

                }, success -> {

                    JOptionPane.showMessageDialog(
                            this,
                            "Water usage recorded successfully!");

                    loadSustainability();
                });

                return;

            } catch (DateTimeParseException ex) {

                showError(
                        "Invalid date. Use YYYY-MM-DD.");

            } catch (NumberFormatException ex) {

                showError(
                        "Enter a valid number of litres.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());
            }
        }
    }

    // ======================================================
    // BACKGROUND DATABASE TASKS
    // ======================================================
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);

        statusLabel.setText("Processing...");

        SwingWorker<T, Void> worker
                = new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground()
                    throws Exception {

                return operation.call();
            }

            @Override
            protected void done() {

                setButtonsEnabled(true);

                try {

                    T result = get();

                    onSuccess.accept(result);

                } catch (Exception ex) {

                    Throwable cause
                            = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    statusLabel.setText(
                            "Operation failed.");

                    showError(cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ======================================================
    // ENABLE AND DISABLE BUTTONS
    // ======================================================
    private void setButtonsEnabled(boolean enabled) {

        recordButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    // ======================================================
    // SHOW ERROR MESSAGES
    // ======================================================
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Sustainability Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
