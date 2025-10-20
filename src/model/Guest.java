package model;

public class Guest {
    private int guestId;
    private String name;
    private String email;
    private String phone;
    private String idProof;
    private String address;
    
    public Guest() {}
    
    public Guest(String name, String email, String phone, String idProof, String address) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.idProof = idProof;
        this.address = address;
    }
    
    public Guest(int guestId, String name, String email, String phone, String idProof, String address) {
        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.idProof = idProof;
        this.address = address;
    }
    
    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}