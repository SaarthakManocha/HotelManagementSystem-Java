package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import service.HotelService;
import model.*;

public class ReservationPanel extends JPanel {
    private HotelService hotelService;
    private JTable reservationTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> guestCombo, roomCombo;
    private JTextField checkInField, checkOutField;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public ReservationPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.getBackgroundColor());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        loadReservations();
    }
    
    private void initComponents() {
        // Title Panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("📅 Reservation Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        MainFrame.styleButton(refreshBtn, MainFrame.getAccentColor(), Color.WHITE);
        refreshBtn.addActionListener(e -> {
            loadReservations();
            loadComboBoxData();
        });
        
        buttonPanel.add(refreshBtn);
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);
        splitPane.setOpaque(false);
        
        splitPane.setLeftComponent(createFormPanel());
        splitPane.setRightComponent(createTablePanel());
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel formTitle = new JLabel("Create New Reservation");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(MainFrame.getPrimaryColor());
        
        JPanel formContent = new JPanel(new GridLayout(6, 2, 10, 15));
        formContent.setOpaque(false);
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        
        // Guest Selection
        JLabel guestLabel = new JLabel("Select Guest:");
        guestLabel.setFont(labelFont);
        guestCombo = new JComboBox<>();
        guestCombo.setFont(fieldFont);
        
        // Room Selection
        JLabel roomLabel = new JLabel("Select Room:");
        roomLabel.setFont(labelFont);
        roomCombo = new JComboBox<>();
        roomCombo.setFont(fieldFont);
        
        // Check-in Date
        JLabel checkInLabel = new JLabel("Check-in Date:");
        checkInLabel.setFont(labelFont);
        checkInField = new JTextField(LocalDate.now().plusDays(1).toString());
        checkInField.setFont(fieldFont);
        checkInField.setToolTipText("Format: YYYY-MM-DD");
        
        // Check-out Date
        JLabel checkOutLabel = new JLabel("Check-out Date:");
        checkOutLabel.setFont(labelFont);
        checkOutField = new JTextField(LocalDate.now().plusDays(3).toString());
        checkOutField.setFont(fieldFont);
        checkOutField.setToolTipText("Format: YYYY-MM-DD");
        
        formContent.add(guestLabel);
        formContent.add(guestCombo);
        formContent.add(roomLabel);
        formContent.add(roomCombo);
        formContent.add(checkInLabel);
        formContent.add(checkInField);
        formContent.add(checkOutLabel);
        formContent.add(checkOutField);
        
        // Info label
        JLabel infoLabel = new JLabel("<html><i>Date format: YYYY-MM-DD<br>Example: " + LocalDate.now() + "</i></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(new Color(127, 140, 141));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton createBtn = new JButton("✅ Create Reservation");
        MainFrame.styleButton(createBtn, MainFrame.getAccentColor(), Color.WHITE);
        createBtn.addActionListener(e -> createReservation());
        
        JButton clearBtn = new JButton("🗑️ Clear");
        MainFrame.styleButton(clearBtn, new Color(149, 165, 166), Color.WHITE);
        clearBtn.addActionListener(e -> clearForm());
        
        JButton searchAvailableBtn = new JButton("🔍 Search Available Rooms");
        MainFrame.styleButton(searchAvailableBtn, MainFrame.getPrimaryColor(), Color.WHITE);
        searchAvailableBtn.addActionListener(e -> searchAvailableRooms());
        
        buttonPanel.add(createBtn);
        buttonPanel.add(clearBtn);
        
        formContent.add(infoLabel);
        formContent.add(searchAvailableBtn);
        
        formContent.add(new JLabel());
        formContent.add(buttonPanel);
        
        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(20), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(formContent, BorderLayout.CENTER);
        
        // Load combo box data
        loadComboBoxData();
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel tableTitle = new JLabel("All Reservations");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(MainFrame.getPrimaryColor());
        
        String[] columns = {"ID", "Guest", "Room", "Check-in", "Check-out", "Amount", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        reservationTable = new JTable(tableModel);
        reservationTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        reservationTable.setRowHeight(30);
        reservationTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        reservationTable.getTableHeader().setBackground(MainFrame.getPrimaryColor());
        reservationTable.getTableHeader().setForeground(Color.WHITE);
        reservationTable.setSelectionBackground(new Color(52, 152, 219, 100));
        reservationTable.setGridColor(new Color(189, 195, 199));
        
        // Add right-click menu
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem checkInItem = new JMenuItem("Check-in");
        JMenuItem checkOutItem = new JMenuItem("Check-out");
        JMenuItem cancelItem = new JMenuItem("Cancel Reservation");
        
        checkInItem.addActionListener(e -> performCheckIn());
        checkOutItem.addActionListener(e -> performCheckOut());
        cancelItem.addActionListener(e -> cancelReservation());
        
        popupMenu.add(checkInItem);
        popupMenu.add(checkOutItem);
        popupMenu.addSeparator();
        popupMenu.add(cancelItem);
        
        reservationTable.setComponentPopupMenu(popupMenu);
        
        JScrollPane scrollPane = new JScrollPane(reservationTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        
        JLabel instructionLabel = new JLabel("Right-click on a reservation to Check-in/Check-out/Cancel");
        instructionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        instructionLabel.setForeground(new Color(127, 140, 141));
        instructionLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        
        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(instructionLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadComboBoxData() {
        try {
            // Load guests
            guestCombo.removeAllItems();
            List<Guest> guests = hotelService.getAllGuests();
            for (Guest guest : guests) {
                guestCombo.addItem(guest.getGuestId() + " - " + guest.getName());
            }
            
            // Load available rooms
            roomCombo.removeAllItems();
            List<Room> rooms = hotelService.getAvailableRooms();
            for (Room room : rooms) {
                roomCombo.addItem(room.getRoomId() + " - Room " + room.getRoomNumber() + 
                    " (" + room.getRoomType() + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private void searchAvailableRooms() {
        try {
            LocalDate checkIn = LocalDate.parse(checkInField.getText(), dateFormatter);
            LocalDate checkOut = LocalDate.parse(checkOutField.getText(), dateFormatter);
            
            List<Room> availableRooms = hotelService.searchAvailableRooms(checkIn, checkOut);
            
            roomCombo.removeAllItems();
            for (Room room : availableRooms) {
                roomCombo.addItem(room.getRoomId() + " - Room " + room.getRoomNumber() + 
                    " (" + room.getRoomType() + ") - ₹" + room.getPricePerNight());
            }
            
            if (availableRooms.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No rooms available for the selected dates!", 
                    "No Availability", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    availableRooms.size() + " room(s) available for the selected dates!", 
                    "Search Results", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid date format! Please use YYYY-MM-DD format.", 
                "Date Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void createReservation() {
        try {
            if (guestCombo.getSelectedItem() == null || roomCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a guest and room!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String guestStr = guestCombo.getSelectedItem().toString();
            String roomStr = roomCombo.getSelectedItem().toString();
            
            int guestId = Integer.parseInt(guestStr.split(" - ")[0]);
            int roomId = Integer.parseInt(roomStr.split(" - ")[0]);
            
            LocalDate checkIn = LocalDate.parse(checkInField.getText(), dateFormatter);
            LocalDate checkOut = LocalDate.parse(checkOutField.getText(), dateFormatter);
            
            int reservationId = hotelService.createReservation(guestId, roomId, checkIn, checkOut);
            
            Reservation reservation = hotelService.getReservation(reservationId);
            
            JOptionPane.showMessageDialog(this, 
                String.format("Reservation created successfully!\n\n" +
                    "Reservation ID: %d\n" +
                    "Guest: %s\n" +
                    "Room: %s\n" +
                    "Check-in: %s\n" +
                    "Check-out: %s\n" +
                    "Total Amount: ₹%.2f\n" +
                    "Number of Nights: %d", 
                    reservationId,
                    reservation.getGuest().getName(),
                    reservation.getRoom().getRoomNumber(),
                    reservation.getCheckInDate(),
                    reservation.getCheckOutDate(),
                    reservation.getTotalAmount(),
                    reservation.getNumberOfNights()),
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadReservations();
            loadComboBoxData();
            
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid date format! Please use YYYY-MM-DD format.", 
                "Date Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error creating reservation: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void performCheckIn() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a reservation!", 
                "Selection Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int reservationId = (int) tableModel.getValueAt(selectedRow, 0);
            hotelService.checkInReservation(reservationId);
            
            JOptionPane.showMessageDialog(this, 
                "Guest checked in successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            loadReservations();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void performCheckOut() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a reservation!", 
                "Selection Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int reservationId = (int) tableModel.getValueAt(selectedRow, 0);
            hotelService.checkOutReservation(reservationId);
            
            JOptionPane.showMessageDialog(this, 
                "Guest checked out successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            loadReservations();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelReservation() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a reservation!", 
                "Selection Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel this reservation?", 
            "Confirm Cancellation", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int reservationId = (int) tableModel.getValueAt(selectedRow, 0);
                hotelService.cancelReservation(reservationId);
                
                JOptionPane.showMessageDialog(this, 
                    "Reservation cancelled successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                loadReservations();
                loadComboBoxData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadReservations() {
        try {
            tableModel.setRowCount(0);
            List<Reservation> reservations = hotelService.getAllReservations();
            
            for (Reservation res : reservations) {
                tableModel.addRow(new Object[]{
                    res.getReservationId(),
                    res.getGuest().getName(),
                    res.getRoom().getRoomNumber(),
                    res.getCheckInDate(),
                    res.getCheckOutDate(),
                    "₹" + res.getTotalAmount(),
                    res.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading reservations: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        checkInField.setText(LocalDate.now().plusDays(1).toString());
        checkOutField.setText(LocalDate.now().plusDays(3).toString());
        if (guestCombo.getItemCount() > 0) guestCombo.setSelectedIndex(0);
        if (roomCombo.getItemCount() > 0) roomCombo.setSelectedIndex(0);
    }
}