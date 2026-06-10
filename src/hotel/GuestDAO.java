package hotel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GuestDAO {

    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    public int addGuest(String name, String phone, String email, String address) {
        lastError = "";
        String sql = "INSERT INTO guests(name, phone, email, address) VALUES(?,?,?,?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            setGuestFields(ps, name, phone, email, address);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            lastError = friendlyMessage(e);
            e.printStackTrace();
            return -1;
        }
    }

    public List<Object[]> getAllGuests() {
        lastError = "";
        return queryGuests("""
                SELECT id, name, phone, email, address
                FROM guests
                ORDER BY name, id
                """, null);
    }

    public boolean updateGuest(int id, String name, String phone, String email, String address) {
        lastError = "";
        String sql = "UPDATE guests SET name=?, phone=?, email=?, address=? WHERE id=?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            setGuestFields(ps, name, phone, email, address);
            ps.setInt(5, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            lastError = friendlyMessage(e);
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGuest(int id) {
        lastError = "";
        String sql = "DELETE FROM guests WHERE id=?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            lastError = e.getSQLState() != null && e.getSQLState().startsWith("23")
                    ? "This guest has booking history and cannot be deleted."
                    : friendlyMessage(e);
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> searchGuests(String keyword) {
        lastError = "";
        String sql = """
                SELECT id, name, phone, email, address
                FROM guests
                WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? OR address LIKE ?
                ORDER BY name, id
                """;
        return queryGuests(sql, "%" + keyword.trim() + "%");
    }

    private List<Object[]> queryGuests(String sql, String keyword) {
        List<Object[]> guests = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            if (keyword != null) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, keyword);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    guests.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address")
                    });
                }
            }
        } catch (SQLException e) {
            lastError = friendlyMessage(e);
            e.printStackTrace();
        }
        return guests;
    }

    private void setGuestFields(PreparedStatement ps, String name, String phone,
                                String email, String address) throws SQLException {
        ps.setString(1, name.trim());
        ps.setString(2, phone.trim());
        setNullableString(ps, 3, email);
        setNullableString(ps, 4, address);
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, trimmed);
        }
    }

    private String friendlyMessage(SQLException e) {
        return e.getMessage() == null ? "Database operation failed." : e.getMessage();
    }
}
