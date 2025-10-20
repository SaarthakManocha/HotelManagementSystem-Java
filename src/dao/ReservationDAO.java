package dao;

import model.*;
import util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    private GuestDAO guestDAO = new GuestDAO();
    private RoomDAO roomDAO = new RoomDAO();
    
    public int addReservation(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations (guest_id, room_id, check_in_date, check_out_date, " +
                    "total_amount, status, booking_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, reservation.getGuest().getGuestId());
            pstmt.setInt(2, reservation.getRoom().getRoomId());
            pstmt.setString(3, reservation.getCheckInDate().toString());
            pstmt.setString(4, reservation.getCheckOutDate().toString());
            pstmt.setDouble(5, reservation.getTotalAmount());
            pstmt.setString(6, reservation.getStatus().name());
            pstmt.setString(7, reservation.getBookingDate().toString());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
    
    public Reservation getReservationById(int reservationId) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservationId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int resId = rs.getInt("reservation_id");
                int guestId = rs.getInt("guest_id");
                int roomId = rs.getInt("room_id");
                LocalDate checkIn = LocalDate.parse(rs.getString("check_in_date"));
                LocalDate checkOut = LocalDate.parse(rs.getString("check_out_date"));
                double totalAmount = rs.getDouble("total_amount");
                ReservationStatus status = ReservationStatus.valueOf(rs.getString("status"));
                LocalDate bookingDate = LocalDate.parse(rs.getString("booking_date"));
                
                Guest guest = guestDAO.getGuestById(guestId);
                Room room = roomDAO.getRoomById(roomId);
                
                return new Reservation(resId, guest, room, checkIn, checkOut, totalAmount, status, bookingDate);
            }
        }
        return null;
    }
    
    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY booking_date DESC";
        
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // First collect all data
            List<Integer> resIds = new ArrayList<>();
            List<Integer> guestIds = new ArrayList<>();
            List<Integer> roomIds = new ArrayList<>();
            List<LocalDate> checkIns = new ArrayList<>();
            List<LocalDate> checkOuts = new ArrayList<>();
            List<Double> amounts = new ArrayList<>();
            List<ReservationStatus> statuses = new ArrayList<>();
            List<LocalDate> bookingDates = new ArrayList<>();
            
            while (rs.next()) {
                resIds.add(rs.getInt("reservation_id"));
                guestIds.add(rs.getInt("guest_id"));
                roomIds.add(rs.getInt("room_id"));
                checkIns.add(LocalDate.parse(rs.getString("check_in_date")));
                checkOuts.add(LocalDate.parse(rs.getString("check_out_date")));
                amounts.add(rs.getDouble("total_amount"));
                statuses.add(ReservationStatus.valueOf(rs.getString("status")));
                bookingDates.add(LocalDate.parse(rs.getString("booking_date")));
            }
            
            // Now create Reservation objects
            for (int i = 0; i < resIds.size(); i++) {
                Guest guest = guestDAO.getGuestById(guestIds.get(i));
                Room room = roomDAO.getRoomById(roomIds.get(i));
                
                reservations.add(new Reservation(resIds.get(i), guest, room, 
                    checkIns.get(i), checkOuts.get(i), amounts.get(i), 
                    statuses.get(i), bookingDates.get(i)));
            }
        }
        return reservations;
    }
    
    public List<Reservation> getReservationsByGuest(int guestId) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE guest_id = ? ORDER BY booking_date DESC";
        
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, guestId);
            ResultSet rs = pstmt.executeQuery();
            
            List<Integer> resIds = new ArrayList<>();
            List<Integer> roomIds = new ArrayList<>();
            List<LocalDate> checkIns = new ArrayList<>();
            List<LocalDate> checkOuts = new ArrayList<>();
            List<Double> amounts = new ArrayList<>();
            List<ReservationStatus> statuses = new ArrayList<>();
            List<LocalDate> bookingDates = new ArrayList<>();
            
            while (rs.next()) {
                resIds.add(rs.getInt("reservation_id"));
                roomIds.add(rs.getInt("room_id"));
                checkIns.add(LocalDate.parse(rs.getString("check_in_date")));
                checkOuts.add(LocalDate.parse(rs.getString("check_out_date")));
                amounts.add(rs.getDouble("total_amount"));
                statuses.add(ReservationStatus.valueOf(rs.getString("status")));
                bookingDates.add(LocalDate.parse(rs.getString("booking_date")));
            }
            
            Guest guest = guestDAO.getGuestById(guestId);
            for (int i = 0; i < resIds.size(); i++) {
                Room room = roomDAO.getRoomById(roomIds.get(i));
                reservations.add(new Reservation(resIds.get(i), guest, room, 
                    checkIns.get(i), checkOuts.get(i), amounts.get(i), 
                    statuses.get(i), bookingDates.get(i)));
            }
        }
        return reservations;
    }
    
    public List<Reservation> getActiveReservations() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status IN ('CONFIRMED', 'CHECKED_IN')";
        
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<Integer> resIds = new ArrayList<>();
            List<Integer> guestIds = new ArrayList<>();
            List<Integer> roomIds = new ArrayList<>();
            List<LocalDate> checkIns = new ArrayList<>();
            List<LocalDate> checkOuts = new ArrayList<>();
            List<Double> amounts = new ArrayList<>();
            List<ReservationStatus> statuses = new ArrayList<>();
            List<LocalDate> bookingDates = new ArrayList<>();
            
            while (rs.next()) {
                resIds.add(rs.getInt("reservation_id"));
                guestIds.add(rs.getInt("guest_id"));
                roomIds.add(rs.getInt("room_id"));
                checkIns.add(LocalDate.parse(rs.getString("check_in_date")));
                checkOuts.add(LocalDate.parse(rs.getString("check_out_date")));
                amounts.add(rs.getDouble("total_amount"));
                statuses.add(ReservationStatus.valueOf(rs.getString("status")));
                bookingDates.add(LocalDate.parse(rs.getString("booking_date")));
            }
            
            for (int i = 0; i < resIds.size(); i++) {
                Guest guest = guestDAO.getGuestById(guestIds.get(i));
                Room room = roomDAO.getRoomById(roomIds.get(i));
                
                reservations.add(new Reservation(resIds.get(i), guest, room, 
                    checkIns.get(i), checkOuts.get(i), amounts.get(i), 
                    statuses.get(i), bookingDates.get(i)));
            }
        }
        return reservations;
    }
    
    public void updateReservation(Reservation reservation) throws SQLException {
        String sql = "UPDATE reservations SET guest_id=?, room_id=?, check_in_date=?, " +
                    "check_out_date=?, total_amount=?, status=? WHERE reservation_id=?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservation.getGuest().getGuestId());
            pstmt.setInt(2, reservation.getRoom().getRoomId());
            pstmt.setString(3, reservation.getCheckInDate().toString());
            pstmt.setString(4, reservation.getCheckOutDate().toString());
            pstmt.setDouble(5, reservation.getTotalAmount());
            pstmt.setString(6, reservation.getStatus().name());
            pstmt.setInt(7, reservation.getReservationId());
            
            pstmt.executeUpdate();
        }
    }
    
    public void updateReservationStatus(int reservationId, ReservationStatus status) throws SQLException {
        String sql = "UPDATE reservations SET status=? WHERE reservation_id=?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, reservationId);
            pstmt.executeUpdate();
        }
    }
    
    public void deleteReservation(int reservationId) throws SQLException {
        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservationId);
            pstmt.executeUpdate();
        }
    }
}