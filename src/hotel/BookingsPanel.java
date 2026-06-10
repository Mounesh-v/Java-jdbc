package hotel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class BookingsPanel extends JPanel {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final GuestDAO guestDAO = new GuestDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final MainFrame parent;
    private final JTable table;
    private final DefaultTableModel model;
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public BookingsPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Booking Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Guest", "Room No.", "Type", "Check-In", "Check-Out", "Amount", "Status"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        styleColumns();
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton newBtn = btn("+ New Booking", new Color(46, 204, 113));
        JButton cancelBtn = btn("Cancel", new Color(231, 76, 60));
        JButton refreshBtn = btn("Refresh", new Color(149, 165, 166));

        newBtn.addActionListener(e -> showBookingDialog());
        cancelBtn.addActionListener(e -> updateSelectedBooking());
        refreshBtn.addActionListener(e -> loadData());

        btnPanel.add(newBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        for (Object[] row : bookingDAO.getAllBookings()) {
            model.addRow(row);
        }
        if (!bookingDAO.getLastError().isEmpty()) {
            showError("Bookings Not Loaded", bookingDAO.getLastError());
        }
    }

    private void showBookingDialog() {
        List<Object[]> guests = guestDAO.getAllGuests();
        if (guests.isEmpty()) {
            String message = guestDAO.getLastError().isEmpty()
                    ? "Please add a guest before creating a booking."
                    : guestDAO.getLastError();
            showError("No Guests Available", message);
            return;
        }

        List<Object[]> rooms = roomDAO.getAvailableRooms();
        if (rooms.isEmpty()) {
            showError("No Rooms Available", "There are no available rooms to book.");
            return;
        }

        String[] guestItems = guests.stream()
                .map(g -> g[1] + " | " + g[2] + " | ID " + g[0])
                .toArray(String[]::new);
        String[] roomItems = rooms.stream()
                .map(r -> "Room " + r[1] + " | " + r[2] + " | "
                        + currency.format(((Number) r[3]).doubleValue()) + "/night")
                .toArray(String[]::new);

        JComboBox<String> guestCombo = new JComboBox<>(guestItems);
        JComboBox<String> roomCombo = new JComboBox<>(roomItems);
        JTextField checkInField = new JTextField(LocalDate.now().toString(), 12);
        JTextField checkOutField = new JTextField(LocalDate.now().plusDays(1).toString(), 12);
        JLabel amountLabel = new JLabel();
        amountLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        amountLabel.setForeground(new Color(39, 174, 96));

        Runnable calculateAmount = () ->
                updateAmountLabel(amountLabel, roomCombo, rooms, checkInField, checkOutField);
        roomCombo.addActionListener(e -> calculateAmount.run());
        addDocumentListener(checkInField, calculateAmount);
        addDocumentListener(checkOutField, calculateAmount);
        calculateAmount.run();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(form, gbc, 0, "Guest:*", guestCombo);
        addField(form, gbc, 1, "Room:*", roomCombo);
        addField(form, gbc, 2, "Check-In (YYYY-MM-DD):*", checkInField);
        addField(form, gbc, 3, "Check-Out (YYYY-MM-DD):*", checkOutField);
        addField(form, gbc, 4, "Total Amount:", amountLabel);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "New Booking",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            LocalDate checkIn;
            LocalDate checkOut;
            try {
                checkIn = LocalDate.parse(checkInField.getText().trim());
                checkOut = LocalDate.parse(checkOutField.getText().trim());
            } catch (DateTimeParseException e) {
                showError("Invalid Dates", "Use YYYY-MM-DD format for both dates.");
                continue;
            }

            if (checkIn.isBefore(LocalDate.now())) {
                showError("Invalid Dates", "Check-in cannot be before today.");
                continue;
            }
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            if (nights <= 0) {
                showError("Invalid Dates", "Check-out must be after check-in.");
                continue;
            }

            int guestId = (int) guests.get(guestCombo.getSelectedIndex())[0];
            int roomId = (int) rooms.get(roomCombo.getSelectedIndex())[0];
            double price = ((Number) rooms.get(roomCombo.getSelectedIndex())[3]).doubleValue();
            if (!bookingDAO.createBooking(guestId, roomId, checkIn, checkOut, price * nights)) {
                showError("Booking Not Created", bookingDAO.getLastError());
                return;
            }

            loadData();
            parent.refreshDashboard();
            JOptionPane.showMessageDialog(this, "Booking created successfully.",
                    "Booking Created", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    private void updateAmountLabel(JLabel label, JComboBox<String> roomCombo, List<Object[]> rooms,
                                   JTextField checkInField, JTextField checkOutField) {
        try {
            double price = ((Number) rooms.get(roomCombo.getSelectedIndex())[3]).doubleValue();
            LocalDate checkIn = LocalDate.parse(checkInField.getText().trim());
            LocalDate checkOut = LocalDate.parse(checkOutField.getText().trim());
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            if (nights <= 0) {
                label.setText("Check-out must be after check-in");
                label.setForeground(new Color(192, 57, 43));
                return;
            }
            label.setText(currency.format(price * nights) + " (" + nights + " night"
                    + (nights == 1 ? "" : "s") + ")");
            label.setForeground(new Color(39, 174, 96));
        } catch (Exception e) {
            label.setText("Enter valid dates");
            label.setForeground(new Color(192, 57, 43));
        }
    }

    private void updateSelectedBooking() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking first.");
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        String status = String.valueOf(model.getValueAt(row, 7));
        if (!"Confirmed".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only confirmed bookings can be cancelled.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this booking?",
                "Cancel Booking",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }

        int bookingId = (int) model.getValueAt(row, 0);
        if (!bookingDAO.cancelBooking(bookingId)) {
            showError("Booking Not Updated", bookingDAO.getLastError());
            loadData();
            return;
        }
        loadData();
        parent.refreshDashboard();
    }

    private void styleColumns() {
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            protected void setValue(Object value) {
                setText(value instanceof Number
                        ? currency.format(((Number) value).doubleValue())
                        : "");
            }
        });
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                String status = value == null ? "" : value.toString();
                if (!selected) {
                    setForeground(switch (status) {
                        case "Confirmed" -> new Color(39, 174, 96);
                        case "Cancelled" -> new Color(192, 57, 43);
                        default -> Color.GRAY;
                    });
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });
    }

    private void addDocumentListener(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private JButton btn(String text, Color bg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
