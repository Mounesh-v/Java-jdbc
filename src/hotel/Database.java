package hotel;

import java.sql.*;

public class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hotel_db?createDatabaseIfNotExist=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "Mounesh@96";

    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found!", e);
        }

        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USER, PASS);
        }

        return conn;
    }

    public static void initialize() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {

            st.execute("""
                        CREATE TABLE IF NOT EXISTS rooms (
                            id          INT PRIMARY KEY AUTO_INCREMENT,
                            room_number VARCHAR(20)    NOT NULL UNIQUE,
                            type        VARCHAR(50)    NOT NULL,
                            price       DECIMAL(10, 2) NOT NULL,
                            status      VARCHAR(30)    NOT NULL DEFAULT 'Available'
                        ) ENGINE=InnoDB
                    """);

            st.execute("""
                        CREATE TABLE IF NOT EXISTS guests (
                            id      INT PRIMARY KEY AUTO_INCREMENT,
                            name    VARCHAR(100) NOT NULL,
                            phone   VARCHAR(30)  NOT NULL,
                            email   VARCHAR(150),
                            address TEXT
                        ) ENGINE=InnoDB
                    """);

            st.execute("""
                        CREATE TABLE IF NOT EXISTS bookings (
                            id           INT PRIMARY KEY AUTO_INCREMENT,
                            guest_id     INT            NOT NULL,
                            room_id      INT            NOT NULL,
                            check_in     DATE           NOT NULL,
                            check_out    DATE           NOT NULL,
                            total_amount DECIMAL(10, 2) NOT NULL,
                            status       VARCHAR(30)    NOT NULL DEFAULT 'Confirmed',
                            FOREIGN KEY (guest_id) REFERENCES guests(id),
                            FOREIGN KEY (room_id)  REFERENCES rooms(id)
                        ) ENGINE=InnoDB
                    """);

            // Seed sample rooms if empty
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM rooms")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    Object[][] seed = {
                            { "101", "Single", 1200.00 }, { "102", "Single", 1200.00 },
                            { "103", "Single", 1500.00 }, { "201", "Double", 2000.00 },
                            { "202", "Double", 2000.00 }, { "203", "Double", 2200.00 },
                            { "301", "Suite", 4500.00 }, { "302", "Suite", 4500.00 },
                            { "401", "Deluxe", 6000.00 }
                    };

                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO rooms(room_number, type, price) VALUES (?, ?, ?)")) {
                        for (Object[] room : seed) {
                            ps.setString(1, (String) room[0]);
                            ps.setString(2, (String) room[1]);
                            ps.setDouble(3, (Double) room[2]);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
            }

            System.out.println("[DB] Initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
