package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import service.HotelService;

public class DashboardPanel extends JPanel {
    private HotelService hotelService;
    
    public DashboardPanel(HotelService hotelService) {
        this.hotelService = hotelService;
        setLayout(new BorderLayout(20, 20));
        setBackground(MainFrame.getBackgroundColor());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
    }
    
    private void initComponents() {
        // Title
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setOpaque(false);
        
        try {
            int totalRooms = hotelService.getTotalRooms();
            int occupiedRooms = hotelService.getOccupiedRoomsCount();
            double occupancyRate = hotelService.getOccupancyRate();
            double totalRevenue = hotelService.getTotalRevenue();
            
            statsPanel.add(createStatCard("Total Rooms", String.valueOf(totalRooms), 
                new Color(52, 152, 219), "🏨"));
            statsPanel.add(createStatCard("Occupied Rooms", String.valueOf(occupiedRooms), 
                new Color(230, 126, 34), "🔑"));
            statsPanel.add(createStatCard("Occupancy Rate", 
                String.format("%.1f%%", occupancyRate), 
                new Color(46, 204, 113), "📊"));
            statsPanel.add(createStatCard("Total Revenue", 
                String.format("₹%.2f", totalRevenue), 
                new Color(155, 89, 182), "💰"));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        add(statsPanel, BorderLayout.CENTER);
        
        // Welcome message
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setOpaque(false);
        welcomePanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JTextArea welcomeText = new JTextArea();
        welcomeText.setText("Welcome to the Hotel Management System!\n\n" +
                "Use the tabs above to:\n" +
                "• Manage guests and their information\n" +
                "• Add and update room details\n" +
                "• Create and manage reservations\n" +
                "• Process payments and view transaction history\n\n" +
                "All changes are saved automatically to the database.");
        welcomeText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeText.setForeground(MainFrame.getTextColor());
        welcomeText.setEditable(false);
        welcomeText.setOpaque(false);
        welcomeText.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        welcomePanel.add(welcomeText, BorderLayout.CENTER);
        add(welcomePanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatCard(String title, String value, Color color, String emoji) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(color, 3),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        // Emoji and title
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        
        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(MainFrame.getTextColor());
        
        topPanel.add(emojiLabel);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(titleLabel);
        
        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
}