package dao;

import model.Guest;
import util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GuestDAO {
    
    public int addGuest(Guest guest) throws SQLException {
        String sql = "INSERT INTO guests (name, email, phone, id_proof, address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, guest.getName());
            pstmt.setString(2, guest.getEmail());
            pstmt.setString(3, guest.getPhone());
            pstmt.setString(4, guest.getIdProof());
            pstmt.setString(5, guest.getAddress());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
    
    public Guest getGuestById(int guestId) throws SQLException {
        String sql = "SELECT * FROM guests WHERE guest_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, guestId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractGuestFromResultSet(rs);
            }
        }
        return null;
    }
    
    public List<Guest> getAllGuests() throws SQLException {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT * FROM guests";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                guests.add(extractGuestFromResultSet(rs));
            }
        }
        return guests;
    }
    
    public void updateGuest(Guest guest) throws SQLException {
        String sql = "UPDATE guests SET name=?, email=?, phone=?, id_proof=?, address=? WHERE guest_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, guest.getName());
            pstmt.setString(2, guest.getEmail());
            pstmt.setString(3, guest.getPhone());
            pstmt.setString(4, guest.getIdProof());
            pstmt.setString(5, guest.getAddress());
            pstmt.setInt(6, guest.getGuestId());
            
            pstmt.executeUpdate();
        }
    }
    
    public void deleteGuest(int guestId) throws SQLException {
        String sql = "DELETE FROM guests WHERE guest_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, guestId);
            pstmt.executeUpdate();
        }
    }
    
    public List<Guest> searchGuestsByName(String name) throws SQLException {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT * FROM guests WHERE name LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                guests.add(extractGuestFromResultSet(rs));
            }
        }
        return guests;
    }
    
    private Guest extractGuestFromResultSet(ResultSet rs) throws SQLException {
        return new Guest(
            rs.getInt("guest_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("id_proof"),
            rs.getString("address")
        );
    }
}