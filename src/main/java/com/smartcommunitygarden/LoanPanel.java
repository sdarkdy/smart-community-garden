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
import java.sql.SQLException;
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

public class LoanPanel extends JPanel {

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
    private final LoanService loanService
            = new LoanService();

    // LOAN TABLE
    private final DefaultTableModel model
            = new DefaultTableModel(
                    new String[]{
                        "Loan ID",
                        "Member ID",
                        "Tool ID",
                        "Loan Date",
                        "Due Date",
                        "Return Date",
                        "Status",
                        "Overdue"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column == 0) {
                return Integer.class;
            }

            if (column == 7) {
                return Boolean.class;
            }

            return String.class;
        }
    };

    private final JTable table = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter
            = new TableRowSorter<>(model);

    private final JTextField searchField
            = new JTextField();

    // ACTION BUTTONS
    private final JButton borrowButton
            = new JButton("Borrow Tool");

    private final JButton returnButton
            = new JButton("Return Tool");

    private final JButton refreshButton
            = new JButton("Refresh");

    private final JLabel statusLabel
            = new JLabel("Loading equipment loans...");

    // CONSTRUCTOR
    public LoanPanel() {
        initializeUI();
        loadLoans();
    }

    // INITIALIZE GUI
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
                = new JLabel("Equipment Loans & Returns");

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        header.add(heading, BorderLayout.WEST);

        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadLoans());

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
                = new JLabel("Search Loans:");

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

        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        table.getColumnModel().getColumn(0)
                .setPreferredWidth(80);

        table.getColumnModel().getColumn(1)
                .setPreferredWidth(95);

        table.getColumnModel().getColumn(2)
                .setPreferredWidth(95);

        table.getColumnModel().getColumn(3)
                .setPreferredWidth(110);

        table.getColumnModel().getColumn(4)
                .setPreferredWidth(110);

        table.getColumnModel().getColumn(5)
                .setPreferredWidth(115);

        table.getColumnModel().getColumn(6)
                .setPreferredWidth(100);

        table.getColumnModel().getColumn(7)
                .setPreferredWidth(75);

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

        styleButton(borrowButton, true);
        styleButton(returnButton, false);

        actions.add(borrowButton);
        actions.add(returnButton);

        borrowButton.addActionListener(
                e -> showBorrowForm());

        returnButton.addActionListener(
                e -> returnSelectedTool());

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

    // FILTER LOAN TABLE
    private void applySearch() {

        String text = searchField.getText().trim();

        if (text.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        sorter.setRowFilter(
                RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(text)));
    }

    // LOAD LOAN RECORDS FROM MYSQL
    public void loadLoans() {

        runTask(() -> {

            ArrayList<Object[]> records
                    = new ArrayList<>();

            String sql = """
                SELECT loan_id, member_id, tool_id,
                       loan_date, due_date,
                       return_date, status
                FROM loans
                ORDER BY loan_id DESC
                """;

            try (Connection conn
                    = DatabaseConnection.getConnection(); PreparedStatement ps
                    = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    LocalDate dueDate
                            = rs.getDate("due_date").toLocalDate();

                    String status
                            = rs.getString("status");

                    java.sql.Date returned
                            = rs.getDate("return_date");

                    boolean overdue
                            = "Active".equals(status)
                            && LocalDate.now().isAfter(dueDate);

                    records.add(new Object[]{
                        rs.getInt("loan_id"),
                        rs.getString("member_id"),
                        rs.getString("tool_id"),
                        rs.getDate("loan_date").toString(),
                        dueDate.toString(),
                        returned == null
                        ? ""
                        : returned.toString(),
                        status,
                        overdue
                    });
                }
            }

            return records;

        }, records -> {

            model.setRowCount(0);

            int active = 0;
            int overdue = 0;

            for (Object[] record : records) {

                model.addRow(record);

                if ("Active".equals(record[6])) {
                    active++;
                }

                if (Boolean.TRUE.equals(record[7])) {
                    overdue++;
                }
            }

            statusLabel.setText(
                    records.size() + " total loan(s) | "
                    + active + " active | "
                    + overdue + " overdue");
        });
    }

    // DISPLAY BORROW TOOL FORM
    private void showBorrowForm() {

        JTextField memberField
                = new JTextField(18);

        JTextField toolField
                = new JTextField(18);

        JTextField loanDateField
                = new JTextField(18);

        JTextField dueDateField
                = new JTextField(18);

        loanDateField.setText(
                LocalDate.now().toString());

        dueDateField.setText(
                LocalDate.now().plusDays(7).toString());

        JPanel form
                = new JPanel(new GridLayout(4, 2, 10, 12));

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        form.add(new JLabel("Member ID (M001):"));
        form.add(memberField);

        form.add(new JLabel("Tool ID (T001):"));
        form.add(toolField);

        form.add(new JLabel("Loan Date (YYYY-MM-DD):"));
        form.add(loanDateField);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        form.add(dueDateField);

        while (true) {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Borrow Gardening Tool",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String memberId
                        = memberField.getText().trim();

                String toolId
                        = toolField.getText().trim();

                LocalDate loanDate
                        = LocalDate.parse(
                                loanDateField.getText().trim());

                LocalDate dueDate
                        = LocalDate.parse(
                                dueDateField.getText().trim());

                // Validate IDs and loan dates
                new Loan(
                        0,
                        memberId,
                        toolId,
                        loanDate,
                        dueDate);

                // Prevent future-dated checkouts
                if (loanDate.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Loan date cannot be in the future.");
                }

                // Use transactional LoanService
                runTask(
                        () -> loanService.borrowTool(
                                memberId,
                                toolId,
                                loanDate,
                                dueDate),
                        loanId -> {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Tool borrowed successfully!\n"
                                    + "Loan ID: " + loanId);

                            loadLoans();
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

    // RETURN SELECTED TOOL
    private void returnSelectedTool() {

        int selected = table.getSelectedRow();

        if (selected < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a loan to return.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        int row
                = table.convertRowIndexToModel(selected);

        int loanId = (Integer) model.getValueAt(row, 0);

        String status
                = (String) model.getValueAt(row, 6);

        if (!"Active".equals(status)) {
            showError(
                    "Only active loans can be returned.");
            return;
        }

        JTextField dateField
                = new JTextField(
                        LocalDate.now().toString(), 14);

        JPanel form = new JPanel(
                new GridLayout(1, 2, 10, 10));

        form.add(new JLabel("Return Date:"));
        form.add(dateField);

        while (true) {

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Return Tool - Loan #" + loanId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (confirm != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                LocalDate returnDate
                        = LocalDate.parse(
                                dateField.getText().trim());

                if (returnDate.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Return date cannot be in the future.");
                }

                int response
                        = JOptionPane.showConfirmDialog(
                                this,
                                "Confirm return for loan #"
                                + loanId + "?",
                                "Confirm Return",
                                JOptionPane.YES_NO_OPTION);

                if (response != JOptionPane.YES_OPTION) {
                    return;
                }

                runTask(
                        () -> loanService.returnTool(
                                loanId, returnDate),
                        success -> {

                            if (success) {

                                JOptionPane.showMessageDialog(
                                        this,
                                        "Tool returned successfully.");

                                loadLoans();

                            } else {
                                showError(
                                        "Unable to return tool.");
                            }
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

    // RUN DATABASE ACTIONS IN BACKGROUND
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

                    statusLabel.setText(
                            "Operation failed.");

                    showError(cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ENABLE OR DISABLE BUTTONS
    private void setButtonsEnabled(boolean enabled) {

        borrowButton.setEnabled(enabled);
        returnButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    // DISPLAY ERRORS
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Equipment Loan Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
