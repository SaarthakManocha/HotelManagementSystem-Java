package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import service.HotelService;
import model.*;

public class PaymentPanel extends JPanel {
    private HotelService hotelService;
    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> reservationCombo, paymentMethodCombo;
    private JTextField amountField;
    private JLabel totalAmountLabel, totalPaidLabel, remainingLabel;
    
    public PaymentPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.getBackgroundColor());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        loadPayments();
    }
    
    private void initComponents() {
        // Title Panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("💳 Payment Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        MainFrame.styleButton(refreshBtn, MainFrame.getAccentColor(), Color.WHITE);
        refreshBtn.addActionListener(e -> {
            loadPayments();
            loadReservations();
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
        
        JLabel formTitle = new JLabel("Process Payment");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(MainFrame.getPrimaryColor());
        
        JPanel formContent = new JPanel(new GridLayout(8, 2, 10, 15));
        formContent.setOpaque(false);
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        
        // Reservation Selection
        JLabel resLabel = new JLabel("Select Reservation:");
        resLabel.setFont(labelFont);
        reservationCombo = new JComboBox<>();
        reservationCombo.setFont(fieldFont);
        reservationCombo.addActionListener(e -> updatePaymentInfo());
        
        // Payment Info Display
        JLabel totalLabel = new JLabel("Total Amount:");
        totalLabel.setFont(labelFont);
        totalAmountLabel = new JLabel("₹0.00");
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalAmountLabel.setForeground(MainFrame.getPrimaryColor());
        
        JLabel paidLabel = new JLabel("Total Paid:");
        paidLabel.setFont(labelFont);
        totalPaidLabel = new JLabel("₹0.00");
        totalPaidLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalPaidLabel.setForeground(MainFrame.getAccentColor());
        
        JLabel remLabel = new JLabel("Remaining:");
        remLabel.setFont(labelFont);
        remainingLabel = new JLabel("₹0.00");
        remainingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        remainingLabel.setForeground(new Color(231, 76, 60));
        
        // Payment Amount
        JLabel amountLabel = new JLabel("Payment Amount:");
        amountLabel.setFont(labelFont);
        amountField = new JTextField();
        amountField.setFont(fieldFont);
        
        // Payment Method
        JLabel methodLabel = new JLabel("Payment Method:");
        methodLabel.setFont(labelFont);
        paymentMethodCombo = new JComboBox<>(new String[]{
            "Cash", "Credit Card", "Debit Card", "UPI", "Net Banking"
        });
        paymentMethodCombo.setFont(fieldFont);
        
        formContent.add(resLabel);
        formContent.add(reservationCombo);
        formContent.add(totalLabel);
        formContent.add(totalAmountLabel);
        formContent.add(paidLabel);
        formContent.add(totalPaidLabel);
        formContent.add(remLabel);
        formContent.add(remainingLabel);
        formContent.add(amountLabel);
        formContent.add(amountField);
        formContent.add(methodLabel);
        formContent.add(paymentMethodCombo);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton processBtn = new JButton("💰 Process Payment");
        MainFrame.styleButton(processBtn, MainFrame.getAccentColor(), Color.WHITE);
        processBtn.addActionListener(e -> processPayment());
        
        JButton clearBtn = new JButton("🗑️ Clear");
        MainFrame.styleButton(clearBtn, new Color(149, 165, 166), Color.WHITE);
        clearBtn.addActionListener(e -> clearForm());
        
        buttonPanel.add(processBtn);
        buttonPanel.add(clearBtn);
        
        formContent.add(new JLabel());
        formContent.add(buttonPanel);
        
        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(20), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(formContent, BorderLayout.CENTER);
        
        // Load reservations
        loadReservations();
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.getPrimaryColor(), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel tableTitle = new JLabel("Payment History");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(MainFrame.getPrimaryColor());
        
        String[] columns = {"ID", "Reservation ID", "Guest", "Amount Paid", "Date", "Method", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        paymentTable = new JTable(tableModel);
        paymentTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        paymentTable.setRowHeight(30);
        paymentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        paymentTable.getTableHeader().setBackground(MainFrame.getPrimaryColor());
        paymentTable.getTableHeader().setForeground(Color.WHITE);
        paymentTable.setSelectionBackground(new Color(52, 152, 219, 100));
        paymentTable.setGridColor(new Color(189, 195, 199));
        
        JScrollPane scrollPane = new JScrollPane(paymentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        
        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.BEFORE_FIRST_LINE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadReservations() {
        try {
            reservationCombo.removeAllItems();
            List<Reservation> reservations = hotelService.getActiveReservations();
            
            for (Reservation res : reservations) {
                reservationCombo.addItem(res.getReservationId() + " - " + 
                    res.getGuest().getName() + " - Room " + res.getRoom().getRoomNumber());
            }
            
            if (reservations.isEmpty()) {
                reservationCombo.addItem("No active reservations");
            }
            
            updatePaymentInfo();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private void updatePaymentInfo() {
        try {
            if (reservationCombo.getSelectedItem() == null || 
                reservationCombo.getSelectedItem().toString().equals("No active reservations")) {
                totalAmountLabel.setText("₹0.00");
                totalPaidLabel.setText("₹0.00");
                remainingLabel.setText("₹0.00");
                amountField.setText("");
                return;
            }
            
            String resStr = reservationCombo.getSelectedItem().toString();
            int reservationId = Integer.parseInt(resStr.split(" - ")[0]);
            
            Reservation reservation = hotelService.getReservation(reservationId);
            double totalPaid = hotelService.getTotalPaid(reservationId);
            double remaining = hotelService.getRemainingAmount(reservationId);
            
            totalAmountLabel.setText(String.format("₹%.2f", reservation.getTotalAmount()));
            totalPaidLabel.setText(String.format("₹%.2f", totalPaid));
            remainingLabel.setText(String.format("₹%.2f", remaining));
            amountField.setText(String.format("%.2f", remaining));
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private void processPayment() {
        try {
            if (reservationCombo.getSelectedItem() == null || 
                reservationCombo.getSelectedItem().toString().equals("No active reservations")) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a reservation!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String resStr = reservationCombo.getSelectedItem().toString();
            int reservationId = Integer.parseInt(resStr.split(" - ")[0]);
            
            String amountStr = amountField.getText().trim();
            if (amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter payment amount!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double amount = Double.parseDouble(amountStr);
            String method = paymentMethodCombo.getSelectedItem().toString();
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Payment amount must be greater than zero!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int paymentId = hotelService.processPayment(reservationId, amount, method);
            
            double newRemaining = hotelService.getRemainingAmount(reservationId);
            
            JOptionPane.showMessageDialog(this, 
                String.format("Payment processed successfully!\n\n" +
                    "Payment ID: %d\n" +
                    "Amount Paid: ₹%.2f\n" +
                    "Payment Method: %s\n" +
                    "Remaining Amount: ₹%.2f", 
                    paymentId, amount, method, newRemaining),
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadPayments();
            loadReservations();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid amount format! Please enter a valid number.", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error processing payment: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadPayments() {
        try {
            tableModel.setRowCount(0);
            List<Payment> payments = hotelService.getReservationPayments(1);
            
            // Get all payments from all reservations
            List<Reservation> reservations = hotelService.getAllReservations();
            for (Reservation res : reservations) {
                List<Payment> resPayments = hotelService.getReservationPayments(res.getReservationId());
                for (Payment payment : resPayments) {
                    tableModel.addRow(new Object[]{
                        payment.getPaymentId(),
                        payment.getReservation().getReservationId(),
                        payment.getReservation().getGuest().getName(),
                        String.format("₹%.2f", payment.getAmountPaid()),
                        payment.getPaymentDate(),
                        payment.getPaymentMethod(),
                        payment.getStatus()
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading payments: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void clearForm() {
        amountField.setText("");
        if (reservationCombo.getItemCount() > 0) {
            reservationCombo.setSelectedIndex(0);
        }
        paymentMethodCombo.setSelectedIndex(0);
        updatePaymentInfo();
    }
}