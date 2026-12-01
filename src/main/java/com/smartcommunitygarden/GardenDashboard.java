package com.smartcommunitygarden;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;

public class GardenDashboard extends JFrame {

    // ======================================================
    // APPLICATION COLORS
    // ======================================================
    private static final Color DARK_GREEN
            = new Color(24, 61, 49);

    private static final Color SIDEBAR_BUTTON
            = new Color(37, 82, 67);

    private static final Color SIDEBAR_HOVER
            = new Color(51, 106, 85);

    private static final Color SIDEBAR_SELECTED
            = new Color(56, 137, 100);

    private static final Color GREEN
            = new Color(39, 137, 94);

    private static final Color LIGHT_GREEN
            = new Color(225, 241, 231);

    private static final Color BACKGROUND
            = new Color(245, 248, 246);

    private static final Color WHITE
            = Color.WHITE;

    private static final Color PRIMARY_TEXT
            = new Color(36, 65, 55);

    private static final Color MUTED_TEXT
            = new Color(105, 122, 113);

    private static final Color BORDER
            = new Color(224, 233, 227);

    // ======================================================
    // MAIN GUI COMPONENTS
    // ======================================================
    private JPanel sidebar;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // ======================================================
    // MANAGEMENT PANELS
    // ======================================================
    private MemberPanel memberPanel;
    private GardenPlotPanel plotPanel;
    private GardeningToolPanel toolPanel;
    private ReservationPanel reservationPanel;
    private LoanPanel loanPanel;
    private MaintenancePanel maintenancePanel;
    private SustainabilityPanel sustainabilityPanel;
    private CSVPanel csvPanel;

    // ======================================================
    // NAVIGATION
    // ======================================================
    private final Map<String, JButton> navigationButtons
            = new LinkedHashMap<>();

    private String currentPage = "Dashboard";

    // ======================================================
    // DASHBOARD STATISTICS
    // ======================================================
    private JLabel totalMembersLabel;
    private JLabel totalPlotsLabel;
    private JLabel totalToolsLabel;
    private JLabel activeLoansLabel;

    private JLabel dashboardStatusLabel;
    private JButton dashboardRefreshButton;

    // ======================================================
    // CONSTRUCTOR
    // ======================================================
    public GardenDashboard() {

        setTitle(
                "Smart Community Garden Management System");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        setSize(1280, 800);

        setMinimumSize(
                new Dimension(1050, 650));

        setLocationRelativeTo(null);

        initializeUI();

        refreshDashboard();
    }

    // ======================================================
    // INITIALIZE MAIN USER INTERFACE
    // ======================================================
    private void initializeUI() {

        getContentPane().setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(BACKGROUND);

        // --------------------------------------------------
        // 1. DASHBOARD SCREEN
        // --------------------------------------------------
        JPanel dashboardPanel = createDashboardPanel();

        contentPanel.add(
                dashboardPanel, "Dashboard");

        // --------------------------------------------------
        // 2. MEMBER MANAGEMENT SCREEN
        // --------------------------------------------------
        memberPanel = new MemberPanel();

        contentPanel.add(
                memberPanel, "Members");

        // --------------------------------------------------
        // 3. GARDEN PLOT MANAGEMENT SCREEN
        // --------------------------------------------------
        plotPanel = new GardenPlotPanel();

        contentPanel.add(
                plotPanel, "Garden Plots");

        // --------------------------------------------------
        // 4. GARDENING TOOL MANAGEMENT SCREEN
        // --------------------------------------------------
        toolPanel = new GardeningToolPanel();

        contentPanel.add(
                toolPanel, "Gardening Tools");

        // --------------------------------------------------
        // 5. RESERVATION MANAGEMENT SCREEN
        // --------------------------------------------------
        reservationPanel = new ReservationPanel();

        contentPanel.add(
                reservationPanel, "Reservations");

        // --------------------------------------------------
        // 6. EQUIPMENT LOANS SCREEN
        // --------------------------------------------------
        loanPanel = new LoanPanel();

        contentPanel.add(
                loanPanel, "Equipment Loans");

        // --------------------------------------------------
        // 7. MAINTENANCE MANAGEMENT SCREEN
        // --------------------------------------------------
        maintenancePanel = new MaintenancePanel();

        contentPanel.add(
                maintenancePanel, "Maintenance");

        // ==================================================
        // 8. SUSTAINABILITY DASHBOARD SCREEN
        // ==================================================
        sustainabilityPanel = new SustainabilityPanel();

        contentPanel.add(
                sustainabilityPanel, "Sustainability");

        // ==================================================
        // 9. CSV IMPORT / EXPORT SCREEN
        // ==================================================
        csvPanel = new CSVPanel();

        contentPanel.add(
                csvPanel, "CSV Import / Export");

       /* 
        // --------------------------------------------------
        // 8. REMAINING MODULE PLACEHOLDERS
        // --------------------------------------------------
        String[] placeholderPages = {
            "Members",
            "Garden Plots",
            "Gardening Tools",
            "Reservations",
            "Equipment Loans",
            "Maintenance",
            "Sustainability",
            "CSV Import / Export"
        };

        for (String page : placeholderPages) {

            contentPanel.add(
                    createPlaceholderPanel(page),
                    page);
        }
        */

        // --------------------------------------------------
        // 9. CREATE SIDEBAR
        // --------------------------------------------------
        sidebar = createSidebar();

        getContentPane().add(
                sidebar, BorderLayout.WEST);

        getContentPane().add(
                contentPanel, BorderLayout.CENTER);

        // --------------------------------------------------
        // 10. SHOW DASHBOARD
        // --------------------------------------------------
        showPage("Dashboard");
    }

    // ======================================================
    // CREATE SIDEBAR
    // ======================================================
    private JPanel createSidebar() {

        // BorderLayout prevents title width from
        // interfering with button alignment.
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(DARK_GREEN);

        panel.setPreferredSize(
                new Dimension(258, 0));

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        26, 16, 22, 16));

        // --------------------------------------------------
        // SIDEBAR BRANDING
        // --------------------------------------------------
        JPanel brandPanel = new JPanel();

        brandPanel.setLayout(
                new BoxLayout(
                        brandPanel, BoxLayout.Y_AXIS));

        brandPanel.setOpaque(false);

        brandPanel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(
                "<html><div style='text-align:center;'>"
                + "SMART COMMUNITY<br>"
                + "GARDEN"
                + "</div></html>");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 19));

        title.setForeground(WHITE);

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        title.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel subtitle
                = new JLabel("Management System");

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        subtitle.setForeground(
                new Color(196, 222, 207));

        subtitle.setHorizontalAlignment(
                SwingConstants.CENTER);

        subtitle.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        brandPanel.add(title);

        brandPanel.add(
                Box.createVerticalStrut(10));

        brandPanel.add(subtitle);

        panel.add(brandPanel, BorderLayout.NORTH);

        // --------------------------------------------------
        // NAVIGATION AREA
        // --------------------------------------------------
        JPanel navigationWrapper
                = new JPanel(new BorderLayout());

        navigationWrapper.setOpaque(false);

        navigationWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        38, 0, 0, 0));

        // GridLayout ensures every button receives
        // exactly the same width and height.
        JPanel navigationPanel
                = new JPanel(new GridLayout(0, 1, 0, 8));

        navigationPanel.setOpaque(false);

        String[] pages = {
            "Dashboard",
            "Members",
            "Garden Plots",
            "Gardening Tools",
            "Reservations",
            "Equipment Loans",
            "Maintenance",
            "Sustainability",
            "CSV Import / Export"
        };

        for (String page : pages) {

            JButton button
                    = createNavigationButton(page);

            navigationButtons.put(page, button);

            button.addActionListener(e -> showPage(page));

            navigationPanel.add(button);
        }

        // A wrapper holds buttons at the top
        // without stretching them vertically.
        JPanel navigationTop
                = new JPanel(new BorderLayout());

        navigationTop.setOpaque(false);

        navigationTop.add(
                navigationPanel, BorderLayout.NORTH);

        navigationWrapper.add(
                navigationTop, BorderLayout.CENTER);

        panel.add(
                navigationWrapper, BorderLayout.CENTER);

        // --------------------------------------------------
        // SIDEBAR FOOTER
        // --------------------------------------------------
        JPanel footerPanel
                = new JPanel(new BorderLayout());

        footerPanel.setOpaque(false);

        footerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 4, 0, 4));

        JLabel footer
                = new JLabel("SCGMS  |  Version 1.0");

        footer.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        footer.setForeground(
                new Color(186, 213, 196));

        footerPanel.add(
                footer, BorderLayout.WEST);

        panel.add(
                footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ======================================================
    // CREATE SIDEBAR NAVIGATION BUTTON
    // ======================================================
    private JButton createNavigationButton(String text) {

        JButton button = new JButton(text);

        // Ensure the same appearance on Windows and macOS.
        button.setUI(new BasicButtonUI());

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setForeground(WHITE);

        button.setBackground(SIDEBAR_BUTTON);

        // Full width supplied by GridLayout.
        button.setPreferredSize(
                new Dimension(226, 42));

        button.setMinimumSize(
                new Dimension(226, 42));

        button.setHorizontalAlignment(
                SwingConstants.LEFT);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 12));

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        // --------------------------------------------------
        // HOVER EFFECT
        // --------------------------------------------------
        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (!text.equals(currentPage)) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (!text.equals(currentPage)) {
                    button.setBackground(SIDEBAR_BUTTON);
                }
            }
        });

        return button;
    }

    // ======================================================
    // SWITCH BETWEEN APPLICATION SCREENS
    // ======================================================
    private void showPage(String page) {

        currentPage = page;

        cardLayout.show(contentPanel, page);

        // Highlight the currently selected navigation item.
        updateNavigationSelection();

        // Refresh each screen when opened.
        if ("Dashboard".equals(page)) {
            refreshDashboard();
        }

        if ("Members".equals(page)) {
            memberPanel.loadMembers();
        }

        if ("Garden Plots".equals(page)) {
            plotPanel.loadPlots();
        }

        if ("Gardening Tools".equals(page)) {
            toolPanel.loadTools();
        }

        if ("Reservations".equals(page)) {
            reservationPanel.loadReservations();
        }

        if ("Equipment Loans".equals(page)) {
            loanPanel.loadLoans();
        }

        if ("Maintenance".equals(page)) {
            maintenancePanel.loadMaintenance();
        }

        if ("Sustainability".equals(page)) {
            sustainabilityPanel.loadSustainability();
        }
    }

    // ======================================================
    // UPDATE SIDEBAR SELECTED BUTTON
    // ======================================================
    private void updateNavigationSelection() {

        for (Map.Entry<String, JButton> entry
                : navigationButtons.entrySet()) {

            String page = entry.getKey();

            JButton button = entry.getValue();

            if (page.equals(currentPage)) {

                button.setBackground(SIDEBAR_SELECTED);
                button.setForeground(WHITE);

            } else {

                button.setBackground(SIDEBAR_BUTTON);
                button.setForeground(WHITE);
            }
        }
    }

    // ======================================================
    // CREATE DASHBOARD SCREEN
    // ======================================================
    private JPanel createDashboardPanel() {

        JPanel dashboard
                = new JPanel(new BorderLayout(0, 25));

        dashboard.setBackground(BACKGROUND);

        dashboard.setBorder(
                BorderFactory.createEmptyBorder(
                        34, 34, 28, 34));

        // --------------------------------------------------
        // HEADER
        // --------------------------------------------------
        JPanel header
                = new JPanel(new BorderLayout(15, 0));

        header.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new BoxLayout(
                        headingPanel,
                        BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        JLabel heading
                = new JLabel("Dashboard Overview");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 29));

        heading.setForeground(PRIMARY_TEXT);

        JLabel description = new JLabel(
                "Monitor your community garden at a glance");

        description.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        description.setForeground(MUTED_TEXT);

        headingPanel.add(heading);

        headingPanel.add(
                Box.createVerticalStrut(8));

        headingPanel.add(description);

        header.add(
                headingPanel, BorderLayout.WEST);

        // --------------------------------------------------
        // REFRESH BUTTON
        // --------------------------------------------------
        dashboardRefreshButton
                = new JButton("Refresh Dashboard");

        styleDashboardButton(dashboardRefreshButton);

        dashboardRefreshButton.addActionListener(
                e -> refreshDashboard());

        JPanel refreshWrapper
                = new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 0, 3));

        refreshWrapper.setOpaque(false);

        refreshWrapper.add(
                dashboardRefreshButton);

        header.add(
                refreshWrapper, BorderLayout.EAST);

        dashboard.add(
                header, BorderLayout.NORTH);

        // --------------------------------------------------
        // DASHBOARD BODY
        // --------------------------------------------------
        JPanel body
                = new JPanel(new BorderLayout(0, 24));

        body.setOpaque(false);

        // --------------------------------------------------
        // STATISTICS CARDS
        // --------------------------------------------------
        JPanel statistics
                = new JPanel(new GridLayout(
                        2, 2, 20, 20));

        statistics.setOpaque(false);

        totalMembersLabel = new JLabel("0");
        totalPlotsLabel = new JLabel("0");
        totalToolsLabel = new JLabel("0");
        activeLoansLabel = new JLabel("0");

        statistics.add(
                createStatCard(
                        "Total Members",
                        totalMembersLabel,
                        "Registered community members"));

        statistics.add(
                createStatCard(
                        "Garden Plots",
                        totalPlotsLabel,
                        "Total managed garden plots"));

        statistics.add(
                createStatCard(
                        "Gardening Tools",
                        totalToolsLabel,
                        "Registered gardening equipment"));

        statistics.add(
                createStatCard(
                        "Active Loans",
                        activeLoansLabel,
                        "Tools currently borrowed"));

        body.add(
                statistics, BorderLayout.NORTH);

        // --------------------------------------------------
        // GARDEN INFORMATION CARD
        // --------------------------------------------------
        JPanel informationCard
                = new JPanel(new BorderLayout(0, 18));

        informationCard.setBackground(WHITE);

        informationCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                25, 27, 25, 27)));

        JLabel informationTitle
                = new JLabel("Garden Management Overview");

        informationTitle.setFont(
                new Font("SansSerif", Font.BOLD, 19));

        informationTitle.setForeground(PRIMARY_TEXT);

        informationCard.add(
                informationTitle, BorderLayout.NORTH);

        JPanel informationRows = new JPanel();

        informationRows.setLayout(
                new BoxLayout(
                        informationRows,
                        BoxLayout.Y_AXIS));

        informationRows.setOpaque(false);

        addInformationRow(
                informationRows,
                "Members",
                "Manage registered community members.");

        addInformationRow(
                informationRows,
                "Reservations",
                "Book garden plots and prevent overlapping reservations.");

        addInformationRow(
                informationRows,
                "Equipment",
                "Monitor gardening tools, loans and returns.");

        addInformationRow(
                informationRows,
                "Maintenance",
                "Report issues and track repair progress.");

        informationCard.add(
                informationRows, BorderLayout.CENTER);

        body.add(
                informationCard, BorderLayout.CENTER);

        dashboard.add(body, BorderLayout.CENTER);

        // --------------------------------------------------
        // DASHBOARD FOOTER STATUS
        // --------------------------------------------------
        dashboardStatusLabel
                = new JLabel("Loading garden statistics...");

        dashboardStatusLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        dashboardStatusLabel.setForeground(MUTED_TEXT);

        dashboard.add(
                dashboardStatusLabel,
                BorderLayout.SOUTH);

        return dashboard;
    }

    // ======================================================
    // CREATE DASHBOARD STATISTICS CARD
    // ======================================================
    private JPanel createStatCard(
            String title,
            JLabel numberLabel,
            String description) {

        JPanel card
                = new JPanel(new BorderLayout(0, 12));

        card.setBackground(WHITE);

        card.setPreferredSize(
                new Dimension(280, 158));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                23, 24, 23, 24)));

        // --------------------------------------------------
        // CARD TITLE
        // --------------------------------------------------
        JLabel titleLabel
                = new JLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        titleLabel.setForeground(PRIMARY_TEXT);

        card.add(
                titleLabel, BorderLayout.NORTH);

        // --------------------------------------------------
        // CARD VALUE
        // --------------------------------------------------
        numberLabel.setFont(
                new Font("SansSerif", Font.BOLD, 36));

        numberLabel.setForeground(GREEN);

        numberLabel.setHorizontalAlignment(
                SwingConstants.LEFT);

        card.add(
                numberLabel, BorderLayout.CENTER);

        // --------------------------------------------------
        // CARD DESCRIPTION
        // --------------------------------------------------
        JLabel descriptionLabel
                = new JLabel(description);

        descriptionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        descriptionLabel.setForeground(MUTED_TEXT);

        card.add(
                descriptionLabel, BorderLayout.SOUTH);

        return card;
    }

    // ======================================================
    // ADD INFORMATION ROW
    // ======================================================
    private void addInformationRow(
            JPanel container,
            String title,
            String description) {

        JPanel row
                = new JPanel(new BorderLayout(14, 0));

        row.setOpaque(false);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label
                = new JLabel(title);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        label.setForeground(GREEN);

        label.setPreferredSize(
                new Dimension(110, 28));

        JLabel details
                = new JLabel(description);

        details.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        details.setForeground(MUTED_TEXT);

        row.add(
                label, BorderLayout.WEST);

        row.add(
                details, BorderLayout.CENTER);

        row.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 35));

        container.add(row);

        container.add(
                Box.createVerticalStrut(10));
    }

    // ======================================================
    // STYLE DASHBOARD REFRESH BUTTON
    // ======================================================
    private void styleDashboardButton(JButton button) {

        button.setUI(new BasicButtonUI());

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        button.setBackground(LIGHT_GREEN);

        button.setForeground(DARK_GREEN);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 19, 12, 19));

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));
    }

    // ======================================================
    // CREATE PLACEHOLDER PAGE
    // ======================================================
    private JPanel createPlaceholderPanel(String pageName) {

        JPanel panel
                = new JPanel(new BorderLayout(0, 20));

        panel.setBackground(BACKGROUND);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        34, 34, 34, 34));

        JLabel heading
                = new JLabel(pageName);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 27));

        heading.setForeground(PRIMARY_TEXT);

        panel.add(
                heading, BorderLayout.NORTH);

        JPanel messageCard
                = new JPanel(new BorderLayout());

        messageCard.setBackground(WHITE);

        messageCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                30, 30, 30, 30)));

        JLabel message = new JLabel(
                "<html><center>"
                + "This management module is coming soon."
                + "<br><br>"
                + "It will be integrated into the "
                + "Smart Community Garden system."
                + "</center></html>",
                SwingConstants.CENTER);

        message.setFont(
                new Font("SansSerif", Font.PLAIN, 15));

        message.setForeground(MUTED_TEXT);

        messageCard.add(
                message, BorderLayout.CENTER);

        panel.add(
                messageCard, BorderLayout.CENTER);

        return panel;
    }

    // ======================================================
    // REFRESH DASHBOARD STATISTICS
    // ======================================================
    private void refreshDashboard() {

        if (dashboardRefreshButton == null
                || dashboardStatusLabel == null) {
            return;
        }

        dashboardRefreshButton.setEnabled(false);

        dashboardStatusLabel.setText(
                "Refreshing garden statistics...");

        SwingWorker<int[], Void> worker
                = new SwingWorker<>() {

            @Override
            protected int[] doInBackground()
                    throws Exception {

                try (Connection conn
                        = DatabaseConnection.getConnection()) {

                    int members = countRecords(
                            conn,
                            "SELECT COUNT(*) FROM members");

                    int plots = countRecords(
                            conn,
                            "SELECT COUNT(*) FROM gardenplots");

                    int tools = countRecords(
                            conn,
                            "SELECT COUNT(*) FROM gardeningtools");

                    int activeLoans = countRecords(
                            conn,
                            "SELECT COUNT(*) FROM loans "
                            + "WHERE status = 'Active'");

                    return new int[]{
                        members,
                        plots,
                        tools,
                        activeLoans
                    };
                }
            }

            @Override
            protected void done() {

                dashboardRefreshButton.setEnabled(true);

                try {

                    int[] statistics = get();

                    totalMembersLabel.setText(
                            String.valueOf(statistics[0]));

                    totalPlotsLabel.setText(
                            String.valueOf(statistics[1]));

                    totalToolsLabel.setText(
                            String.valueOf(statistics[2]));

                    activeLoansLabel.setText(
                            String.valueOf(statistics[3]));

                    dashboardStatusLabel.setText(
                            "Dashboard updated successfully.");

                } catch (Exception ex) {

                    Throwable cause
                            = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    dashboardStatusLabel.setText(
                            "Unable to refresh dashboard.");

                    JOptionPane.showMessageDialog(
                            GardenDashboard.this,
                            cause.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    // ======================================================
    // COUNT DATABASE RECORDS
    // ======================================================
    private int countRecords(
            Connection conn,
            String sql) throws SQLException {

        try (PreparedStatement ps
                = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;
        }
    }

    // ======================================================
    // MAIN APPLICATION ENTRY POINT
    // ======================================================
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());

            } catch (Exception ex) {

                // Continue using default Swing appearance.
            }

            GardenDashboard dashboard
                    = new GardenDashboard();

            dashboard.setVisible(true);
        });
    }
}
