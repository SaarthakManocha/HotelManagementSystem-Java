package service;

import dao.*;
import model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class HotelService {
    private GuestDAO guestDAO;
    private RoomDAO roomDAO;
    private ReservationDAO reservationDAO;
    private PaymentDAO paymentDAO;
    
    public HotelService() {
        this.guestDAO = new GuestDAO();
        this.roomDAO = new RoomDAO();
        this.reservationDAO = new ReservationDAO();
        this.paymentDAO = new PaymentDAO();
    }
    
    // ==================== Guest Services ====================
    
    public int registerGuest(String name, String email, String phone, String idProof, String address) 
            throws SQLException {
        Guest guest = new Guest(name, email, phone, idProof, address);
        return guestDAO.addGuest(guest);
    }
    
    public Guest getGuest(int guestId) throws SQLException {
        return guestDAO.getGuestById(guestId);
    }
    
    public List<Guest> getAllGuests() throws SQLException {
        return guestDAO.getAllGuests();
    }
    
    public List<Guest> searchGuests(String name) throws SQLException {
        return guestDAO.searchGuestsByName(name);
    }
    
    public void updateGuest(Guest guest) throws SQLException {
        guestDAO.updateGuest(guest);
    }
    
    // ==================== Room Services ====================
    
    public int addRoom(String roomNumber, RoomType roomType, double price, String amenities) 
            throws SQLException {
        Room room = new Room(roomNumber, roomType, price, amenities);
        return roomDAO.addRoom(room);
    }
    
    public Room getRoom(int roomId) throws SQLException {
        return roomDAO.getRoomById(roomId);
    }
    
    public List<Room> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }
    
    public List<Room> getAvailableRooms() throws SQLException {
        return roomDAO.getAvailableRooms();
    }
    
    public List<Room> searchAvailableRooms(LocalDate checkIn, LocalDate checkOut) throws SQLException {
        if (checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }
        return roomDAO.getAvailableRoomsForDates(checkIn, checkOut);
    }
    
    public void updateRoomStatus(int roomId, RoomStatus status) throws SQLException {
        roomDAO.updateRoomStatus(roomId, status);
    }
    
    public void updateRoom(Room room) throws SQLException {
        roomDAO.updateRoom(room);
    }
    
    // ==================== Reservation Services ====================
    
    public int createReservation(int guestId, int roomId, LocalDate checkIn, LocalDate checkOut) 
            throws SQLException {
        // Validate dates
        if (checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        // Check room availability
        List<Room> availableRooms = roomDAO.getAvailableRoomsForDates(checkIn, checkOut);
        boolean isAvailable = availableRooms.stream()
                .anyMatch(room -> room.getRoomId() == roomId);
        
        if (!isAvailable) {
            throw new IllegalStateException("Room is not available for the selected dates");
        }
        
        // Get guest and room
        Guest guest = guestDAO.getGuestById(guestId);
        Room room = roomDAO.getRoomById(roomId);
        
        if (guest == null || room == null) {
            throw new IllegalArgumentException("Invalid guest or room ID");
        }
        
        // Create reservation
        Reservation reservation = new Reservation(guest, room, checkIn, checkOut);
        int reservationId = reservationDAO.addReservation(reservation);
        
        // Update room status to RESERVED
        roomDAO.updateRoomStatus(roomId, RoomStatus.RESERVED);
        
        return reservationId;
    }
    
    public Reservation getReservation(int reservationId) throws SQLException {
        return reservationDAO.getReservationById(reservationId);
    }
    
    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.getAllReservations();
    }
    
    public List<Reservation> getGuestReservations(int guestId) throws SQLException {
        return reservationDAO.getReservationsByGuest(guestId);
    }
    
    public List<Reservation> getActiveReservations() throws SQLException {
        return reservationDAO.getActiveReservations();
    }
    
    public void checkInReservation(int reservationId) throws SQLException {
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found");
        }
        
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed reservations can be checked in");
        }
        
        reservationDAO.updateReservationStatus(reservationId, ReservationStatus.CHECKED_IN);
        roomDAO.updateRoomStatus(reservation.getRoom().getRoomId(), RoomStatus.OCCUPIED);
    }
    
    public void checkOutReservation(int reservationId) throws SQLException {
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found");
        }
        
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new IllegalStateException("Only checked-in reservations can be checked out");
        }
        
        reservationDAO.updateReservationStatus(reservationId, ReservationStatus.CHECKED_OUT);
        roomDAO.updateRoomStatus(reservation.getRoom().getRoomId(), RoomStatus.AVAILABLE);
    }
    
    public void cancelReservation(int reservationId) throws SQLException {
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found");
        }
        
        if (reservation.getStatus() == ReservationStatus.CHECKED_OUT) {
            throw new IllegalStateException("Cannot cancel completed reservations");
        }
        
        reservationDAO.updateReservationStatus(reservationId, ReservationStatus.CANCELLED);
        
        if (reservation.getStatus() == ReservationStatus.CONFIRMED || 
            reservation.getStatus() == ReservationStatus.CHECKED_IN) {
            roomDAO.updateRoomStatus(reservation.getRoom().getRoomId(), RoomStatus.AVAILABLE);
        }
    }
    
    // ==================== Payment Services ====================
    
    public int processPayment(int reservationId, double amount, String paymentMethod) 
            throws SQLException {
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found");
        }
        
        Payment payment = new Payment(reservation, amount, paymentMethod);
        return paymentDAO.addPayment(payment);
    }
    
    public List<Payment> getReservationPayments(int reservationId) throws SQLException {
        return paymentDAO.getPaymentsByReservation(reservationId);
    }
    
    public double getTotalPaid(int reservationId) throws SQLException {
        List<Payment> payments = paymentDAO.getPaymentsByReservation(reservationId);
        return payments.stream().mapToDouble(Payment::getAmountPaid).sum();
    }
    
    public double getRemainingAmount(int reservationId) throws SQLException {
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        double totalPaid = getTotalPaid(reservationId);
        return reservation.getTotalAmount() - totalPaid;
    }
    
    // ==================== Analytics/Reports ====================
    
    public int getTotalRooms() throws SQLException {
        return roomDAO.getAllRooms().size();
    }
    
    public int getOccupiedRoomsCount() throws SQLException {
        return (int) roomDAO.getAllRooms().stream()
                .filter(room -> room.getStatus() == RoomStatus.OCCUPIED)
                .count();
    }
    
    public double getOccupancyRate() throws SQLException {
        int total = getTotalRooms();
        if (total == 0) return 0;
        return (getOccupiedRoomsCount() * 100.0) / total;
    }
    
    public double getTotalRevenue() throws SQLException {
        List<Payment> payments = paymentDAO.getAllPayments();
        return payments.stream().mapToDouble(Payment::getAmountPaid).sum();
    }
}