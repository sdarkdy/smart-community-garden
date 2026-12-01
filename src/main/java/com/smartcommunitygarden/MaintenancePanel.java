package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class MaintenancePanel extends JPanel {

    // APPLICATION COLORS
    private static final Color DARK_GREEN
            = new Color(25, 60, 50);

    private static final Color GREEN
            = new Color(40, 125, 89);

    private static final Color BACKGROUND
            = new Color(244, 247, 245);

    private static final Color BORDER
            = new Color(225, 233, 228);

    // EXISTING TRANSACTIONAL SERVICE
    private final MaintenanceService maintenanceService
            = new MaintenanceService();

    // TABLE MODEL
    private final DefaultTableModel model
            = new DefaultTableModel(
                    new String[]{
                        "Maintenance ID",
                        "Resource Type",
                        "Resource ID",
                        "Issue",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0
                    ? Integer.class : String.class;
        }
    };

    private final JTable table = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter
            = new TableRowSorter<>(model);

    private final JTextField searchField
            = new JTextField();

    private final JLabel statusLabel
            = new JLabel("Loading maintenance records...");

    // ACTION BUTTONS
    private final JButton reportButton
            = new JButton("Report Issue");

    private final JButton startButton
            = new JButton("Start Repair");

    private final JButton completeButton
            = new JButton("Complete Repair");

    private final JButton refreshButton
            = new JButton("Refresh");

    // CONSTRUCTOR
    public MaintenancePanel() {
        initializeUI();
        loadMaintenance();
    }

    // INITIALIZE MAINTENANCE SCREEN
    private void initializeUI() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        32, 35, 32, 35));

        // HEADER
        JPanel header
                = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JLabel heading
                = new JLabel("Maintenance Management");

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        header.add(heading, BorderLayout.WEST);

        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadMaintenance());

        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // CENTER: SEARCH + TABLE
        JPanel center
                = new JPanel(new BorderLayout(0, 15));

        center.setOpaque(false);

        JPanel searchPanel
                = new JPanel(new BorderLayout(12, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Search Maintenance:");

        searchLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 14));

        searchLabel.setForeground(DARK_GREEN);

        searchPanel.add(
                searchLabel, BorderLayout.WEST);

        searchPanel.add(
                searchField, BorderLayout.CENTER);

        searchField.setPreferredSize(
                new Dimension(250, 36));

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

        center.add(searchPanel, BorderLayout.NORTH);

        // TABLE STYLING
        table.setRowSorter(sorter);
        table.setRowHeight(35);

        table.setFont(new Font(
                "SansSerif", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        table.getTableHeader().setReorderingAllowed(false);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setSelectionBackground(
                new Color(211, 234, 219));

        table.setSelectionForeground(DARK_GREEN);

        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);

        table.getColumnModel().getColumn(3)
                .setPreferredWidth(240);

        JScrollPane scrollPane
                = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));

        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // ACTION BUTTONS
        JPanel bottom
                = new JPanel(new BorderLayout(0, 12));

        bottom.setOpaque(false);

        JPanel actions
                = new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        actions.setOpaque(false);

        styleButton(reportButton, true);
        styleButton(startButton, false);
        styleButton(completeButton, false);

        actions.add(reportButton);
        actions.add(startButton);
        actions.add(completeButton);

        reportButton.addActionListener(
                e -> showReportForm());

        startButton.addActionListener(
                e -> startSelectedRepair());

        completeButton.addActionListener(
                e -> completeSelectedRepair());

        bottom.add(actions, BorderLayout.NORTH);

        statusLabel.setForeground(
                new Color(90, 110, 99));

        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    // STYLE BUTTONS
    private void styleButton(
            JButton button, boolean primary) {

        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBackground(primary
                ? GREEN : new Color(222, 237, 226));

        button.setForeground(primary
                ? Color.WHITE : DARK_GREEN);

        button.setFont(new Font(
                "SansSerif", Font.BOLD, 13));

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));
    }

    // SEARCH MAINTENANCE RECORDS
    private void filterRecords() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search)));
        }
    }

    // LOAD RECORDS FROM MYSQL
    public void loadMaintenance() {

        runTask(() -> {

            ArrayList<Object[]> records
                    = new ArrayList<>();

            String sql = """
                SELECT maintenance_id,
                       resource_type,
                       resource_id,
                       issue_description,
                       status
                FROM maintenance
                ORDER BY maintenance_id DESC
                """;

            try (Connection conn
                    = DatabaseConnection.getConnection(); PreparedStatement ps
                    = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    records.add(new Object[]{
                        rs.getInt("maintenance_id"),
                        rs.getString("resource_type"),
                        rs.getString("resource_id"),
                        rs.getString("issue_description"),
                        rs.getString("status")
                    });
                }
            }

            return records;

        }, records -> {

            model.setRowCount(0);

            for (Object[] record : records) {
                model.addRow(record);
            }

            statusLabel.setText(
                    records.size()
                    + " maintenance record(s).");
        });
    }

    // REPORT NEW ISSUE
    private void showReportForm() {

        // RESOURCE TYPE
        JComboBox<String> resourceType
                = new JComboBox<>(
                        new String[]{"Tool", "Plot"});

        resourceType.setPreferredSize(
                new Dimension(260, 34));

        // RESOURCE ID
        JTextField resourceId
                = new JTextField(20);

        resourceId.setPreferredSize(
                new Dimension(260, 34));

        // ISSUE DESCRIPTION
        JTextArea issueArea
                = new JTextArea(4, 20);

        issueArea.setLineWrap(true);
        issueArea.setWrapStyleWord(true);

        issueArea.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        issueArea.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 10, 8, 10));

        JScrollPane issueScroll
                = new JScrollPane(issueArea);

        issueScroll.setPreferredSize(
                new Dimension(260, 100));

        issueScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 205, 195)));

        // FORM PANEL
        JPanel form = new JPanel(
                new java.awt.GridBagLayout());

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 18, 16, 18));

        java.awt.GridBagConstraints gbc
                = new java.awt.GridBagConstraints();

        gbc.insets
                = new java.awt.Insets(8, 8, 8, 8);

        gbc.anchor
                = java.awt.GridBagConstraints.WEST;

        gbc.fill
                = java.awt.GridBagConstraints.HORIZONTAL;

        // ROW 1 - RESOURCE TYPE
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;

        form.add(
                new JLabel("Resource Type:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        form.add(resourceType, gbc);

        // ROW 2 - RESOURCE ID
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        form.add(
                new JLabel("Resource ID:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        form.add(resourceId, gbc);

        // ROW 3 - ISSUE DESCRIPTION
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor
                = java.awt.GridBagConstraints.NORTHWEST;

        form.add(
                new JLabel("Issue Description:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill
                = java.awt.GridBagConstraints.BOTH;

        form.add(issueScroll, gbc);

        // SHOW DIALOG
        while (true) {

            int choice
                    = JOptionPane.showConfirmDialog(
                            this,
                            form,
                            "Report Maintenance Issue",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            String type
                    = (String) resourceType.getSelectedItem();

            String id
                    = resourceId.getText().trim();

            String issue
                    = issueArea.getText().trim();

            // VALIDATE INPUT
            if (id.isEmpty()) {
                showError("Resource ID is required.");
                continue;
            }

            if (issue.isEmpty()) {
                showError("Please describe the issue.");
                continue;
            }

            // MATCH MYSQL VARCHAR(255)
            if (issue.length() > 255) {
                showError(
                        "Issue description cannot exceed "
                        + "255 characters.");
                continue;
            }

            // USE EXISTING MAINTENANCE SERVICE
            runTask(
                    () -> maintenanceService.reportMaintenance(
                            type, id, issue),
                    maintenanceId -> {

                        JOptionPane.showMessageDialog(
                                this,
                                "Maintenance issue reported!\n"
                                + "Maintenance ID: "
                                + maintenanceId);

                        loadMaintenance();
                    });

            return;
        }
    }

    // SELECTED MAINTENANCE RECORD ID
    private Integer getSelectedMaintenanceId() {

        int selected = table.getSelectedRow();

        if (selected < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a maintenance record.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);

            return null;
        }

        int row = table.convertRowIndexToModel(selected);

        return (Integer) model.getValueAt(row, 0);
    }

    // START SELECTED REPAIR
    private void startSelectedRepair() {

        Integer maintenanceId
                = getSelectedMaintenanceId();

        if (maintenanceId == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Start repair for maintenance #"
                + maintenanceId + "?",
                "Start Repair",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // EXISTING SERVICE VALIDATES STATUS TRANSITIONS
        runTask(
                () -> maintenanceService
                        .startRepair(maintenanceId),
                success -> {

                    if (success) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Repair started successfully.");
                    } else {
                        showError(
                                "Could not start this repair.");
                    }

                    loadMaintenance();
                });
    }

    // COMPLETE SELECTED REPAIR
    private void completeSelectedRepair() {

        Integer maintenanceId
                = getSelectedMaintenanceId();

        if (maintenanceId == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark maintenance #"
                + maintenanceId
                + " as completed?",
                "Complete Repair",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // EXISTING SERVICE UPDATES RESOURCE AVAILABILITY
        runTask(
                () -> maintenanceService.completeMaintenance(
                        maintenanceId, LocalDate.now()),
                success -> {

                    if (success) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Repair completed successfully.");
                    } else {
                        showError(
                                "Could not complete this repair.");
                    }

                    loadMaintenance();
                });
    }

    // BACKGROUND DATABASE OPERATIONS
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);
        statusLabel.setText("Processing...");

        SwingWorker<T, Void> worker
                = new SwingWorker<>() {

            @Override
            protected T doInBackground()
                    throws Exception {
                return operation.call();
            }

            @Override
            protected void done() {

                setButtonsEnabled(true);

                try {
                    onSuccess.accept(get());

                } catch (Exception ex) {

                    Throwable cause
                            = ex.getCause() != null
                            ? ex.getCause() : ex;

                    statusLabel.setText("Operation failed.");

                    showError(cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ENABLE / DISABLE BUTTONS
    private void setButtonsEnabled(boolean enabled) {

        reportButton.setEnabled(enabled);
        startButton.setEnabled(enabled);
        completeButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    // DISPLAY ERROR MESSAGE
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Maintenance Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
