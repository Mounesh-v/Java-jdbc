package hotel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.regex.Pattern;

public class GuestsPanel extends JPanel {

    private static final Pattern PHONE_PATTERN = Pattern.compile("[0-9+() -]{7,20}");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final GuestDAO dao = new GuestDAO();
    private final JTable table;
    private final DefaultTableModel model;
    private final JTextField searchField;

    public GuestsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Guest Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));

        searchField = new JTextField(20);
        JButton searchBtn = btn("Search", new Color(52, 152, 219));
        JButton clearBtn = btn("Clear", new Color(149, 165, 166));
        searchBtn.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadData();
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(title);
        topPanel.add(Box.createHorizontalStrut(30));
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(clearBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Phone", "Email", "Address"};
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
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editSelected();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton addBtn = btn("+ Add Guest", new Color(46, 204, 113));
        JButton editBtn = btn("Edit Guest", new Color(52, 152, 219));
        JButton delBtn = btn("Delete", new Color(231, 76, 60));
        JButton refreshBtn = btn("Refresh", new Color(149, 165, 166));

        addBtn.addActionListener(e -> showGuestDialog(-1, "", "", "", ""));
        editBtn.addActionListener(e -> editSelected());
        delBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> loadData());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        for (Object[] row : dao.getAllGuests()) {
            model.addRow(row);
        }
        showDaoErrorIfPresent();
    }

    private void search() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        model.setRowCount(0);
        for (Object[] row : dao.searchGuests(keyword)) {
            model.addRow(row);
        }
        showDaoErrorIfPresent();
    }

    private void showGuestDialog(int id, String name, String phone, String email, String address) {
        JTextField nameField = new JTextField(name, 20);
        JTextField phoneField = new JTextField(phone, 20);
        JTextField emailField = new JTextField(email, 20);
        JTextArea addressArea = new JTextArea(address, 3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(form, gbc, 0, "Name:*", nameField);
        addField(form, gbc, 1, "Phone:*", phoneField);
        addField(form, gbc, 2, "Email:", emailField);
        addField(form, gbc, 3, "Address:", new JScrollPane(addressArea));

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form,
                    id < 0 ? "Add New Guest" : "Edit Guest",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String validationError = validateGuest(
                    nameField.getText(), phoneField.getText(), emailField.getText());
            if (validationError != null) {
                JOptionPane.showMessageDialog(this, validationError, "Invalid Guest",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }

            boolean success = id < 0
                    ? dao.addGuest(nameField.getText(), phoneField.getText(),
                            emailField.getText(), addressArea.getText()) > 0
                    : dao.updateGuest(id, nameField.getText(), phoneField.getText(),
                            emailField.getText(), addressArea.getText());
            if (!success) {
                JOptionPane.showMessageDialog(this, dao.getLastError(), "Guest Not Saved",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }

            loadData();
            return;
        }
    }

    private String validateGuest(String name, String phone, String email) {
        if (name.trim().isEmpty()) {
            return "Name is required.";
        }
        if (name.trim().length() > 100) {
            return "Name must be 100 characters or fewer.";
        }
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            return "Enter a valid phone number using 7-20 digits and common phone symbols.";
        }
        if (!email.trim().isEmpty() && !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Enter a valid email address.";
        }
        return null;
    }

    private void editSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a guest first.");
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        showGuestDialog(
                (int) model.getValueAt(row, 0),
                textAt(row, 1),
                textAt(row, 2),
                textAt(row, 3),
                textAt(row, 4));
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a guest first.");
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        String guestName = textAt(row, 1);
        if (JOptionPane.showConfirmDialog(this,
                "Delete guest \"" + guestName + "\"?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            if (!dao.deleteGuest((int) model.getValueAt(row, 0))) {
                JOptionPane.showMessageDialog(this, dao.getLastError(), "Guest Not Deleted",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            loadData();
        }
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

    private String textAt(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void showDaoErrorIfPresent() {
        if (!dao.getLastError().isEmpty()) {
            JOptionPane.showMessageDialog(this, dao.getLastError(), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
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
