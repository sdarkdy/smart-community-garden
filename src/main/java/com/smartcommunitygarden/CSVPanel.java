package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import java.io.File;
import java.nio.file.Path;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;

public class CSVPanel extends JPanel {

    // =====================================================
    // APPLICATION COLORS
    // =====================================================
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

    // =====================================================
    // CSV SERVICE
    // =====================================================
    private final CSVService csvService
            = new CSVService();

    // =====================================================
    // ACTION BUTTONS
    // =====================================================
    private final JButton exportMembersButton
            = new JButton("Export Members");

    private final JButton exportPlotsButton
            = new JButton("Export Garden Plots");

    private final JButton exportToolsButton
            = new JButton("Export Gardening Tools");

    private final JButton importMembersButton
            = new JButton("Import Members");

    private final JButton importPlotsButton
            = new JButton("Import Garden Plots");

    private final JButton importToolsButton
            = new JButton("Import Gardening Tools");

    // =====================================================
    // STATUS COMPONENTS
    // =====================================================
    private final JLabel statusLabel
            = new JLabel("Ready for CSV operations.");

    private final JTextArea activityLog
            = new JTextArea();

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    public CSVPanel() {

        initializeUI();
    }

    // =====================================================
    // INITIALIZE USER INTERFACE
    // =====================================================
    private void initializeUI() {

        setLayout(new BorderLayout(0, 22));

        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 34, 28, 34));

        // -------------------------------------------------
        // HEADER
        // -------------------------------------------------
        JPanel header
                = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new BoxLayout(
                        headingPanel,
                        BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        JLabel heading
                = new JLabel("CSV Import / Export");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 27));

        heading.setForeground(DARK_GREEN);

        JLabel subtitle = new JLabel(
                "Import or export members, garden plots, and gardening tools using CSV files");

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        subtitle.setForeground(MUTED_TEXT);

        headingPanel.add(heading);

        headingPanel.add(
                Box.createVerticalStrut(8));

        headingPanel.add(subtitle);

        header.add(
                headingPanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // -------------------------------------------------
        // MAIN CONTENT
        // -------------------------------------------------
        JPanel center
                = new JPanel(new BorderLayout(0, 20));

        center.setOpaque(false);

        // -------------------------------------------------
        // IMPORT AND EXPORT CARDS
        // -------------------------------------------------
        // GridLayout creates two equal-width cards.
        JPanel operations
                = new JPanel(new GridLayout(1, 2, 20, 0));

        operations.setOpaque(false);

        operations.add(createExportCard());

        operations.add(createImportCard());

        center.add(
                operations, BorderLayout.NORTH);

        // -------------------------------------------------
        // OPERATION HISTORY CARD
        // -------------------------------------------------
        JPanel logCard
                = new JPanel(new BorderLayout(0, 12));

        logCard.setBackground(Color.WHITE);

        logCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                20, 22, 20, 22)));

        JLabel logTitle
                = new JLabel("Operation History");

        logTitle.setFont(
                new Font("SansSerif", Font.BOLD, 17));

        logTitle.setForeground(DARK_GREEN);

        logCard.add(
                logTitle, BorderLayout.NORTH);

        // -------------------------------------------------
        // OPERATION HISTORY TEXT AREA
        // -------------------------------------------------
        activityLog.setEditable(false);

        activityLog.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        activityLog.setBackground(
                new Color(250, 252, 250));

        activityLog.setForeground(DARK_GREEN);

        activityLog.setLineWrap(true);
        activityLog.setWrapStyleWord(true);

        activityLog.setText(
                "CSV Management initialized.\n"
                + "Choose an import or export operation.\n");

        JScrollPane logScroll
                = new JScrollPane(activityLog);

        logScroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        logCard.add(
                logScroll, BorderLayout.CENTER);

        center.add(
                logCard, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // -------------------------------------------------
        // STATUS FOOTER
        // -------------------------------------------------
        statusLabel.setForeground(MUTED_TEXT);

        statusLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        add(statusLabel, BorderLayout.SOUTH);
    }

    // =====================================================
    // CREATE EXPORT CARD
    // =====================================================
    private JPanel createExportCard() {

        JPanel card = createCard();

        // -------------------------------------------------
        // CARD HEADER
        // -------------------------------------------------
        JPanel header = createCardHeader(
                "Export Database Records",
                "<html>"
                + "Save your garden data as CSV files "
                + "for reporting and backup purposes."
                + "</html>");

        card.add(header, BorderLayout.NORTH);

        // -------------------------------------------------
        // EXPORT BUTTON CONTAINER
        // -------------------------------------------------
        // Three equal rows give all export buttons
        // exactly the same dimensions.
        JPanel buttons
                = new JPanel(new GridLayout(3, 1, 0, 12));

        buttons.setOpaque(false);

        styleButton(exportMembersButton);

        styleButton(exportPlotsButton);

        styleButton(exportToolsButton);

        buttons.add(exportMembersButton);
        buttons.add(exportPlotsButton);
        buttons.add(exportToolsButton);

        // -------------------------------------------------
        // EXPORT BUTTON ACTIONS
        // -------------------------------------------------
        exportMembersButton.addActionListener(
                e -> exportFile(
                        "members.csv",
                        "Members",
                        csvService::exportMembers));

        exportPlotsButton.addActionListener(
                e -> exportFile(
                        "garden_plots.csv",
                        "Garden Plots",
                        csvService::exportPlots));

        exportToolsButton.addActionListener(
                e -> exportFile(
                        "gardening_tools.csv",
                        "Gardening Tools",
                        csvService::exportTools));

        card.add(buttons, BorderLayout.CENTER);

        return card;
    }

    // =====================================================
    // CREATE IMPORT CARD
    // =====================================================
    private JPanel createImportCard() {
        JPanel card = createCard();
        JPanel header = createCardHeader(
                "Import Database Records",
                "<html>Import members, plots, or tools from CSV.<br>"
                + "New IDs are inserted and existing IDs updated.<br>"
                + "Errors roll back the entire import.</html>");
        card.add(header, BorderLayout.NORTH);

        // Same layout and sizes as the three export buttons.
        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 12));
        buttons.setOpaque(false);
        styleButton(importMembersButton);
        styleButton(importPlotsButton);
        styleButton(importToolsButton);
        buttons.add(importMembersButton);
        buttons.add(importPlotsButton);
        buttons.add(importToolsButton);

        importMembersButton.addActionListener(
                e -> importFile("Members", csvService::importMembers));
        importPlotsButton.addActionListener(
                e -> importFile("Garden Plots", csvService::importPlots));
        importToolsButton.addActionListener(
                e -> importFile("Gardening Tools", csvService::importTools));

        card.add(buttons, BorderLayout.CENTER);
        return card;
    }

    // =====================================================
    // CREATE CARD HEADER
    // =====================================================
    private JPanel createCardHeader(
            String title,
            String description) {

        JPanel header
                = new JPanel(new BorderLayout(0, 10));

        header.setOpaque(false);

        // Both card headers use the same height.
        // This aligns their first button rows.
        header.setPreferredSize(
                new Dimension(100, 96));

        JLabel titleLabel
                = new JLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 18));

        titleLabel.setForeground(DARK_GREEN);

        JLabel descriptionLabel
                = new JLabel(description);

        descriptionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        descriptionLabel.setForeground(MUTED_TEXT);

        header.add(
                titleLabel, BorderLayout.NORTH);

        header.add(
                descriptionLabel, BorderLayout.CENTER);

        return header;
    }

    // =====================================================
    // CREATE WHITE OPERATION CARD
    // =====================================================
    private JPanel createCard() {

        JPanel card
                = new JPanel(new BorderLayout(0, 12));

        card.setBackground(Color.WHITE);

        // Equal card heights
        card.setPreferredSize(
                new Dimension(340, 280));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                23, 24, 23, 24)));

        return card;
    }

    // =====================================================
    // STYLE ALL CSV BUTTONS
    // =====================================================
    private void styleButton(JButton button) {

        button.setUI(new BasicButtonUI());

        button.setOpaque(true);

        button.setContentAreaFilled(true);

        button.setBorderPainted(false);

        button.setFocusPainted(false);

        button.setBackground(GREEN);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));
    }

    // =====================================================
    // EXPORT CSV FILE
    // =====================================================
    private void exportFile(
            String suggestedName,
            String recordType,
            CSVExportAction exportAction) {

        JFileChooser chooser
                = new JFileChooser();

        chooser.setDialogTitle(
                "Export " + recordType);

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "CSV Files (*.csv)", "csv"));

        chooser.setSelectedFile(
                new File(suggestedName));

        int selection
                = chooser.showSaveDialog(this);

        if (selection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selected
                = chooser.getSelectedFile();

        // -------------------------------------------------
        // ADD CSV EXTENSION IF NECESSARY
        // -------------------------------------------------
        if (!selected.getName().toLowerCase()
                .endsWith(".csv")) {

            selected = new File(
                    selected.getParentFile(),
                    selected.getName() + ".csv");
        }

        final Path path
                = selected.toPath();

        // -------------------------------------------------
        // CONFIRM FILE OVERWRITE
        // -------------------------------------------------
        if (selected.exists()) {

            int confirm
                    = JOptionPane.showConfirmDialog(
                            this,
                            "The selected file already exists.\n"
                            + "Overwrite it?\n\n"
                            + selected.getAbsolutePath(),
                            "Confirm Overwrite",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // -------------------------------------------------
        // RUN EXPORT IN BACKGROUND
        // -------------------------------------------------
        runTask(
                () -> {

                    exportAction.execute(path);

                    return true;
                },
                success -> {

                    appendLog(
                            "SUCCESS: Exported "
                            + recordType + " to:\n"
                            + path);

                    statusLabel.setText(
                            recordType
                            + " exported successfully.");

                    JOptionPane.showMessageDialog(
                            this,
                            recordType
                            + " exported successfully!\n\n"
                            + path,
                            "CSV Export Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                });
    }

    // =====================================================
    // IMPORT MEMBERS, PLOTS, OR TOOLS
    // =====================================================
    private void importFile(String recordType, CSVImportAction importAction) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import " + recordType + " from CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File selected = chooser.getSelectedFile();
        if (!selected.isFile()) {
            showError("Please select an existing CSV file.");
            return;
        }
        final Path path = selected.toPath();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Import " + recordType + " from this file?\n\n" + path
                + "\n\nNew IDs will be added, existing IDs updated."
                + "\nOther records will remain unchanged."
                + "\nIf any row fails, all changes are rolled back.",
                "Confirm CSV Import", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        runTask(() -> importAction.execute(path), count -> {
            appendLog("SUCCESS: Imported " + count + " " + recordType
                    + " record(s) from:\n" + path);
            statusLabel.setText(recordType + " imported successfully (" + count + ").");
            JOptionPane.showMessageDialog(this,
                    count + " " + recordType + " record(s) imported.\n\n"
                    + "Open the corresponding management screen to view them.",
                    "CSV Import Successful", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @FunctionalInterface
    private interface CSVImportAction {
        int execute(Path path) throws Exception;
    }

    // =====================================================
    // FUNCTIONAL INTERFACE FOR CSV EXPORT
    // =====================================================
    @FunctionalInterface
    private interface CSVExportAction {

        void execute(Path path) throws Exception;
    }

    // =====================================================
    // RUN DATABASE AND FILE OPERATIONS IN BACKGROUND
    // =====================================================
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setButtonsEnabled(false);

        statusLabel.setText(
                "Processing CSV operation...");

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

                    String message
                            = cause.getMessage();

                    appendLog(
                            "ERROR: "
                            + (message == null
                                    ? cause.toString()
                                    : message));

                    statusLabel.setText(
                            "CSV operation failed.");

                    showError(message);
                }
            }
        };

        worker.execute();
    }

    // =====================================================
    // ENABLE OR DISABLE CSV BUTTONS
    // =====================================================
    private void setButtonsEnabled(
            boolean enabled) {

        exportMembersButton.setEnabled(enabled);

        exportPlotsButton.setEnabled(enabled);

        exportToolsButton.setEnabled(enabled);

        importMembersButton.setEnabled(enabled);
        importPlotsButton.setEnabled(enabled);
        importToolsButton.setEnabled(enabled);
    }

    // =====================================================
    // APPEND OPERATION LOG
    // =====================================================
    private void appendLog(String message) {

        activityLog.append(
                "\n" + message + "\n");

        activityLog.setCaretPosition(
                activityLog.getDocument().getLength());
    }

    // =====================================================
    // DISPLAY ERROR MESSAGE
    // =====================================================
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message == null
                        ? "Unknown CSV operation error."
                        : message,
                "CSV Management Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
