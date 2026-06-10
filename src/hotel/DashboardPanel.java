package hotel;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private JLabel totalRoomsLbl, availableLbl, occupiedLbl, bookingsLbl, revenueLbl;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Cards row
        JPanel cards = new JPanel(new GridLayout(1, 5, 15, 0));
        cards.setBackground(new Color(245, 247, 250));

        totalRoomsLbl = new JLabel("0");
        availableLbl  = new JLabel("0");
        occupiedLbl   = new JLabel("0");
        bookingsLbl   = new JLabel("0");
        revenueLbl    = new JLabel("₹0");

        cards.add(makeCard("Total Rooms",    totalRoomsLbl, new Color(52, 152, 219)));
        cards.add(makeCard("Available",      availableLbl,  new Color(46, 204, 113)));
        cards.add(makeCard("Unavailable",    occupiedLbl,   new Color(231, 76,  60)));
        cards.add(makeCard("Total Bookings", bookingsLbl,   new Color(155, 89, 182)));
        cards.add(makeCard("Revenue",        revenueLbl,    new Color(243, 156, 18)));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(245, 247, 250));
        center.add(cards, BorderLayout.NORTH);

        // Quick tip
        JTextArea tip = new JTextArea(
            "\n  Quick Guide:\n" +
            "  1. Add rooms from the 'Rooms' tab.\n" +
            "  2. Register guests from the 'Guests' tab.\n" +
            "  3. Create bookings from the 'Bookings' tab — select guest and available room.\n" +
            "  4. Mark rooms as available or unavailable from the Rooms table.\n" +
            "  5. Cancel bookings from the Bookings table (select row → Cancel).\n" +
            "  6. To use MySQL instead of SQLite: open Database.java and update the URL/USER/PASS constants.\n"
        );
        tip.setEditable(false);
        tip.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tip.setBackground(new Color(255, 253, 235));
        tip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(20, 0, 0, 0),
            BorderFactory.createLineBorder(new Color(243, 200, 80), 1)
        ));
        center.add(tip, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        refresh();
    }

    private JPanel makeCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        card.setPreferredSize(new Dimension(160, 90));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(255, 255, 255, 200));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);

        card.add(lbl);
        card.add(valueLabel);
        return card;
    }

    public void refresh() {
        Object[] stats = new BookingDAO().getDashboardStats();
        totalRoomsLbl.setText(String.valueOf(stats[0]));
        availableLbl.setText(String.valueOf(stats[1]));
        occupiedLbl.setText(String.valueOf(stats[2]));
        bookingsLbl.setText(String.valueOf(stats[3]));
        revenueLbl.setText("₹" + String.format("%.0f", (double) stats[4]));
    }
}
