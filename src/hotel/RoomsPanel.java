package hotel;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class RoomsPanel extends JPanel {

    private final RoomDAO dao = new RoomDAO();
    private final MainFrame parent;
    private JTable table;
    private DefaultTableModel model;

    public RoomsPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        // Title
        JLabel title = new JLabel("Room Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        add(title, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Room No.", "Type", "Price (₹)", "Status"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleStatusColumn();

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton addBtn    = btn("+ Add Room",      new Color(46, 204, 113));
        JButton delBtn    = btn("Delete Room",      new Color(231, 76, 60));
        JButton markAvail = btn("Mark Available",   new Color(52, 152, 219));
        JButton markUnavail = btn("Mark Unavailable", new Color(155, 89, 182));
        JButton refreshBtn= btn("↻ Refresh",        new Color(149, 165, 166));

        addBtn.addActionListener(e -> showAddDialog());
        delBtn.addActionListener(e -> deleteSelected());
        markAvail.addActionListener(e -> updateRoomStatus("Available"));
        markUnavail.addActionListener(e -> updateRoomStatus("Unavailable"));
        refreshBtn.addActionListener(e -> loadData());

        btnPanel.add(addBtn); btnPanel.add(delBtn);
        btnPanel.add(markAvail); btnPanel.add(markUnavail); btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        for (Object[] row : dao.getAllRooms()) model.addRow(row);
    }

    private void showAddDialog() {
        JTextField numF   = new JTextField(10);
        JComboBox<String> typeC = new JComboBox<>(new String[]{"Single","Double","Suite","Deluxe"});
        JTextField priceF = new JTextField(10);

        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Room Number:")); p.add(numF);
        p.add(new JLabel("Type:"));        p.add(typeC);
        p.add(new JLabel("Price (₹/night):")); p.add(priceF);

        int res = JOptionPane.showConfirmDialog(this, p, "Add New Room",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                dao.addRoom(numF.getText().trim(), (String) typeC.getSelectedItem(),
                        Double.parseDouble(priceF.getText().trim()));
                loadData(); parent.refreshDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price.");
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete room?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dao.deleteRoom(id); loadData(); parent.refreshDashboard();
        }
    }

    private void updateRoomStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
        dao.updateStatus((int) model.getValueAt(row, 0), status);
        loadData(); parent.refreshDashboard();
    }

    private void styleStatusColumn() {
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v == null ? "" : v.toString();
                setForeground("Available".equals(s) ? new Color(39,174,96)
                            : "Unavailable".equals(s)  ? new Color(192,57,43)
                            : Color.GRAY);
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorderPainted(false); b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
