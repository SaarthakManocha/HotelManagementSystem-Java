package model;

import java.time.LocalDate;

public class Payment {
    private int paymentId;
    private Reservation reservation;
    private double amountPaid;
    private LocalDate paymentDate;
    private String paymentMethod;
    private PaymentStatus status;
    
    public Payment() {}
    
    public Payment(Reservation reservation, double amountPaid, String paymentMethod) {
        this.reservation = reservation;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDate.now();
        updatePaymentStatus();
    }
    
    public Payment(int paymentId, Reservation reservation, double amountPaid, 
                  LocalDate paymentDate, String paymentMethod, PaymentStatus status) {
        this.paymentId = paymentId;
        this.reservation = reservation;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }
    
    public void updatePaymentStatus() {
        double totalAmount = reservation.getTotalAmount();
        if (amountPaid >= totalAmount) {
            this.status = PaymentStatus.PAID;
        } else if (amountPaid > 0) {
            this.status = PaymentStatus.PARTIAL;
        } else {
            this.status = PaymentStatus.PENDING;
        }
    }
    
    public double getRemainingAmount() {
        return reservation.getTotalAmount() - amountPaid;
    }
    
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { 
        this.amountPaid = amountPaid;
        updatePaymentStatus();
    }
    
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    
    @Override
    public String toString() {
        return "Payment #" + paymentId + " - ₹" + amountPaid;
    }
}