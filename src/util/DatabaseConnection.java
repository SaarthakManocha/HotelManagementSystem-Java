package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:hotel_management.db";
    private static Connection connection = null;
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                initializeDatabase();
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
    
    private static void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Create Guests table
            stmt.execute("CREATE TABLE IF NOT EXISTS guests (" +
                    "guest_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "email TEXT UNIQUE NOT NULL," +
                    "phone TEXT NOT NULL," +
                    "id_proof TEXT NOT NULL," +
                    "address TEXT" +
                    ")");
            
            // Create Rooms table
            stmt.execute("CREATE TABLE IF NOT EXISTS rooms (" +
                    "room_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "room_number TEXT UNIQUE NOT NULL," +
                    "room_type TEXT NOT NULL," +
                    "price_per_night REAL NOT NULL," +
                    "status TEXT NOT NULL," +
                    "amenities TEXT" +
                    ")");
            
            // Create Reservations table
            stmt.execute("CREATE TABLE IF NOT EXISTS reservations (" +
                    "reservation_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "guest_id INTEGER NOT NULL," +
                    "room_id INTEGER NOT NULL," +
                    "check_in_date TEXT NOT NULL," +
                    "check_out_date TEXT NOT NULL," +
                    "total_amount REAL NOT NULL," +
                    "status TEXT NOT NULL," +
                    "booking_date TEXT NOT NULL," +
                    "FOREIGN KEY (guest_id) REFERENCES guests(guest_id)," +
                    "FOREIGN KEY (room_id) REFERENCES rooms(room_id)" +
                    ")");
            
            // Create Payments table
            stmt.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "payment_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "reservation_id INTEGER NOT NULL," +
                    "amount_paid REAL NOT NULL," +
                    "payment_date TEXT NOT NULL," +
                    "payment_method TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id)" +
                    ")");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}