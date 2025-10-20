package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import service.HotelService;
import model.Guest;

public class GuestPanel extends JPanel {
    private HotelService hotelService;
    private JTable guestTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, phoneField, idProofField, addressField, searchField;
    
    public GuestPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.getBackgroundColor());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        loadGuests();
    }
    
    private void initComponents() {
        // Title and Search Panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("👥 Guest Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton searchBtn = new JButton("🔍 Search");
        MainFrame.styleButton(searchBtn, MainFrame.getPrimaryColor(), Color.WHITE);
        searchBtn.addActionListener(e -> searchGuests());
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        MainFrame.styleButton(refreshBtn, MainFrame.getAccentColor(), Color.WHITE);
        refreshBtn.addActionListener(e -> loadGuests());
        
        searchPanel.add(new JLabel("Search by Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Split pane for form and table
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setOpaque(false);
        
        // Left: Form Panel
        JPanel formPanel = createFormPanel();
        splitPane.setLeftComponent(formPanel);
        
        // Right: Table Panel
        JPanel tablePanel = createTablePanel();
        splitPane.setRightComponent(tablePanel);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel formTitle = new JLabel("Add New Guest");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(MainFrame.getPrimaryColor());
        
        JPanel formContent = new JPanel(new GridLayout(6, 2, 10, 15));
        formContent.setOpaque(false);
        
        // Create form fields
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        idProofField = new JTextField();
        addressField = new JTextField();
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        
        JLabel[] labels = {
            new JLabel("Name:"),
            new JLabel("Email:"),
            new JLabel("Phone:"),
            new JLabel("ID Proof:"),
            new JLabel("Address:")
        };
        
        JTextField[] fields = {nameField, emailField, phoneField, idProofField, addressField};
        
        for (int i = 0; i < labels.length; i++) {
            labels[i].setFont(labelFont);
            labels[i].setForeground(MainFrame.getTextColor());
            fields[i].setFont(fieldFont);
            formContent.add(labels[i]);
            formContent.add(fields[i]);
        }
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton addBtn = new JButton("➕ Add Guest");
        MainFrame.styleButton(addBtn, MainFrame.getAccentColor(), Color.WHITE);
        addBtn.addActionListener(e -> addGuest());
        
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
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel tableTitle = new JLabel("All Guests");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(MainFrame.getPrimaryColor());
        
        // Create table
        String[] columns = {"ID", "Name", "Email", "Phone", "ID Proof", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        guestTable = new JTable(tableModel);
        guestTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        guestTable.setRowHeight(30);
        guestTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        guestTable.getTableHeader().setBackground(MainFrame.getPrimaryColor());
        guestTable.getTableHeader().setForeground(Color.WHITE);
        guestTable.setSelectionBackground(new Color(52, 152, 219, 100));
        guestTable.setGridColor(new Color(189, 195, 199));
        
        JScrollPane scrollPane = new JScrollPane(guestTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        
        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addGuest() {
        try {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String idProof = idProofField.getText().trim();
            String address = addressField.getText().trim();
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || idProof.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in all required fields!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int guestId = hotelService.registerGuest(name, email, phone, idProof, address);
            
            JOptionPane.showMessageDialog(this, 
                "Guest added successfully!\nGuest ID: " + guestId, 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadGuests();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error adding guest: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadGuests() {
        try {
            tableModel.setRowCount(0);
            List<Guest> guests = hotelService.getAllGuests();
            
            for (Guest guest : guests) {
                tableModel.addRow(new Object[]{
                    guest.getGuestId(),
                    guest.getName(),
                    guest.getEmail(),
                    guest.getPhone(),
                    guest.getIdProof(),
                    guest.getAddress()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading guests: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchGuests() {
        try {
            String searchName = searchField.getText().trim();
            if (searchName.isEmpty()) {
                loadGuests();
                return;
            }
            
            tableModel.setRowCount(0);
            List<Guest> guests = hotelService.searchGuests(searchName);
            
            for (Guest guest : guests) {
                tableModel.addRow(new Object[]{
                    guest.getGuestId(),
                    guest.getName(),
                    guest.getEmail(),
                    guest.getPhone(),
                    guest.getIdProof(),
                    guest.getAddress()
                });
            }
            
            if (guests.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No guests found with name: " + searchName, 
                    "Search Result", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error searching guests: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        idProofField.setText("");
        addressField.setText("");
    }
}