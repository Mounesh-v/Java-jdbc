package hotel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<Object[]> getAllRooms() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id, room_number, type, price, status FROM rooms ORDER BY room_number";
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"), rs.getString("room_number"),
                    rs.getString("type"), rs.getDouble("price"), rs.getString("status")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getAvailableRooms() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id, room_number, type, price FROM rooms WHERE status='Available' ORDER BY room_number";
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"), rs.getString("room_number"),
                    rs.getString("type"), rs.getDouble("price")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addRoom(String number, String type, double price) {
        String sql = "INSERT INTO rooms(room_number, type, price) VALUES(?,?,?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, number); ps.setString(2, type); ps.setDouble(3, price);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE rooms SET status=? WHERE id=?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, id);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteRoom(int id) {
        String sql = "DELETE FROM rooms WHERE id=?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
