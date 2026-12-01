package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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

public class MemberPanel extends JPanel {

    // APPLICATION COLORS
    private static final Color DARK_GREEN
            = new Color(25, 60, 50);

    private static final Color GREEN
            = new Color(40, 125, 89);

    private static final Color BACKGROUND
            = new Color(244, 247, 245);

    private static final Color BORDER
            = new Color(225, 233, 228);

    private static final Color MUTED_TEXT
            = new Color(90, 110, 99);

    // DATABASE ACCESS
    private final MemberDAO memberDAO
            = new MemberDAO();

    // Transactional deletion service
    private final DeletionService deletionService
            = new DeletionService();

    // SEARCH
    private final JTextField searchField
            = new JTextField(24);

    // STATUS MESSAGE
    private final JLabel statusLabel
            = new JLabel("Loading members...");

    // TABLE MODEL
    private final DefaultTableModel tableModel
            = new DefaultTableModel(
                    new String[]{
                        "Member ID",
                        "Full Name",
                        "Phone Number",
                        "Active"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 3
                    ? Boolean.class
                    : String.class;
        }
    };

    // MEMBER TABLE
    private final JTable memberTable
            = new JTable(tableModel);

    private final TableRowSorter<DefaultTableModel> sorter
            = new TableRowSorter<>(tableModel);

    // ACTION BUTTONS
    private final JButton addButton
            = new JButton("Add Member");

    private final JButton editButton
            = new JButton("Edit Member");

    private final JButton deleteButton
            = new JButton("Delete Member");

    private final JButton refreshButton
            = new JButton("Refresh");

    // CONSTRUCTOR
    public MemberPanel() {

        initializeUI();

        loadMembers();
    }

    // INITIALIZE MEMBER MANAGEMENT SCREEN
    private void initializeUI() {

        setLayout(new BorderLayout(0, 22));

        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        32, 35, 32, 35));

        // HEADER
        JPanel header
                = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JLabel heading
                = new JLabel("Member Management");

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        header.add(heading, BorderLayout.WEST);

        // REFRESH BUTTON
        styleButton(refreshButton, false);

        refreshButton.addActionListener(
                e -> loadMembers());

        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // CENTER CONTENT
        JPanel center
                = new JPanel(new BorderLayout(0, 14));

        center.setOpaque(false);

        // SEARCH BAR
        JPanel searchPanel
                = new JPanel(new BorderLayout(12, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Search Members:");

        searchLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 14));

        searchLabel.setForeground(DARK_GREEN);

        searchPanel.add(
                searchLabel, BorderLayout.WEST);

        searchPanel.add(
                searchField, BorderLayout.CENTER);

        searchField.setPreferredSize(
                new Dimension(240, 36));

        // LIVE SEARCH
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterMembers();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterMembers();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterMembers();
            }
        });

        center.add(searchPanel, BorderLayout.NORTH);

        // MEMBER TABLE STYLING
        memberTable.setRowSorter(sorter);

        memberTable.setRowHeight(34);

        memberTable.setFont(new Font(
                "SansSerif", Font.PLAIN, 13));

        memberTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        memberTable.getTableHeader()
                .setReorderingAllowed(false);

        memberTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        memberTable.setSelectionBackground(
                new Color(211, 234, 219));

        memberTable.setSelectionForeground(DARK_GREEN);

        memberTable.setGridColor(BORDER);

        memberTable.setShowVerticalLines(false);

        memberTable.setFillsViewportHeight(true);

        JScrollPane scrollPane
                = new JScrollPane(memberTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));

        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // BOTTOM ACTION AREA
        JPanel bottom
                = new JPanel(new BorderLayout(0, 12));

        bottom.setOpaque(false);

        JPanel buttonPanel
                = new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        buttonPanel.setOpaque(false);

        // BUTTON STYLING
        styleButton(addButton, true);
        styleButton(editButton, true);
        styleButton(deleteButton, false);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // BUTTON ACTIONS
        addButton.addActionListener(
                e -> showMemberDialog(null));

        editButton.addActionListener(
                e -> editSelectedMember());

        deleteButton.addActionListener(
                e -> deleteSelectedMember());

        bottom.add(buttonPanel, BorderLayout.NORTH);

        statusLabel.setForeground(MUTED_TEXT);

        statusLabel.setFont(new Font(
                "SansSerif", Font.PLAIN, 12));

        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    // STYLE ACTION BUTTONS
    private void styleButton(
            JButton button, boolean primary) {

        button.setUI(new BasicButtonUI());

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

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

    // FILTER MEMBERS BY ID, NAME OR PHONE
    private void filterMembers() {

        String search
                = searchField.getText().trim();

        if (search.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search),
                            0, 1, 2));
        }
    }

    // LOAD MEMBERS FROM MYSQL
    public void loadMembers() {

        runTask(
                memberDAO::getAllMembers,
                members -> {

                    tableModel.setRowCount(0);

                    for (Member member : members) {

                        tableModel.addRow(new Object[]{
                    member.getMemberId(),
                    member.getFullName(),
                    member.getPhoneNumber(),
                    member.isActive()
                });
                    }

                    statusLabel.setText(
                            members.size()
                            + " registered member(s).");
                });
    }

    // GET SELECTED MEMBER ID
    private String getSelectedMemberId() {

        int selectedRow
                = memberTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a member first.",
                    "No Member Selected",
                    JOptionPane.WARNING_MESSAGE);

            return null;
        }

        // Convert selected view row to model row
        int modelRow
                = memberTable.convertRowIndexToModel(
                        selectedRow);

        return tableModel.getValueAt(
                modelRow, 0).toString();
    }

    // EDIT SELECTED MEMBER
    private void editSelectedMember() {

        String memberId = getSelectedMemberId();

        if (memberId == null) {
            return;
        }

        runTask(
                () -> memberDAO.getMemberById(memberId),
                member -> {

                    if (member == null) {

                        showError(
                                "Member no longer exists. "
                                + "Please refresh the table.");

                        loadMembers();
                        return;
                    }

                    showMemberDialog(member);
                });
    }

    // ADD OR EDIT MEMBER FORM
    // FIXED: OK BUTTON NOW HANDLES SAVING DIRECTLY
    private void showMemberDialog(Member existing) {

        boolean editing = existing != null;

        JTextField idField
                = new JTextField(19);

        JTextField nameField
                = new JTextField(19);

        JTextField phoneField
                = new JTextField(19);

        JCheckBox activeBox
                = new JCheckBox("Active Member");

        activeBox.setSelected(true);

        // POPULATE FIELDS WHEN EDITING
        if (editing) {

            idField.setText(
                    existing.getMemberId());

            idField.setEditable(false);

            nameField.setText(
                    existing.getFullName());

            phoneField.setText(
                    existing.getPhoneNumber());

            activeBox.setSelected(
                    existing.isActive());
        }

        // FORM LAYOUT
        JPanel form
                = new JPanel(new GridBagLayout());

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12));

        GridBagConstraints gbc
                = new GridBagConstraints();

        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(
                form, gbc, 0, "Member ID:", idField);

        addFormRow(
                form, gbc, 1, "Full Name:", nameField);

        addFormRow(
                form, gbc, 2, "Phone Number:", phoneField);

        gbc.gridx = 1;
        gbc.gridy = 3;

        form.add(activeBox, gbc);

        String title = editing
                ? "Edit Member"
                : "Add Member";

        // SHOW FORM UNTIL VALID OR CANCELLED
        while (true) {

            int choice
                    = JOptionPane.showConfirmDialog(
                            this,
                            form,
                            title,
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE);

            // CANCEL BUTTON
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                // READ FORM VALUES
                String id
                        = idField.getText().trim();

                String name
                        = nameField.getText().trim();

                String phone
                        = phoneField.getText().trim();

                // VALIDATE MEMBER DATA
                Member member
                        = new Member(id, name, phone);

                member.setActive(
                        activeBox.isSelected());

                // SAVE MEMBER TO MYSQL
                if (editing) {

                    updateMember(member);

                } else {

                    addMember(member);
                }

                return;

            } catch (IllegalArgumentException ex) {

                // VALIDATION ERROR
                showError(ex.getMessage());

                // LOOP REOPENS THE FORM
            }
        }
    }

    // ADD FIELD TO MEMBER FORM
    private void addFormRow(
            JPanel form,
            GridBagConstraints gbc,
            int row,
            String label,
            JTextField field) {

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;

        form.add(
                new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        form.add(field, gbc);
    }

    // INSERT NEW MEMBER INTO MYSQL
    private void addMember(Member member) {

        runTask(
                () -> memberDAO.addMember(member),
                success -> {

                    if (success) {

                        showInfo(
                                "Member added successfully.");

                        loadMembers();

                    } else {

                        showError(
                                "Unable to add member.");
                    }
                });
    }

    // UPDATE EXISTING MEMBER IN MYSQL
    private void updateMember(Member member) {

        runTask(
                () -> memberDAO.updateMember(member),
                success -> {

                    if (success) {

                        showInfo(
                                "Member updated successfully.");

                        loadMembers();

                    } else {

                        showError(
                                "Member was not updated.");
                    }
                });
    }

    // DELETE SELECTED MEMBER
    private void deleteSelectedMember() {

        String memberId = getSelectedMemberId();

        if (memberId == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete member " + memberId + "?\n\n"
                + "This will also delete:\n"
                + "- All member reservations\n"
                + "- All member loan records\n"
                + "- Any active borrowing assignments\n\n"
                + "Borrowed tools will be released.\n"
                + "This action cannot be undone.",
                "Confirm Permanent Member Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        runTask(
                () -> deletionService.deleteMemberWithHistory(memberId),
                success -> {

                    if (success) {
                        showInfo(
                                "Member and related history "
                                + "deleted successfully.");
                    } else {
                        showError(
                                "Member was not found.");
                    }

                    loadMembers();
                });
    }

    // RUN DATABASE OPERATIONS IN BACKGROUND
    // PREVENTS THE GUI FROM FREEZING
    private <T> void runTask(
            Callable<T> action,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);

        statusLabel.setText("Processing...");

        SwingWorker<T, Void> worker
                = new SwingWorker<>() {

            @Override
            protected T doInBackground()
                    throws Exception {

                return action.call();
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

                    showError(
                            cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ENABLE OR DISABLE ACTION BUTTONS
    private void setButtonsEnabled(boolean enabled) {

        addButton.setEnabled(enabled);
        editButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    // DISPLAY ERROR MESSAGE
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown database error."
                        : message,
                "Member Management Error",
                JOptionPane.ERROR_MESSAGE);
    }

    // DISPLAY SUCCESS MESSAGE
    private void showInfo(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Smart Community Garden",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
