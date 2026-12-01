package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

public class ReservationPanel extends JPanel {

    // APPLICATION COLORS
    private static final Color DARK_GREEN
            = new Color(25, 60, 50);

    private static final Color GREEN
            = new Color(40, 125, 89);

    private static final Color BACKGROUND
            = new Color(244, 247, 245);

    private static final Color BORDER
            = new Color(225, 233, 228);

    // DATABASE SERVICE
    private final ReservationService reservationService
            = new ReservationService();

    // TABLE MODEL
    private final DefaultTableModel model
            = new DefaultTableModel(
                    new String[]{
                        "Reservation ID",
                        "Member ID",
                        "Plot ID",
                        "Start Date",
                        "End Date",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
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

    // ACTION BUTTONS
    private final JButton addButton
            = new JButton("New Reservation");

    private final JButton cancelButton
            = new JButton("Cancel Reservation");

    private final JButton refreshButton
            = new JButton("Refresh");

    private final JLabel statusLabel
            = new JLabel("Loading reservations...");

    // CONSTRUCTOR
    public ReservationPanel() {
        initializeUI();
        loadReservations();
    }

    // INITIALIZE USER INTERFACE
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
                = new JLabel("Reservation Management");

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        header.add(heading, BorderLayout.WEST);

        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadReservations());

        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // CENTER AREA
        JPanel center
                = new JPanel(new BorderLayout(0, 15));

        center.setOpaque(false);

        // SEARCH
        JPanel searchPanel
                = new JPanel(new BorderLayout(12, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Search Reservations:");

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

        JScrollPane scrollPane
                = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));

        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // BOTTOM ACTION BUTTONS
        JPanel bottom
                = new JPanel(new BorderLayout(0, 12));

        bottom.setOpaque(false);

        JPanel actions
                = new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        actions.setOpaque(false);

        styleButton(addButton, true);
        styleButton(cancelButton, false);

        actions.add(addButton);
        actions.add(cancelButton);

        addButton.addActionListener(
                e -> showReservationForm());

        cancelButton.addActionListener(
                e -> cancelSelectedReservation());

        bottom.add(actions, BorderLayout.NORTH);

        statusLabel.setForeground(
                new Color(90, 110, 99));

        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    // BUTTON APPEARANCE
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

    // SEARCH RESERVATION TABLE
    private void applySearch() {

        String term = searchField.getText().trim();

        if (term.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(term),
                            1, 2, 3, 4, 5));
        }
    }

    // LOAD RESERVATIONS FROM MYSQL
    public void loadReservations() {

        runTask(() -> {

            java.util.ArrayList<Object[]> records
                    = new java.util.ArrayList<>();

            String sql = """
                SELECT reservation_id, member_id, plot_id,
                       start_date, end_date, status
                FROM reservations
                ORDER BY reservation_id DESC
                """;

            try (Connection conn
                    = DatabaseConnection.getConnection(); PreparedStatement ps
                    = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new Object[]{
                        rs.getInt("reservation_id"),
                        rs.getString("member_id"),
                        rs.getString("plot_id"),
                        rs.getDate("start_date").toString(),
                        rs.getDate("end_date").toString(),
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
                    + " reservation(s) registered.");
        });
    }

    // NEW RESERVATION FORM
    private void showReservationForm() {

        JTextField memberField
                = new JTextField(18);

        JTextField plotField
                = new JTextField(18);

        JTextField startField
                = new JTextField(18);

        JTextField endField
                = new JTextField(18);

        startField.setText(
                LocalDate.now().toString());

        endField.setText(
                LocalDate.now().plusDays(7).toString());

        JPanel form
                = new JPanel(new GridLayout(4, 2, 10, 12));

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        form.add(new JLabel("Member ID (M001):"));
        form.add(memberField);

        form.add(new JLabel("Plot ID (G001):"));
        form.add(plotField);

        form.add(new JLabel("Start Date (YYYY-MM-DD):"));
        form.add(startField);

        form.add(new JLabel("End Date (YYYY-MM-DD):"));
        form.add(endField);

        while (true) {

            int choice
                    = JOptionPane.showConfirmDialog(
                            this,
                            form,
                            "Create Garden Plot Reservation",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                String memberId
                        = memberField.getText().trim();

                String plotId
                        = plotField.getText().trim();

                LocalDate startDate
                        = LocalDate.parse(
                                startField.getText().trim());

                LocalDate endDate
                        = LocalDate.parse(
                                endField.getText().trim());

                // Validate IDs and dates
                new Reservation(
                        0, memberId, plotId,
                        startDate, endDate, "Active");

                // Prevent new bookings in the past
                if (startDate.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Start date cannot be in the past.");
                }

                // Use existing transactional reservation service
                runTask(
                        () -> reservationService
                                .createReservation(
                                        memberId,
                                        plotId,
                                        startDate,
                                        endDate),
                        reservationId -> {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Reservation created successfully!\n"
                                    + "Reservation ID: "
                                    + reservationId);

                            loadReservations();
                        });

                return;

            } catch (DateTimeParseException e) {
                showError(
                        "Invalid date format. Use YYYY-MM-DD.");

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    // GET SELECTED RESERVATION ID
    private Integer getSelectedReservationId() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a reservation.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);

            return null;
        }

        int modelRow
                = table.convertRowIndexToModel(selectedRow);

        return (Integer) model.getValueAt(modelRow, 0);
    }

    // CANCEL SELECTED RESERVATION
    private void cancelSelectedReservation() {

        Integer reservationId
                = getSelectedReservationId();

        if (reservationId == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel reservation #" + reservationId + "?\n"
                + "The reservation will remain in history.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        runTask(
                () -> cancelReservation(reservationId),
                success -> {

                    if (success) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Reservation cancelled successfully.");

                        loadReservations();

                    } else {
                        showError(
                                "Reservation is not active "
                                + "or no longer exists.");

                        loadReservations();
                    }
                });
    }

    // ATOMIC DATABASE CANCELLATION
    private boolean cancelReservation(int reservationId)
            throws SQLException {

        String sql = """
            UPDATE reservations
            SET status = 'Cancelled'
            WHERE reservation_id = ?
              AND status = 'Active'
            """;

        try (Connection conn
                = DatabaseConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);

            return ps.executeUpdate() == 1;
        }
    }

    // BACKGROUND DATABASE TASKS
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);
        statusLabel.setText("Processing...");

        SwingWorker<T, Void> worker
                = new SwingWorker<>() {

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

    private void setButtonsEnabled(boolean enabled) {

        addButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Reservation Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
