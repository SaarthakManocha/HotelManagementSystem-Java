package dao;

import model.*;
import util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private ReservationDAO reservationDAO = new ReservationDAO();
    
    public int addPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (reservation_id, amount_paid, payment_date, " +
                    "payment_method, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, payment.getReservation().getReservationId());
            pstmt.setDouble(2, payment.getAmountPaid());
            pstmt.setString(3, payment.getPaymentDate().toString());
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getStatus().name());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
    
    public Payment getPaymentById(int paymentId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, paymentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int payId = rs.getInt("payment_id");
                int reservationId = rs.getInt("reservation_id");
                double amountPaid = rs.getDouble("amount_paid");
                LocalDate paymentDate = LocalDate.parse(rs.getString("payment_date"));
                String paymentMethod = rs.getString("payment_method");
                PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));
                
                Reservation reservation = reservationDAO.getReservationById(reservationId);
                
                return new Payment(payId, reservation, amountPaid, paymentDate, paymentMethod, status);
            }
        }
        return null;
    }
    
    public List<Payment> getPaymentsByReservation(int reservationId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE reservation_id = ?";
        
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservationId);
            ResultSet rs = pstmt.executeQuery();
            
            List<Integer> payIds = new ArrayList<>();
            List<Double> amounts = new ArrayList<>();
            List<LocalDate> dates = new ArrayList<>();
            List<String> methods = new ArrayList<>();
            List<PaymentStatus> statuses = new ArrayList<>();
            
            while (rs.next()) {
                payIds.add(rs.getInt("payment_id"));
                amounts.add(rs.getDouble("amount_paid"));
                dates.add(LocalDate.parse(rs.getString("payment_date")));
                methods.add(rs.getString("payment_method"));
                statuses.add(PaymentStatus.valueOf(rs.getString("status")));
            }
            
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            for (int i = 0; i < payIds.size(); i++) {
                payments.add(new Payment(payIds.get(i), reservation, amounts.get(i), 
                    dates.get(i), methods.get(i), statuses.get(i)));
            }
        }
        return payments;
    }
    
    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY payment_date DESC";
        
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<Integer> paymentIds = new ArrayList<>();
            List<Integer> reservationIds = new ArrayList<>();
            List<Double> amounts = new ArrayList<>();
            List<String> dates = new ArrayList<>();
            List<String> methods = new ArrayList<>();
            List<String> statuses = new ArrayList<>();
            
            while (rs.next()) {
                paymentIds.add(rs.getInt("payment_id"));
                reservationIds.add(rs.getInt("reservation_id"));
                amounts.add(rs.getDouble("amount_paid"));
                dates.add(rs.getString("payment_date"));
                methods.add(rs.getString("payment_method"));
                statuses.add(rs.getString("status"));
            }
            
            for (int i = 0; i < paymentIds.size(); i++) {
                Reservation reservation = reservationDAO.getReservationById(reservationIds.get(i));
                payments.add(new Payment(
                    paymentIds.get(i),
                    reservation,
                    amounts.get(i),
                    LocalDate.parse(dates.get(i)),
                    methods.get(i),
                    PaymentStatus.valueOf(statuses.get(i))
                ));
            }
        }
        return payments;
    }
    
    public void updatePayment(Payment payment) throws SQLException {
        String sql = "UPDATE payments SET reservation_id=?, amount_paid=?, payment_date=?, " +
                    "payment_method=?, status=? WHERE payment_id=?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, payment.getReservation().getReservationId());
            pstmt.setDouble(2, payment.getAmountPaid());
            pstmt.setString(3, payment.getPaymentDate().toString());
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getStatus().name());
            pstmt.setInt(6, payment.getPaymentId());
            
            pstmt.executeUpdate();
        }
    }
}