package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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

public class GardeningToolPanel extends JPanel {

    private static final Color DARK_GREEN
            = new Color(25, 60, 50);

    private static final Color GREEN
            = new Color(40, 125, 89);

    private static final Color BACKGROUND
            = new Color(244, 247, 245);

    private static final Color BORDER
            = new Color(225, 233, 228);

    private final ResourceDAO dao = new ResourceDAO();

    // TRANSACTIONAL DELETION SERVICE
    private final DeletionService deletionService
            = new DeletionService();

    private final DefaultTableModel model
            = new DefaultTableModel(
                    new String[]{
                        "Tool ID",
                        "Name",
                        "Tool Type",
                        "Borrowed",
                        "Maintenance",
                        "Usage Count"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            if (col == 3 || col == 4) {
                return Boolean.class;
            }

            if (col == 5) {
                return Integer.class;
            }

            return String.class;
        }
    };

    private final JTable table = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter
            = new TableRowSorter<>(model);

    private final JTextField searchField
            = new JTextField();

    private final JButton addButton
            = new JButton("Add Tool");

    private final JButton editButton
            = new JButton("Edit Tool");

    private final JButton deleteButton
            = new JButton("Delete Tool");

    private final JButton refreshButton
            = new JButton("Refresh");

    private final JLabel statusLabel
            = new JLabel("Loading gardening tools...");

    public GardeningToolPanel() {
        initializeUI();
        loadTools();
    }

    private void initializeUI() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        32, 35, 32, 35));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading
                = new JLabel("Gardening Tool Management");

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        header.add(heading, BorderLayout.WEST);

        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadTools());

        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // SEARCH AND TABLE
        JPanel center
                = new JPanel(new BorderLayout(0, 15));

        center.setOpaque(false);

        JPanel searchPanel
                = new JPanel(new BorderLayout(12, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Search Tools:");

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
                applySearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearch();
            }
        });

        center.add(searchPanel, BorderLayout.NORTH);

        // TABLE CONFIGURATION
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

        styleButton(addButton, true);
        styleButton(editButton, true);
        styleButton(deleteButton, false);

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        addButton.addActionListener(
                e -> showToolForm(null));

        editButton.addActionListener(
                e -> editSelected());

        deleteButton.addActionListener(
                e -> deleteSelected());

        bottom.add(actions, BorderLayout.NORTH);

        statusLabel.setForeground(
                new Color(90, 110, 99));

        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    private void styleButton(
            JButton button, boolean primary) {

        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBackground(primary
                ? GREEN
                : new Color(222, 237, 226));

        button.setForeground(primary
                ? Color.WHITE
                : DARK_GREEN);

        button.setFont(new Font(
                "SansSerif", Font.BOLD, 13));

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));
    }

    private void applySearch() {

        String term = searchField.getText().trim();

        if (term.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(term),
                            0, 1, 2));
        }
    }

    // LOAD TOOLS FROM MYSQL
    public void loadTools() {

        runTask(dao::getAllTools, tools -> {

            model.setRowCount(0);

            for (GardeningTool tool : tools) {

                model.addRow(new Object[]{
                    tool.getResourceId(),
                    tool.getName(),
                    tool.getToolType(),
                    tool.isBorrowed(),
                    tool.isUnderMaintenance(),
                    tool.getUsageCount()
                });
            }

            statusLabel.setText(
                    tools.size()
                    + " gardening tool(s) registered.");
        });
    }

    private String getSelectedId() {

        int selected = table.getSelectedRow();

        if (selected < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a gardening tool.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);

            return null;
        }

        int row
                = table.convertRowIndexToModel(selected);

        return model.getValueAt(row, 0).toString();
    }

    // EDIT SELECTED TOOL
    private void editSelected() {

        String id = getSelectedId();

        if (id == null) {
            return;
        }

        runTask(() -> dao.getToolById(id), tool -> {

            if (tool == null) {
                showError("Gardening tool no longer exists.");
                loadTools();
                return;
            }

            showToolForm(tool);
        });
    }

    // ADD / EDIT FORM
    private void showToolForm(GardeningTool existing) {

        boolean editing = existing != null;

        JTextField idField = new JTextField(18);
        JTextField nameField = new JTextField(18);
        JTextField typeField = new JTextField(18);

        if (editing) {

            idField.setText(existing.getResourceId());
            idField.setEditable(false);

            nameField.setText(existing.getName());
            typeField.setText(existing.getToolType());
        }

        JPanel form
                = new JPanel(new GridLayout(3, 2, 10, 12));

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        form.add(new JLabel("Tool ID (T001):"));
        form.add(idField);

        form.add(new JLabel("Tool Name:"));
        form.add(nameField);

        form.add(new JLabel("Tool Type:"));
        form.add(typeField);

        String title = editing
                ? "Edit Gardening Tool"
                : "Add Gardening Tool";

        while (true) {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String type = typeField.getText().trim();

                if (!id.matches("T[0-9]{3}")) {
                    throw new IllegalArgumentException(
                            "Tool ID must use T001 format.");
                }

                // Reuse model validation
                GardeningTool tool
                        = new GardeningTool(id, name, type);

                if (editing) {

                    // Only update descriptive fields.
                    // Do not overwrite live borrowed,
                    // maintenance or usage-count values.
                    runTask(
                            () -> updateToolDetails(
                                    id,
                                    tool.getName(),
                                    tool.getToolType()),
                            success -> handleSave(
                                    success, "updated"));

                } else {

                    runTask(
                            () -> dao.addTool(tool),
                            success -> handleSave(
                                    success, "added"));
                }

                return;

            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // SAFE METADATA-ONLY UPDATE
    private boolean updateToolDetails(
            String id,
            String name,
            String toolType) throws SQLException {

        String sql = """
            UPDATE gardeningtools
            SET name = ?, tool_type = ?
            WHERE tool_id = ?
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, toolType);
            ps.setString(3, id);

            return ps.executeUpdate() == 1;
        }
    }

    private void handleSave(
            boolean success, String action) {

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gardening tool " + action
                    + " successfully.");

            loadTools();

        } else {
            showError(
                    "Database operation did not change the tool.");
        }
    }

    // DELETE SELECTED TOOL
    private void deleteSelected() {

        // Get selected gardening tool ID
        String toolId = getSelectedId();

        if (toolId == null) {
            return;
        }

        // Confirm permanent deletion
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete gardening tool " + toolId + "?\n\n"
                + "This will also delete:\n"
                + "- All equipment loan history\n"
                + "- All maintenance records\n\n"
                + "This action cannot be undone.",
                "Confirm Permanent Tool Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Delete tool and related records using a transaction
        runTask(
                () -> deletionService.deleteToolWithHistory(toolId),
                success -> {

                    if (success) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Gardening tool and related history "
                                + "deleted successfully.");

                    } else {

                        showError(
                                "Gardening tool was not found.");
                    }

                    // Refresh gardening tools table
                    loadTools();
                });
    }

    // PRESERVE LOAN AND MAINTENANCE HISTORY
    private boolean deleteToolSafely(String toolId)
            throws SQLException {

        String sql = """
            DELETE FROM gardeningtools
            WHERE tool_id = ?
              AND borrowed = FALSE
              AND under_maintenance = FALSE
              AND NOT EXISTS (
                  SELECT 1 FROM loans
                  WHERE loans.tool_id = gardeningtools.tool_id
              )
              AND NOT EXISTS (
                  SELECT 1 FROM maintenance
                  WHERE maintenance.resource_type = 'Tool'
                    AND maintenance.resource_id =
                        gardeningtools.tool_id
              )
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setString(1, toolId);

            return ps.executeUpdate() == 1;
        }
    }

    // EXECUTE DATABASE WORK IN BACKGROUND
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);
        statusLabel.setText("Processing...");

        SwingWorker<T, Void> worker = new SwingWorker<>() {

            @Override
            protected T doInBackground() throws Exception {
                return operation.call();
            }

            @Override
            protected void done() {

                setButtonsEnabled(true);

                try {
                    onSuccess.accept(get());

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause() : ex;

                    statusLabel.setText("Operation failed.");

                    showError(cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {

        addButton.setEnabled(enabled);
        editButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Gardening Tool Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
