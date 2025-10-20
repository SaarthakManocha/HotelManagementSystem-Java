package model;

public enum RoomType {
    SINGLE(1500.0),
    DOUBLE(2500.0),
    SUITE(4500.0),
    DELUXE(6500.0);
    
    private final double basePrice;
    
    RoomType(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public double getBasePrice() {
        return basePrice;
    }
}