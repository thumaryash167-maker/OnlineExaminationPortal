/**
 * Online Examination Portal
 * Main Application Class
 * 
 * This application provides an examination system with three roles:
 * - Admin: Manage users and system
 * - Teacher: Create exams and view results
 * - Student: Take exams and view performance
 */

import views.LoginForm;
import javax.swing.*;

public class OnlineExaminationPortal {
    
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.out.println("Could not set system look and feel: " + e.getMessage());
        }
        
        // Start the application with login form
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}
