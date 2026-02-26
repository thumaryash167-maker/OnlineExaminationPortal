package views.admin;

import controllers.UserController;
import models.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Admin Panel
 * Provides administrative functionality to manage users and system
 */
public class AdminPanel extends JPanel {
    
    private User currentUser;
    private JTabbedPane tabbedPane;
    
    public AdminPanel(User user) {
        this.currentUser = user;
        initializeComponents();
        setupLayout();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        // Add sub-tabs for admin functionality
        tabbedPane.addTab("Manage Users", new ManageUsersPanel());
        tabbedPane.addTab("System Statistics", new SystemStatsPanel());
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Administrator Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // Inner class for Manage Users tab
    private class ManageUsersPanel extends JPanel {
        private JTable usersTable;
        private DefaultTableModel tableModel;
        private JButton refreshButton;
        private JButton activateButton;
        private JButton deactivateButton;
        private JButton deleteUserButton;
        private JButton viewUserDetailsButton;
        private JButton resetPasswordButton;
        private JComboBox<String> roleFilter;
        private JLabel statusLabel;
        
        public ManageUsersPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadUsersData();
        }
        
        private void initializeComponents() {
            String[] columnNames = {"ID", "Username", "Full Name", "Email", "Role", "Status", "Created Date"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            usersTable = new JTable(tableModel);
            usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            usersTable.setRowHeight(25);
            
            refreshButton = new JButton("Refresh");
            refreshButton.setBackground(new Color(0, 123, 255));
            refreshButton.setForeground(Color.WHITE);
            
            activateButton = new JButton("Activate User");
            activateButton.setBackground(new Color(40, 167, 69));
            activateButton.setForeground(Color.WHITE);
            
            deactivateButton = new JButton("Deactivate User");
            deactivateButton.setBackground(new Color(220, 53, 69));
            deactivateButton.setForeground(Color.WHITE);
            
            deleteUserButton = new JButton("Delete User");
            deleteUserButton.setBackground(new Color(139, 0, 0));
            deleteUserButton.setForeground(Color.WHITE);
            deleteUserButton.setFont(new Font("Arial", Font.BOLD, 12));
            
            viewUserDetailsButton = new JButton("View Details");
            viewUserDetailsButton.setBackground(new Color(255, 193, 7));
            viewUserDetailsButton.setForeground(Color.BLACK);
            
            resetPasswordButton = new JButton("Reset Password");
            resetPasswordButton.setBackground(new Color(108, 117, 125));
            resetPasswordButton.setForeground(Color.WHITE);
            
            roleFilter = new JComboBox<>(new String[]{"All Roles", "ADMIN", "TEACHER", "STUDENT"});
            
            statusLabel = new JLabel("Ready");
            statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            statusLabel.setForeground(new Color(108, 117, 125));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            // Filter and status panel
            JPanel filterPanel = new JPanel(new BorderLayout());
            filterPanel.setBackground(Color.WHITE);
            filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            
            JPanel filterLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            filterLeftPanel.setBackground(Color.WHITE);
            filterLeftPanel.add(new JLabel("Filter by Role:"));
            filterLeftPanel.add(roleFilter);
            filterLeftPanel.add(Box.createHorizontalStrut(20));
            filterLeftPanel.add(refreshButton);
            
            JPanel filterRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            filterRightPanel.setBackground(Color.WHITE);
            filterRightPanel.add(statusLabel);
            
            filterPanel.add(filterLeftPanel, BorderLayout.WEST);
            filterPanel.add(filterRightPanel, BorderLayout.EAST);
            
            // Table panel
            JScrollPane scrollPane = new JScrollPane(usersTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
            
            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
            
            buttonPanel.add(activateButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(deactivateButton);
            
            add(filterPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadUsersData();
                }
            });
            
            roleFilter.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadUsersData();
                }
            });
            
            activateButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    updateUserStatus(true);
                }
            });
            
            deactivateButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    updateUserStatus(false);
                }
            });
        }
        
        private void loadUsersData() {
            tableModel.setRowCount(0);
            
            String selectedRole = (String) roleFilter.getSelectedItem();
            List<User> users;
            
            if ("All Roles".equals(selectedRole)) {
                users = UserController.getAllUsers();
            } else {
                users = UserController.getUsersByRole(User.Role.valueOf(selectedRole));
            }
            
            for (User user : users) {
                Object[] rowData = {
                    user.getUserId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.isActive() ? "Active" : "Inactive",
                    user.getCreatedAt()
                };
                tableModel.addRow(rowData);
            }
        }
        
        private void updateUserStatus(boolean isActive) {
            int selectedRow = usersTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a user!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String username = (String) tableModel.getValueAt(selectedRow, 1);
            
            // Don't allow admin to deactivate themselves
            if (userId == currentUser.getUserId() && !isActive) {
                JOptionPane.showMessageDialog(this, 
                    "You cannot deactivate your own account!", 
                    "Operation Not Allowed", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String action = isActive ? "activate" : "deactivate";
            int option = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to " + action + " user: " + username + "?", 
                "Confirm Action", 
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                if (UserController.updateUserStatus(userId, isActive)) {
                    JOptionPane.showMessageDialog(this, 
                        "User " + action + "d successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadUsersData(); // Refresh table
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to " + action + " user!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    // Inner class for System Statistics tab
    private class SystemStatsPanel extends JPanel {
        private JLabel totalUsersLabel;
        private JLabel totalAdminsLabel;
        private JLabel totalTeachersLabel;
        private JLabel totalStudentsLabel;
        private JLabel activeUsersLabel;
        private JButton refreshStatsButton;
        
        public SystemStatsPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadStatistics();
        }
        
        private void initializeComponents() {
            totalUsersLabel = new JLabel("Total Users: -");
            totalAdminsLabel = new JLabel("Total Admins: -");
            totalTeachersLabel = new JLabel("Total Teachers: -");
            totalStudentsLabel = new JLabel("Total Students: -");
            activeUsersLabel = new JLabel("Active Users: -");
            
            // Style labels
            Font labelFont = new Font("Arial", Font.PLAIN, 16);
            totalUsersLabel.setFont(labelFont);
            totalAdminsLabel.setFont(labelFont);
            totalTeachersLabel.setFont(labelFont);
            totalStudentsLabel.setFont(labelFont);
            activeUsersLabel.setFont(labelFont);
            
            refreshStatsButton = new JButton("Refresh Statistics");
            refreshStatsButton.setBackground(new Color(0, 123, 255));
            refreshStatsButton.setForeground(Color.WHITE);
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JPanel statsPanel = new JPanel(new GridBagLayout());
            statsPanel.setBackground(Color.WHITE);
            statsPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);
            gbc.anchor = GridBagConstraints.WEST;
            
            gbc.gridx = 0; gbc.gridy = 0;
            statsPanel.add(totalUsersLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            statsPanel.add(totalAdminsLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            statsPanel.add(totalTeachersLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 3;
            statsPanel.add(totalStudentsLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 4;
            statsPanel.add(activeUsersLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 5;
            gbc.insets = new Insets(30, 15, 15, 15);
            statsPanel.add(refreshStatsButton, gbc);
            
            add(statsPanel, BorderLayout.CENTER);
        }
        
        private void setupEventHandlers() {
            refreshStatsButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadStatistics();
                }
            });
        }
        
        private void loadStatistics() {
            List<User> allUsers = UserController.getAllUsers();
            List<User> admins = UserController.getUsersByRole(User.Role.ADMIN);
            List<User> teachers = UserController.getUsersByRole(User.Role.TEACHER);
            List<User> students = UserController.getUsersByRole(User.Role.STUDENT);
            
            long activeUsers = allUsers.stream().filter(User::isActive).count();
            
            totalUsersLabel.setText("Total Users: " + allUsers.size());
            totalAdminsLabel.setText("Total Admins: " + admins.size());
            totalTeachersLabel.setText("Total Teachers: " + teachers.size());
            totalStudentsLabel.setText("Total Students: " + students.size());
            activeUsersLabel.setText("Active Users: " + activeUsers);
        }
    }
}
