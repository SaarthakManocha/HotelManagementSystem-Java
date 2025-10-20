package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import service.HotelService;
import model.Room;
import model.RoomType;
import model.RoomStatus;

public class RoomPanel extends JPanel {
    private HotelService hotelService;
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JTextField roomNumberField, priceField, amenitiesField;
    private JComboBox<RoomType> roomTypeCombo;
    private JComboBox<RoomStatus> roomStatusCombo;
    
    public RoomPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.getBackgroundColor());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        loadRooms();
    }
    
    private void initComponents() {
        // Title Panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("🏨 Room Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        MainFrame.styleButton(refreshBtn, MainFrame.getAccentColor(), Color.WHITE);
        refreshBtn.addActionListener(e -> loadRooms());
        
        buttonPanel.add(refreshBtn);
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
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
        
        JLabel formTitle = new JLabel("Add New Room");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(MainFrame.getPrimaryColor());
        
        JPanel formContent = new JPanel(new GridLayout(6, 2, 10, 15));
        formContent.setOpaque(false);
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        
        // Room Number
        JLabel roomNumLabel = new JLabel("Room Number:");
        roomNumLabel.setFont(labelFont);
        roomNumberField = new JTextField();
        roomNumberField.setFont(fieldFont);
        
        // Room Type
        JLabel typeLabel = new JLabel("Room Type:");
        typeLabel.setFont(labelFont);
        roomTypeCombo = new JComboBox<>(RoomType.values());
        roomTypeCombo.setFont(fieldFont);
        roomTypeCombo.addActionListener(e -> updatePriceFromType());
        
        // Price
        JLabel priceLabel = new JLabel("Price per Night:");
        priceLabel.setFont(labelFont);
        priceField = new JTextField();
        priceField.setFont(fieldFont);
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(labelFont);
        roomStatusCombo = new JComboBox<>(RoomStatus.values());
        roomStatusCombo.setFont(fieldFont);
        
        // Amenities
        JLabel amenitiesLabel = new JLabel("Amenities:");
        amenitiesLabel.setFont(labelFont);
        amenitiesField = new JTextField();
        amenitiesField.setFont(fieldFont);
        
        formContent.add(roomNumLabel);
        formContent.add(roomNumberField);
        formContent.add(typeLabel);
        formContent.add(roomTypeCombo);
        formContent.add(priceLabel);
        formContent.add(priceField);
        formContent.add(statusLabel);
        formContent.add(roomStatusCombo);
        formContent.add(amenitiesLabel);
        formContent.add(amenitiesField);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton addBtn = new JButton("➕ Add Room");
        MainFrame.styleButton(addBtn, MainFrame.getAccentColor(), Color.WHITE);
        addBtn.addActionListener(e -> addRoom());
        
        JButton clearBtn = new JButton("🗑️ Clear");
        MainFrame.styleButton(clearBtn, new Color(149, 165, 166), Color.WHITE);
        clearBtn.addActionListener(e -> clearForm());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(clearBtn);
        
        formContent.add(new JLabel());
        formContent.add(buttonPanel);
        
        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(20), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(formContent, BorderLayout.CENTER);
        
        // Set default price based on initial room type
        updatePriceFromType();
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel tableTitle = new JLabel("All Rooms");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(MainFrame.getPrimaryColor());
        
        String[] columns = {"ID", "Room Number", "Type", "Price/Night", "Status", "Amenities"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        roomTable = new JTable(tableModel);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roomTable.setRowHeight(30);
        roomTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        roomTable.getTableHeader().setBackground(MainFrame.getPrimaryColor());
        roomTable.getTableHeader().setForeground(Color.WHITE);
        roomTable.setSelectionBackground(new Color(52, 152, 219, 100));
        roomTable.setGridColor(new Color(189, 195, 199));
        
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        
        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updatePriceFromType() {
        RoomType selectedType = (RoomType) roomTypeCombo.getSelectedItem();
        if (selectedType != null) {
            priceField.setText(String.valueOf(selectedType.getBasePrice()));
        }
    }
    
    private void addRoom() {
        try {
            String roomNumber = roomNumberField.getText().trim();
            RoomType roomType = (RoomType) roomTypeCombo.getSelectedItem();
            String priceStr = priceField.getText().trim();
            String amenities = amenitiesField.getText().trim();
            
            if (roomNumber.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in all required fields!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double price = Double.parseDouble(priceStr);
            
            int roomId = hotelService.addRoom(roomNumber, roomType, price, amenities);
            
            JOptionPane.showMessageDialog(this, 
                "Room added successfully!\nRoom ID: " + roomId, 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadRooms();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid price format! Please enter a valid number.", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error adding room: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadRooms() {
        try {
            tableModel.setRowCount(0);
            List<Room> rooms = hotelService.getAllRooms();
            
            for (Room room : rooms) {
                tableModel.addRow(new Object[]{
                    room.getRoomId(),
                    room.getRoomNumber(),
                    room.getRoomType(),
                    "₹" + room.getPricePerNight(),
                    room.getStatus(),
                    room.getAmenities()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading rooms: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        roomNumberField.setText("");
        roomTypeCombo.setSelectedIndex(0);
        amenitiesField.setText("");
        updatePriceFromType();
    }
}