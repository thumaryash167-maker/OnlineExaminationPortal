package views.student;

import models.User;
import models.Exam;
import controllers.ExamController;
import views.ExamForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Student Panel
 * Provides functionality for students to view exams, take exams, and check results
 */
public class StudentPanel extends JPanel {
    
    private User currentUser;
    private JTabbedPane tabbedPane;
    
    public StudentPanel(User user) {
        this.currentUser = user;
        initializeComponents();
        setupLayout();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        // Add sub-tabs for student functionality
        tabbedPane.addTab("Available Exams", new AvailableExamsPanel());
        tabbedPane.addTab("My Results", new MyResultsPanel());
        tabbedPane.addTab("Performance", new PerformancePanel());
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Student Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // Inner class for Available Exams tab
    private class AvailableExamsPanel extends JPanel {
        private JTable examsTable;
        private DefaultTableModel tableModel;
        private JButton refreshButton;
        private JButton startExamButton;
        
        public AvailableExamsPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadAvailableExams();
        }
        
        private void initializeComponents() {
            String[] columnNames = {"Exam ID", "Title", "Subject", "Teacher", "Start Time", "Duration", "Status"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            examsTable = new JTable(tableModel);
            examsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            examsTable.setRowHeight(25);
            
            refreshButton = new JButton("Refresh");
            refreshButton.setBackground(new Color(0, 123, 255));
            refreshButton.setForeground(Color.WHITE);
            
            startExamButton = new JButton("Start Exam");
            startExamButton.setBackground(new Color(40, 167, 69));
            startExamButton.setForeground(Color.WHITE);
            startExamButton.setFont(new Font("Arial", Font.BOLD, 14));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JScrollPane scrollPane = new JScrollPane(examsTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
            
            buttonPanel.add(refreshButton);
            buttonPanel.add(Box.createHorizontalStrut(15));
            buttonPanel.add(startExamButton);
            
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadAvailableExams();
                }
            });
            
            startExamButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    startSelectedExam();
                }
            });
        }
        
        private void loadAvailableExams() {
            System.out.println("[DEBUG] StudentPanel: loadAvailableExams() called");
            tableModel.setRowCount(0);
            
            try {
                // Get active exams that are available for students
                System.out.println("[DEBUG] StudentPanel: Calling ExamController.getActiveExams()");
                List<Exam> activeExams = ExamController.getActiveExams();
                System.out.println("[DEBUG] StudentPanel: Received " + activeExams.size() + " exams from controller");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                
                for (Exam exam : activeExams) {
                    String status = "Not Available";
                    LocalDateTime now = LocalDateTime.now();
                    
                    System.out.println("[DEBUG] Processing exam: " + exam.getExamTitle() + 
                                     ", Current time: " + now + 
                                     ", Start: " + exam.getStartTime() + 
                                     ", End: " + exam.getEndTime());
                    
                    if (now.isBefore(exam.getStartTime())) {
                        status = "Scheduled";
                    } else if (now.isAfter(exam.getStartTime()) && now.isBefore(exam.getEndTime())) {
                        status = "Available";
                    } else if (now.isAfter(exam.getEndTime())) {
                        status = "Expired";
                    }
                    
                    System.out.println("[DEBUG] Exam status: " + status);
                    
                    Object[] row = {
                        exam.getExamId(),
                        exam.getExamTitle(),
                        exam.getSubject(),
                        "Teacher", // We'll get teacher name from database in next update
                        exam.getStartTime().format(formatter),
                        exam.getDurationMinutes() + " min",
                        status
                    };
                    
                    System.out.println("[DEBUG] Adding row to table: " + java.util.Arrays.toString(row));
                    tableModel.addRow(row);
                }
                
                System.out.println("[DEBUG] Table now has " + tableModel.getRowCount() + " rows");
                
                if (activeExams.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "No exams are currently available.\nPlease check back later or contact your teacher.", 
                        "No Exams Available", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Show success message with count
                    String message = "Found " + activeExams.size() + " exam" + 
                                   (activeExams.size() == 1 ? "" : "s") + 
                                   " available.\n\nSelect an exam and click 'Start Exam' when ready.";
                    JOptionPane.showMessageDialog(this, message, "Exams Loaded", JOptionPane.INFORMATION_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error loading available exams: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
        
        private void startSelectedExam() {
            int selectedRow = examsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an exam to start!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Get exam details from selected row
            int examId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String examTitle = (String) tableModel.getValueAt(selectedRow, 1);
            String subject = (String) tableModel.getValueAt(selectedRow, 2);
            String status = (String) tableModel.getValueAt(selectedRow, 6);
            
            System.out.println("[DEBUG] Starting exam: ID=" + examId + ", Title=" + examTitle + ", Status=" + status);
            
            // Check if exam is available to start
            if (!status.equals("Available") && !status.equals("Scheduled")) {
                JOptionPane.showMessageDialog(this, 
                    "This exam is not available for taking.\nStatus: " + status, 
                    "Exam Not Available", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // For scheduled exams, allow early start with warning
            if (status.equals("Scheduled")) {
                int allowEarly = JOptionPane.showConfirmDialog(this,
                    "This exam is scheduled for later.\nDo you want to start it now?",
                    "Early Start",
                    JOptionPane.YES_NO_OPTION);
                if (allowEarly != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            int option = JOptionPane.showConfirmDialog(this, 
                "Are you ready to start the exam?\n\nExam: " + examTitle + "\nSubject: " + subject + "\n\nOnce started, you cannot pause or restart.", 
                "Start Exam", 
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                try {
                    // Get the full exam object from database
                    List<Exam> allExams = ExamController.getActiveExams();
                    Exam selectedExam = null;
                    
                    for (Exam exam : allExams) {
                        if (exam.getExamId() == examId) {
                            selectedExam = exam;
                            break;
                        }
                    }
                    
                    if (selectedExam == null) {
                        JOptionPane.showMessageDialog(this, 
                            "Error: Could not load exam details.", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    System.out.println("[DEBUG] Launching ExamForm for exam: " + selectedExam.getExamTitle());
                    
                    // Launch the exam form
                    ExamForm examForm = new ExamForm(currentUser, selectedExam);
                    examForm.setVisible(true);
                    
                } catch (Exception e) {
                    System.err.println("Error starting exam: " + e.getMessage());
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, 
                        "Error starting exam: " + e.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    // Inner class for My Results tab
    private class MyResultsPanel extends JPanel {
        private JTable resultsTable;
        private DefaultTableModel tableModel;
        private JButton refreshButton;
        private JButton viewDetailsButton;
        
        public MyResultsPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadMyResults();
        }
        
        private void initializeComponents() {
            String[] columnNames = {"Exam", "Subject", "Score", "Total", "Percentage", "Grade", "Date"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            resultsTable = new JTable(tableModel);
            resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            resultsTable.setRowHeight(25);
            
            refreshButton = new JButton("Refresh");
            refreshButton.setBackground(new Color(0, 123, 255));
            refreshButton.setForeground(Color.WHITE);
            
            viewDetailsButton = new JButton("View Details");
            viewDetailsButton.setBackground(new Color(255, 193, 7));
            viewDetailsButton.setForeground(Color.BLACK);
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JScrollPane scrollPane = new JScrollPane(resultsTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
            
            buttonPanel.add(refreshButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(viewDetailsButton);
            
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadMyResults();
                }
            });
            
            viewDetailsButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    viewResultDetails();
                }
            });
        }
        
        private void loadMyResults() {
            tableModel.setRowCount(0);
            
            String query = "SELECT r.*, e.exam_title, e.subject FROM results r " +
                          "JOIN exams e ON r.exam_id = e.exam_id " +
                          "WHERE r.student_id = ? ORDER BY r.created_at DESC";
            
            try (Connection conn = utils.DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, currentUser.getUserId());
                ResultSet rs = pstmt.executeQuery();
                
                int resultCount = 0;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                
                while (rs.next()) {
                    resultCount++;
                    Object[] row = {
                        rs.getString("exam_title"),
                        rs.getString("subject"),
                        rs.getInt("obtained_marks"),
                        rs.getInt("total_marks"),
                        String.format("%.1f%%", rs.getDouble("percentage")),
                        rs.getString("grade"),
                        rs.getTimestamp("end_time").toLocalDateTime().format(formatter)
                    };
                    tableModel.addRow(row);
                }
                
                if (resultCount == 0) {
                    JOptionPane.showMessageDialog(this, 
                        "No exam results found.\nTake some exams to see your results here.", 
                        "No Results", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Successfully loaded " + resultCount + " result(s).", 
                        "Results Loaded", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
                
            } catch (SQLException e) {
                System.err.println("Error loading student results: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error loading your results: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void viewResultDetails() {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a result to view details!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Get exam title from selected row to identify the exam
            String examTitle = (String) tableModel.getValueAt(selectedRow, 0);
            String subject = (String) tableModel.getValueAt(selectedRow, 1);
            
            // Query to get detailed result information
            String detailQuery = "SELECT r.*, e.exam_id, e.exam_title, e.subject FROM results r " +
                                "JOIN exams e ON r.exam_id = e.exam_id " +
                                "WHERE r.student_id = ? AND e.exam_title = ? AND e.subject = ?";
            
            try (Connection conn = utils.DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(detailQuery)) {
                
                pstmt.setInt(1, currentUser.getUserId());
                pstmt.setString(2, examTitle);
                pstmt.setString(3, subject);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int examId = rs.getInt("exam_id");
                    int totalQuestions = rs.getInt("total_questions");
                    int correctAnswers = rs.getInt("correct_answers");
                    int wrongAnswers = rs.getInt("wrong_answers");
                    int unanswered = rs.getInt("unanswered");
                    int obtainedMarks = rs.getInt("obtained_marks");
                    int totalMarks = rs.getInt("total_marks");
                    double percentage = rs.getDouble("percentage");
                    String grade = rs.getString("grade");
                    long timeTaken = rs.getLong("time_taken");
                    
                    // Create detailed result dialog
                    StringBuilder details = new StringBuilder();
                    details.append("Exam: ").append(examTitle).append("\n");
                    details.append("Subject: ").append(subject).append("\n\n");
                    details.append("Performance Summary:\n");
                    details.append("• Total Questions: ").append(totalQuestions).append("\n");
                    details.append("• Correct Answers: ").append(correctAnswers).append("\n");
                    details.append("• Wrong Answers: ").append(wrongAnswers).append("\n");
                    details.append("• Unanswered: ").append(unanswered).append("\n\n");
                    details.append("Scoring:\n");
                    details.append("• Marks Obtained: ").append(obtainedMarks).append("/").append(totalMarks).append("\n");
                    details.append("• Percentage: ").append(String.format("%.1f%%", percentage)).append("\n");
                    details.append("• Grade: ").append(grade != null ? grade : "Not Assigned").append("\n\n");
                    details.append("Time Information:\n");
                    details.append("• Time Taken: ").append(timeTaken).append(" minutes\n");
                    
                    // Show detailed result in a scrollable dialog
                    JTextArea textArea = new JTextArea(details.toString());
                    textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    textArea.setEditable(false);
                    textArea.setBackground(new Color(245, 245, 245));
                    textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(400, 300));
                    
                    JOptionPane.showMessageDialog(this, scrollPane, 
                        "Detailed Result - " + examTitle, 
                        JOptionPane.INFORMATION_MESSAGE);
                        
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Could not find detailed information for the selected result.", 
                        "Result Not Found", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException e) {
                System.err.println("Error loading result details: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error loading result details: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Inner class for Performance tab
    private class PerformancePanel extends JPanel {
        private JLabel averageScoreLabel;
        private JLabel totalExamsLabel;
        private JLabel bestSubjectLabel;
        private JLabel improvementAreaLabel;
        private JButton refreshButton;
        
        public PerformancePanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadPerformanceData();
        }
        
        private void initializeComponents() {
            averageScoreLabel = new JLabel("Average Score: -");
            totalExamsLabel = new JLabel("Total Exams Taken: -");
            bestSubjectLabel = new JLabel("Best Subject: -");
            improvementAreaLabel = new JLabel("Area for Improvement: -");
            
            // Style labels
            Font labelFont = new Font("Arial", Font.PLAIN, 16);
            averageScoreLabel.setFont(labelFont);
            totalExamsLabel.setFont(labelFont);
            bestSubjectLabel.setFont(labelFont);
            improvementAreaLabel.setFont(labelFont);
            
            refreshButton = new JButton("Refresh Performance");
            refreshButton.setBackground(new Color(0, 123, 255));
            refreshButton.setForeground(Color.WHITE);
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JPanel performancePanel = new JPanel(new GridBagLayout());
            performancePanel.setBackground(Color.WHITE);
            performancePanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);
            gbc.anchor = GridBagConstraints.WEST;
            
            gbc.gridx = 0; gbc.gridy = 0;
            performancePanel.add(totalExamsLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            performancePanel.add(averageScoreLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            performancePanel.add(bestSubjectLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 3;
            performancePanel.add(improvementAreaLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.insets = new Insets(30, 15, 15, 15);
            performancePanel.add(refreshButton, gbc);
            
            add(performancePanel, BorderLayout.CENTER);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadPerformanceData();
                }
            });
        }
        
        private void loadPerformanceData() {
            try (Connection conn = utils.DatabaseConnection.getConnection()) {
                
                // Query for performance statistics
                String statsQuery = "SELECT " +
                                   "COUNT(*) as total_exams, " +
                                   "AVG(percentage) as avg_percentage, " +
                                   "MAX(percentage) as best_percentage, " +
                                   "MIN(percentage) as lowest_percentage, " +
                                   "SUM(obtained_marks) as total_marks_obtained, " +
                                   "SUM(total_marks) as total_marks_possible " +
                                   "FROM results WHERE student_id = ?";
                
                try (PreparedStatement pstmt = conn.prepareStatement(statsQuery)) {
                    pstmt.setInt(1, currentUser.getUserId());
                    ResultSet rs = pstmt.executeQuery();
                    
                    if (rs.next()) {
                        int totalExams = rs.getInt("total_exams");
                        double avgPercentage = rs.getDouble("avg_percentage");
                        double bestPercentage = rs.getDouble("best_percentage");
                        double lowestPercentage = rs.getDouble("lowest_percentage");
                        int totalMarksObtained = rs.getInt("total_marks_obtained");
                        int totalMarksPossible = rs.getInt("total_marks_possible");
                        
                        // Update labels with statistics
                        totalExamsLabel.setText("Total Exams Taken: " + totalExams);
                        
                        if (totalExams > 0) {
                            averageScoreLabel.setText(String.format("Average Score: %.1f%% (%d/%d marks)", 
                                avgPercentage, totalMarksObtained, totalMarksPossible));
                        } else {
                            averageScoreLabel.setText("Average Score: No exams taken yet");
                        }
                        
                        // Find best and worst performing subjects
                        String subjectQuery = "SELECT e.subject, AVG(r.percentage) as avg_perc " +
                                             "FROM results r JOIN exams e ON r.exam_id = e.exam_id " +
                                             "WHERE r.student_id = ? GROUP BY e.subject " +
                                             "ORDER BY avg_perc DESC";
                        
                        try (PreparedStatement subjectStmt = conn.prepareStatement(subjectQuery)) {
                            subjectStmt.setInt(1, currentUser.getUserId());
                            ResultSet subjectRs = subjectStmt.executeQuery();
                            
                            String bestSubject = "None";
                            String improvementArea = "None";
                            double bestSubjectAvg = 0;
                            double worstSubjectAvg = 100;
                            
                            boolean first = true;
                            while (subjectRs.next()) {
                                String subject = subjectRs.getString("subject");
                                double avgPerc = subjectRs.getDouble("avg_perc");
                                
                                if (first) {
                                    bestSubject = subject + " (" + String.format("%.1f%%", avgPerc) + ")";
                                    bestSubjectAvg = avgPerc;
                                    first = false;
                                }
                                
                                if (avgPerc < worstSubjectAvg) {
                                    improvementArea = subject + " (" + String.format("%.1f%%", avgPerc) + ")";
                                    worstSubjectAvg = avgPerc;
                                }
                            }
                            
                            bestSubjectLabel.setText("Best Subject: " + bestSubject);
                            improvementAreaLabel.setText("Area for Improvement: " + improvementArea);
                        }
                        
                        if (totalExams == 0) {
                            JOptionPane.showMessageDialog(this, 
                                "No exam results found to analyze.\nTake some exams to see your performance statistics.", 
                                "No Data", 
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
                
            } catch (SQLException e) {
                System.err.println("Error loading performance data: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error loading performance data: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
