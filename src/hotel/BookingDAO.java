package hotel;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    public boolean createBooking(int guestId, int roomId, LocalDate checkIn,
                                 LocalDate checkOut, double total) {
        lastError = "";
        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            String lockRoomSql = "SELECT status FROM rooms WHERE id=? FOR UPDATE";
            try (PreparedStatement ps = connection.prepareStatement(lockRoomSql)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("The selected room no longer exists.");
                    }
                    if (!"Available".equals(rs.getString("status"))) {
                        throw new SQLException("The selected room is no longer available.");
                    }
                }
            }

            String insertSql = """
                    INSERT INTO bookings(guest_id, room_id, check_in, check_out, total_amount)
                    VALUES(?,?,?,?,?)
                    """;
            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                ps.setInt(1, guestId);
                ps.setInt(2, roomId);
                ps.setDate(3, Date.valueOf(checkIn));
                ps.setDate(4, Date.valueOf(checkOut));
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(total));
                ps.executeUpdate();
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE rooms SET status='Unavailable' WHERE id=? AND status='Available'")) {
                ps.setInt(1, roomId);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("The selected room is no longer available.");
                }
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            rollback(connection);
            lastError = friendlyMessage(e);
            e.printStackTrace();
            return false;
        } finally {
            restoreAutoCommit(connection);
        }
    }

    public List<Object[]> getAllBookings() {
        lastError = "";
        List<Object[]> bookings = new ArrayList<>();
        String sql = """
                SELECT b.id, g.name, r.room_number, r.type,
                       b.check_in, b.check_out, b.total_amount, b.status
                FROM bookings b
                JOIN guests g ON b.guest_id = g.id
                JOIN rooms r ON b.room_id = r.id
                ORDER BY b.id DESC
                """;
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("room_number"),
                        rs.getString("type"),
                        rs.getDate("check_in").toLocalDate(),
                        rs.getDate("check_out").toLocalDate(),
                        rs.getDouble("total_amount"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            lastError = friendlyMessage(e);
            e.printStackTrace();
        }
        return bookings;
    }

    public boolean cancelBooking(int bookingId) {
        return transitionBooking(bookingId, "Cancelled");
    }

    private boolean transitionBooking(int bookingId, String newStatus) {
        lastError = "";
        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            int roomId;
            String bookingStatus;
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT room_id, status FROM bookings WHERE id=? FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("The selected booking no longer exists.");
                    }
                    roomId = rs.getInt("room_id");
                    bookingStatus = rs.getString("status");
                }
            }

            if (!"Confirmed".equals(bookingStatus)) {
                throw new SQLException("Only confirmed bookings can be updated.");
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE bookings SET status=? WHERE id=? AND status='Confirmed'")) {
                ps.setString(1, newStatus);
                ps.setInt(2, bookingId);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("The booking status changed. Refresh and try again.");
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE rooms SET status='Available' WHERE id=?")) {
                ps.setInt(1, roomId);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("The booking room no longer exists.");
                }
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            rollback(connection);
            lastError = friendlyMessage(e);
            e.printStackTrace();
            return false;
        } finally {
            restoreAutoCommit(connection);
        }
    }

    public Object[] getDashboardStats() {
        lastError = "";
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM rooms) AS total_rooms,
                    (SELECT COUNT(*) FROM rooms WHERE status='Available') AS available_rooms,
                    (SELECT COUNT(*) FROM rooms WHERE status='Unavailable') AS unavailable_rooms,
                    (SELECT COUNT(*) FROM bookings) AS total_bookings,
                    (SELECT COALESCE(SUM(total_amount), 0)
                     FROM bookings WHERE status='Cancelled') AS revenue
                """;
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new Object[]{
                        rs.getInt("total_rooms"),
                        rs.getInt("available_rooms"),
                        rs.getInt("unavailable_rooms"),
                        rs.getInt("total_bookings"),
                        rs.getDouble("revenue")
                };
            }
        } catch (SQLException e) {
            lastError = friendlyMessage(e);
            e.printStackTrace();
        }
        return new Object[]{0, 0, 0, 0, 0.0};
    }

    private void rollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }
        }
    }

    private void restoreAutoCommit(Connection connection) {
        if (connection != null) {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private String friendlyMessage(SQLException e) {
        return e.getMessage() == null ? "Database operation failed." : e.getMessage();
    }
}
