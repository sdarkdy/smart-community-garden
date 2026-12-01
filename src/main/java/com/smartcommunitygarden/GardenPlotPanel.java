package com.smartcommunitygarden;

import java.awt.*;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.plaf.basic.BasicButtonUI;

public class GardenPlotPanel extends JPanel {

    private static final Color DARK_GREEN
            = new Color(25, 60, 50);
    private static final Color GREEN
            = new Color(40, 125, 89);
    private static final Color BG
            = new Color(244, 247, 245);
    private static final Color BORDER
            = new Color(225, 233, 228);

    private final ResourceDAO dao = new ResourceDAO();
    // Transactional deletion service
    private final DeletionService deletionService
            = new DeletionService();

    private final DefaultTableModel model
            = new DefaultTableModel(
                    new String[]{
                        "Plot ID", "Name", "Size (m²)",
                        "Crop Type", "Under Maintenance"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            if (col == 2) {
                return Double.class;
            }
            if (col == 4) {
                return Boolean.class;
            }
            return String.class;
        }
    };

    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter
            = new TableRowSorter<>(model);

    private final JTextField searchField = new JTextField();

    private final JButton addButton = new JButton("Add Plot");
    private final JButton editButton = new JButton("Edit Plot");
    private final JButton deleteButton = new JButton("Delete Plot");
    private final JButton refreshButton = new JButton("Refresh");

    private final JLabel statusLabel
            = new JLabel("Loading garden plots...");

    public GardenPlotPanel() {
        buildUI();
        loadPlots();
    }

    private void buildUI() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(
                32, 35, 32, 35));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Garden Plot Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(DARK_GREEN);

        header.add(title, BorderLayout.WEST);

        styleButton(refreshButton, false);
        refreshButton.addActionListener(e -> loadPlots());
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Plots:");
        searchLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 14));
        searchLabel.setForeground(DARK_GREEN);

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        searchField.setPreferredSize(new Dimension(250, 36));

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

        table.setRowSorter(sorter);
        table.setRowHeight(35);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));

        center.add(scrollPane, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        styleButton(addButton, true);
        styleButton(editButton, true);
        styleButton(deleteButton, false);

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        addButton.addActionListener(e -> showPlotForm(null));
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        bottom.add(actions, BorderLayout.NORTH);

        statusLabel.setForeground(new Color(90, 110, 99));
        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    private void styleButton(JButton button, boolean primary) {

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

        button.setBorder(BorderFactory.createEmptyBorder(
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
                            0, 1, 3));
        }
    }

    public void loadPlots() {

        runTask(dao::getAllPlots, plots -> {

            model.setRowCount(0);

            for (GardenPlot plot : plots) {
                model.addRow(new Object[]{
                    plot.getResourceId(),
                    plot.getName(),
                    plot.getSize(),
                    plot.getCropType(),
                    plot.isUnderMaintenance()
                });
            }

            statusLabel.setText(
                    plots.size() + " garden plot(s) registered.");
        });
    }

    private String getSelectedId() {

        int selected = table.getSelectedRow();

        if (selected < 0) {
            JOptionPane.showMessageDialog(
                    this, "Please select a garden plot.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int row = table.convertRowIndexToModel(selected);
        return model.getValueAt(row, 0).toString();
    }

    private void editSelected() {

        String id = getSelectedId();
        if (id == null) {
            return;
        }

        runTask(() -> dao.getPlotById(id), plot -> {

            if (plot == null) {
                showError("Garden plot no longer exists.");
                loadPlots();
                return;
            }

            showPlotForm(plot);
        });
    }

    private void showPlotForm(GardenPlot existing) {

        boolean editing = existing != null;

        JTextField idField = new JTextField(18);
        JTextField nameField = new JTextField(18);
        JTextField sizeField = new JTextField(18);
        JTextField cropField = new JTextField(18);

        if (editing) {
            idField.setText(existing.getResourceId());
            idField.setEditable(false);

            nameField.setText(existing.getName());
            sizeField.setText(
                    Double.toString(existing.getSize()));
            cropField.setText(existing.getCropType());
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        form.add(new JLabel("Plot ID (G001):"));
        form.add(idField);

        form.add(new JLabel("Plot Name:"));
        form.add(nameField);

        form.add(new JLabel("Size (m²):"));
        form.add(sizeField);

        form.add(new JLabel("Crop Type:"));
        form.add(cropField);

        String title = editing ? "Edit Garden Plot" : "Add Garden Plot";

        while (true) {

            int choice = JOptionPane.showConfirmDialog(
                    this, form, title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String id = idField.getText().trim();

                if (!id.matches("G[0-9]{3}")) {
                    throw new IllegalArgumentException(
                            "Plot ID must use G001 format.");
                }

                double size = Double.parseDouble(
                        sizeField.getText().trim());

                GardenPlot plot = new GardenPlot(
                        id,
                        nameField.getText().trim(),
                        size,
                        cropField.getText().trim());

                // Preserve maintenance state when editing.
                if (editing) {
                    plot.setUnderMaintenance(
                            existing.isUnderMaintenance());
                }

                if (editing) {
                    runTask(() -> dao.updatePlot(plot),
                            success -> handleSave(
                                    success, "updated"));
                } else {
                    runTask(() -> dao.addPlot(plot),
                            success -> handleSave(
                                    success, "added"));
                }

                return;

            } catch (NumberFormatException ex) {
                showError("Size must be a valid number.");

            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleSave(boolean success, String action) {

        if (success) {
            JOptionPane.showMessageDialog(
                    this, "Garden plot " + action + " successfully.");
            loadPlots();
        } else {
            showError("Database operation did not change the plot.");
        }
    }

    private void deleteSelected() {

        String plotId = getSelectedId();

        if (plotId == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete garden plot " + plotId + "?\n\n"
                + "This will also delete:\n"
                + "- All plot reservations\n"
                + "- All water usage records\n"
                + "- All plot maintenance records\n\n"
                + "This action cannot be undone.",
                "Confirm Permanent Plot Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Delete the plot and its related records
        runTask(
                () -> deletionService.deletePlotWithHistory(plotId),
                success -> {

                    if (success) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Garden plot and related history "
                                + "deleted successfully.");
                    } else {
                        showError("Garden plot was not found.");
                    }

                    // Refresh the table
                    loadPlots();
                });
    }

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
                message == null ? "Unknown error." : message,
                "Garden Plot Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
