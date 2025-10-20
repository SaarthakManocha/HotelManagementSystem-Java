package dao;

import model.Room;
import model.RoomType;
import model.RoomStatus;
import util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    
    public int addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, status, amenities) " +
                    "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getRoomType().name());
            pstmt.setDouble(3, room.getPricePerNight());
            pstmt.setString(4, room.getStatus().name());
            pstmt.setString(5, room.getAmenities());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
    
    public Room getRoomById(int roomId) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractRoomFromResultSet(rs);
            }
        }
        return null;
    }
    
    public List<Room> getAllRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        }
        return rooms;
    }
    
    public List<Room> getAvailableRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE status = 'AVAILABLE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        }
        return rooms;
    }
    
    public List<Room> getAvailableRoomsForDates(LocalDate checkIn, LocalDate checkOut) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_id NOT IN " +
                    "(SELECT room_id FROM reservations WHERE " +
                    "status IN ('CONFIRMED', 'CHECKED_IN') AND " +
                    "((check_in_date <= ? AND check_out_date > ?) OR " +
                    "(check_in_date < ? AND check_out_date >= ?) OR " +
                    "(check_in_date >= ? AND check_out_date <= ?))) " +
                    "AND status = 'AVAILABLE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String checkInStr = checkIn.toString();
            String checkOutStr = checkOut.toString();
            
            pstmt.setString(1, checkInStr);
            pstmt.setString(2, checkInStr);
            pstmt.setString(3, checkOutStr);
            pstmt.setString(4, checkOutStr);
            pstmt.setString(5, checkInStr);
            pstmt.setString(6, checkOutStr);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        }
        return rooms;
    }
    
    public void updateRoom(Room room) throws SQLException {
        String sql = "UPDATE rooms SET room_number=?, room_type=?, price_per_night=?, " +
                    "status=?, amenities=? WHERE room_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getRoomType().name());
            pstmt.setDouble(3, room.getPricePerNight());
            pstmt.setString(4, room.getStatus().name());
            pstmt.setString(5, room.getAmenities());
            pstmt.setInt(6, room.getRoomId());
            
            pstmt.executeUpdate();
        }
    }
    
    public void updateRoomStatus(int roomId, RoomStatus status) throws SQLException {
        String sql = "UPDATE rooms SET status=? WHERE room_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, roomId);
            pstmt.executeUpdate();
        }
    }
    
    public void deleteRoom(int roomId) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            pstmt.executeUpdate();
        }
    }
    
    private Room extractRoomFromResultSet(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("room_id"),
            rs.getString("room_number"),
            RoomType.valueOf(rs.getString("room_type")),
            rs.getDouble("price_per_night"),
            RoomStatus.valueOf(rs.getString("status")),
            rs.getString("amenities")
        );
    }
}