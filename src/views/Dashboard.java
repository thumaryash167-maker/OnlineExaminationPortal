package views;

import models.User;
import views.admin.AdminPanel;
import views.teacher.TeacherPanel;
import views.student.StudentPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main Dashboard
 * Provides role-based interface for users
 */
public class Dashboard extends JFrame {
    
    private User currentUser;
    private JTabbedPane tabbedPane;
    private JLabel welcomeLabel;
    private JButton logoutButton;
    
    public Dashboard(User user) {
        this.currentUser = user;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
    }
    
    private void initializeComponents() {
        welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")", JLabel.LEFT);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(0, 102, 204));
        
        logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(204, 0, 0));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        tabbedPane = new JTabbedPane();
        
        // Add role-based tabs
        switch (currentUser.getRole()) {
            case ADMIN:
                tabbedPane.addTab("Admin Panel", new AdminPanel(currentUser));
                break;
                
            case TEACHER:
                tabbedPane.addTab("Teacher Panel", new TeacherPanel(currentUser));
                break;
                
            case STUDENT:
                tabbedPane.addTab("Student Panel", new StudentPanel(currentUser));
                break;
        }
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogout();
            }
        });
    }
    
    private void setupFrame() {
        setTitle("Online Examination Portal - Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set minimum size
        setMinimumSize(new Dimension(800, 600));
    }
    
    private void performLogout() {
        int option = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginForm().setVisible(true);
        }
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
}
