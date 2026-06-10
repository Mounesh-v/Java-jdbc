package hotel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabs;
    public DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Hotel Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(new Color(30, 60, 90));
        JLabel logo = new JLabel("HOTEL MANAGEMENT SYSTEM");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        header.add(logo);
        add(header, BorderLayout.NORTH);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));

        dashboardPanel = new DashboardPanel();
        tabs.addTab("  Dashboard  ", dashboardPanel);
        tabs.addTab("  Rooms      ", new RoomsPanel(this));
        tabs.addTab("  Guests     ", new GuestsPanel());
        tabs.addTab("  Bookings   ", new BookingsPanel(this));

        add(tabs, BorderLayout.CENTER);

        // Status bar
        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        status.setBackground(new Color(240, 240, 245));
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel statusLabel = new JLabel("Ready  |  Database: hotel_db (MySQL)");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusLabel.setForeground(Color.GRAY);
        status.add(statusLabel);
        add(status, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void refreshDashboard() {
        dashboardPanel.refresh();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
        Database.initialize();
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
