package views.teacher;

import controllers.ExamController;
import models.User;
import models.Exam;
import views.teacher.QuestionManagementForm;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Teacher Panel
 * Provides functionality for teachers to manage exams and view results
 */
public class TeacherPanel extends JPanel {
    
    private User currentUser;
    private JTabbedPane tabbedPane;
    
    public TeacherPanel(User user) {
        this.currentUser = user;
        initializeComponents();
        setupLayout();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        // Add sub-tabs for teacher functionality
        tabbedPane.addTab("My Exams", new MyExamsPanel());
        tabbedPane.addTab("Create Exam", new CreateExamPanel());
        tabbedPane.addTab("View Results", new ViewResultsPanel());
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Teacher Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // Inner class for My Exams tab
    private class MyExamsPanel extends JPanel {
        private JTable examsTable;
        private DefaultTableModel tableModel;
        private JButton refreshButton;
        private JButton editExamButton;
        private JButton deleteExamButton;
        private JButton manageQuestionsButton;
        
        public MyExamsPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            loadExamsData();
        }
        
        private void initializeComponents() {
            String[] columnNames = {"ID", "Title", "Subject", "Start Time", "End Time", "Duration", "Status"};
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
            
            editExamButton = new JButton("Edit Exam");
            editExamButton.setBackground(new Color(255, 193, 7));
            editExamButton.setForeground(Color.BLACK);
            
            deleteExamButton = new JButton("Delete Exam");
            deleteExamButton.setBackground(new Color(220, 53, 69));
            deleteExamButton.setForeground(Color.WHITE);
            
            manageQuestionsButton = new JButton("Manage Questions");
            manageQuestionsButton.setBackground(new Color(40, 167, 69));
            manageQuestionsButton.setForeground(Color.WHITE);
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
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(manageQuestionsButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(editExamButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(deleteExamButton);
            
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadExamsData();
                }
            });
            
            editExamButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    editSelectedExam();
                }
            });
            
            deleteExamButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    deleteSelectedExam();
                }
            });
            
            manageQuestionsButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    manageQuestionsForSelectedExam();
                }
            });
        }
        
        private void loadExamsData() {
            tableModel.setRowCount(0);
            
            try {
                List<Exam> exams = ExamController.getExamsByTeacher(currentUser.getUserId());
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                
                for (Exam exam : exams) {
                    String status = exam.isActive() ? "Active" : "Inactive";
                    if (exam.getEndTime().isBefore(LocalDateTime.now())) {
                        status = "Completed";
                    } else if (exam.getStartTime().isAfter(LocalDateTime.now())) {
                        status = "Scheduled";
                    }
                    
                    Object[] row = {
                        exam.getExamId(),
                        exam.getExamTitle(),
                        exam.getSubject(),
                        exam.getStartTime().format(formatter),
                        exam.getEndTime().format(formatter),
                        exam.getDurationMinutes() + " min",
                        status
                    };
                    tableModel.addRow(row);
                }
                
                if (exams.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "No exams found. Create your first exam!", 
                        "Info", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error loading exams: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
        
        private void editSelectedExam() {
            int selectedRow = examsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an exam to edit!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            JOptionPane.showMessageDialog(this, 
                "Edit exam functionality will be implemented here.", 
                "Feature Coming Soon", 
                JOptionPane.INFORMATION_MESSAGE);
        }
        
        private void deleteSelectedExam() {
            int selectedRow = examsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an exam to delete!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int option = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete this exam?", 
                "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, 
                    "Delete exam functionality will be implemented here.", 
                    "Feature Coming Soon", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        private void manageQuestionsForSelectedExam() {
            int selectedRow = examsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an exam to manage questions!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                // Get exam ID from selected row
                int examId = (Integer) tableModel.getValueAt(selectedRow, 0);
                String examTitle = (String) tableModel.getValueAt(selectedRow, 1);
                
                // Create exam object with basic info
                Exam selectedExam = new Exam();
                selectedExam.setExamId(examId);
                selectedExam.setExamTitle(examTitle);
                selectedExam.setSubject((String) tableModel.getValueAt(selectedRow, 2));
                
                // Get main frame for parent reference
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                
                // Open question management dialog
                QuestionManagementForm questionForm = new QuestionManagementForm(parentFrame, selectedExam);
                questionForm.setVisible(true);
                
                // Refresh exam data after closing dialog
                loadExamsData();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error opening question management: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    // Inner class for Create Exam tab
    private class CreateExamPanel extends JPanel {
        private JTextField titleField;
        private JTextField subjectField;
        private JTextArea descriptionArea;
        private JSpinner durationSpinner;
        private JButton createExamButton;
        
        public CreateExamPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
        }
        
        private void initializeComponents() {
            titleField = new JTextField(30);
            subjectField = new JTextField(30);
            descriptionArea = new JTextArea(5, 30);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            
            durationSpinner = new JSpinner(new SpinnerNumberModel(60, 15, 300, 15));
            
            createExamButton = new JButton("Create Exam");
            createExamButton.setBackground(new Color(40, 167, 69));
            createExamButton.setForeground(Color.WHITE);
            createExamButton.setFont(new Font("Arial", Font.BOLD, 14));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            
            // Exam Title
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("Exam Title:"), gbc);
            
            gbc.gridx = 1; gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(titleField, gbc);
            
            // Subject
            gbc.gridx = 0; gbc.gridy = 1;
            gbc.anchor = GridBagConstraints.EAST;
            gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Subject:"), gbc);
            
            gbc.gridx = 1; gbc.gridy = 1;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(subjectField, gbc);
            
            // Duration
            gbc.gridx = 0; gbc.gridy = 2;
            gbc.anchor = GridBagConstraints.EAST;
            gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Duration (minutes):"), gbc);
            
            gbc.gridx = 1; gbc.gridy = 2;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(durationSpinner, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.anchor = GridBagConstraints.NORTHEAST;
            gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Description:"), gbc);
            
            gbc.gridx = 1; gbc.gridy = 3;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.BOTH;
            formPanel.add(new JScrollPane(descriptionArea), gbc);
            
            // Create button
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(20, 10, 10, 10);
            formPanel.add(createExamButton, gbc);
            
            add(formPanel, BorderLayout.CENTER);
        }
        
        private void setupEventHandlers() {
            createExamButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    createNewExam();
                }
            });
        }
        
        private void createNewExam() {
            String title = titleField.getText().trim();
            String subject = subjectField.getText().trim();
            String description = descriptionArea.getText().trim();
            int duration = (Integer) durationSpinner.getValue();
            
            if (title.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in exam title and subject!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                // Create exam object
                Exam exam = new Exam();
                exam.setExamTitle(title);
                exam.setSubject(subject);
                exam.setDescription(description);
                exam.setTeacherId(currentUser.getUserId());
                
                // Set default times (1 hour from now to 1 hour + duration)
                LocalDateTime startTime = LocalDateTime.now().plusHours(1);
                LocalDateTime endTime = startTime.plusMinutes(duration);
                
                exam.setStartTime(startTime);
                exam.setEndTime(endTime);
                exam.setDurationMinutes(duration);
                
                // Create exam in database
                int examId = ExamController.createExam(exam);
                
                if (examId > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Exam '" + title + "' created successfully!\n" +
                        "Exam ID: " + examId + "\n\n" +
                        "You can now add questions to this exam from the 'My Exams' tab.", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Clear form
                    clearForm();
                    
                    // Switch to My Exams tab and refresh data
                    tabbedPane.setSelectedIndex(0); // Switch to "My Exams" tab
                    
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to create exam. Please try again.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error creating exam: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
        
        private void clearForm() {
            titleField.setText("");
            subjectField.setText("");
            descriptionArea.setText("");
            durationSpinner.setValue(60);
        }
    }
    
    // Inner class for View Results tab
    private class ViewResultsPanel extends JPanel {
        private JTable resultsTable;
        private DefaultTableModel tableModel;
        private JButton refreshButton;
        private JButton viewDetailsButton;
        private JButton exportResultsButton;
        private JComboBox<String> filterByExamCombo;
        private JLabel summaryLabel;
        
        public ViewResultsPanel() {
            initializeComponents();
            setupLayout();
            setupEventHandlers();
        }
        
        private void initializeComponents() {
            String[] columnNames = {"Student Name", "Exam Title", "Subject", "Score", "Total Marks", "Percentage", "Grade", "Time Taken", "Date"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            resultsTable = new JTable(tableModel);
            resultsTable.setRowHeight(25);
            resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            
            refreshButton = new JButton("Refresh Results");
            refreshButton.setBackground(new Color(0, 123, 255));
            refreshButton.setForeground(Color.WHITE);
            
            viewDetailsButton = new JButton("View Details");
            viewDetailsButton.setBackground(new Color(255, 193, 7));
            viewDetailsButton.setForeground(Color.BLACK);
            
            exportResultsButton = new JButton("Export Results");
            exportResultsButton.setBackground(new Color(108, 117, 125));
            exportResultsButton.setForeground(Color.WHITE);
            
            filterByExamCombo = new JComboBox<>();
            filterByExamCombo.addItem("All Exams");
            
            summaryLabel = new JLabel("No results to display");
            summaryLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            summaryLabel.setForeground(new Color(108, 117, 125));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            // Top panel with filter and summary
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBackground(Color.WHITE);
            topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
            
            JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            filterPanel.setBackground(Color.WHITE);
            filterPanel.add(new JLabel("Filter by Exam:"));
            filterPanel.add(filterByExamCombo);
            
            topPanel.add(filterPanel, BorderLayout.WEST);
            topPanel.add(summaryLabel, BorderLayout.EAST);
            
            JScrollPane scrollPane = new JScrollPane(resultsTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
            buttonPanel.add(refreshButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(viewDetailsButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(exportResultsButton);
            
            add(topPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            refreshButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadResultsData();
                }
            });
            
            viewDetailsButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    viewSelectedResultDetails();
                }
            });
            
            exportResultsButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    exportResults();
                }
            });
            
            filterByExamCombo.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadResultsData();
                }
            });
            
            // Load initial data
            loadExamFilterOptions();
            loadResultsData();
        }
        
        private void loadResultsData() {
            tableModel.setRowCount(0);
            
            String selectedExam = (String) filterByExamCombo.getSelectedItem();
            boolean filterByExam = selectedExam != null && !selectedExam.equals("All Exams");
            
            String query = "SELECT r.*, e.exam_title, e.subject, u.full_name as student_name " +
                          "FROM results r " +
                          "JOIN exams e ON r.exam_id = e.exam_id " +
                          "JOIN users u ON r.student_id = u.user_id " +
                          "WHERE e.teacher_id = ?";
            
            if (filterByExam) {
                query += " AND e.exam_title = ?";
            }
            
            query += " ORDER BY r.created_at DESC";
            
            try (Connection conn = utils.DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, currentUser.getUserId());
                if (filterByExam) {
                    pstmt.setString(2, selectedExam);
                }
                
                ResultSet rs = pstmt.executeQuery();
                
                int resultCount = 0;
                double totalPercentage = 0;
                int totalMarksObtained = 0;
                int totalMarksPossible = 0;
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                
                while (rs.next()) {
                    resultCount++;
                    
                    int obtainedMarks = rs.getInt("obtained_marks");
                    int totalMarks = rs.getInt("total_marks");
                    double percentage = rs.getDouble("percentage");
                    
                    totalPercentage += percentage;
                    totalMarksObtained += obtainedMarks;
                    totalMarksPossible += totalMarks;
                    
                    Object[] row = {
                        rs.getString("student_name"),
                        rs.getString("exam_title"),
                        rs.getString("subject"),
                        obtainedMarks + "/" + totalMarks,
                        totalMarks,
                        String.format("%.1f%%", percentage),
                        rs.getString("grade"),
                        rs.getInt("time_taken") + " min",
                        rs.getTimestamp("end_time").toLocalDateTime().format(formatter)
                    };
                    tableModel.addRow(row);
                }
                
                // Update summary label
                if (resultCount == 0) {
                    summaryLabel.setText("No results found");
                } else {
                    double avgPercentage = totalPercentage / resultCount;
                    summaryLabel.setText(String.format("Total: %d | Avg: %.1f%% | Marks: %d/%d", 
                        resultCount, avgPercentage, totalMarksObtained, totalMarksPossible));
                }
                
            } catch (SQLException e) {
                System.err.println("[ERROR] Error loading teacher results: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error loading results: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
                summaryLabel.setText("Error loading results");
            }
        }
        
        private void loadExamFilterOptions() {
            try {
                List<Exam> exams = ExamController.getExamsByTeacher(currentUser.getUserId());
                filterByExamCombo.removeAllItems();
                filterByExamCombo.addItem("All Exams");
                
                for (Exam exam : exams) {
                    filterByExamCombo.addItem(exam.getExamTitle());
                }
            } catch (Exception e) {
                System.err.println("[ERROR] Error loading exam filter options: " + e.getMessage());
            }
        }
        
        private void viewSelectedResultDetails() {
            int selectedRow = resultsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a result to view details!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String studentName = (String) tableModel.getValueAt(selectedRow, 0);
            String examTitle = (String) tableModel.getValueAt(selectedRow, 1);
            String subject = (String) tableModel.getValueAt(selectedRow, 2);
            String score = (String) tableModel.getValueAt(selectedRow, 3);
            String percentage = (String) tableModel.getValueAt(selectedRow, 5);
            String grade = (String) tableModel.getValueAt(selectedRow, 6);
            String timeTaken = (String) tableModel.getValueAt(selectedRow, 7);
            String date = (String) tableModel.getValueAt(selectedRow, 8);
            
            StringBuilder details = new StringBuilder();
            details.append("STUDENT RESULT DETAILS\n");
            details.append("========================\n\n");
            details.append("Student: ").append(studentName).append("\n");
            details.append("Exam: ").append(examTitle).append("\n");
            details.append("Subject: ").append(subject).append("\n\n");
            details.append("PERFORMANCE\n");
            details.append("-----------\n");
            details.append("Score: ").append(score).append("\n");
            details.append("Percentage: ").append(percentage).append("\n");
            details.append("Grade: ").append(grade).append("\n");
            details.append("Time Taken: ").append(timeTaken).append("\n");
            details.append("Completion Date: ").append(date).append("\n\n");
            
            // Get additional question-wise details
            String query = "SELECT r.total_questions, r.correct_answers, r.wrong_answers, r.unanswered " +
                          "FROM results r " +
                          "JOIN exams e ON r.exam_id = e.exam_id " +
                          "JOIN users u ON r.student_id = u.user_id " +
                          "WHERE u.full_name = ? AND e.exam_title = ? AND e.teacher_id = ?";
            
            try (Connection conn = utils.DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, studentName);
                pstmt.setString(2, examTitle);
                pstmt.setInt(3, currentUser.getUserId());
                
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    details.append("QUESTION BREAKDOWN\n");
                    details.append("------------------\n");
                    details.append("Total Questions: ").append(rs.getInt("total_questions")).append("\n");
                    details.append("Correct Answers: ").append(rs.getInt("correct_answers")).append("\n");
                    details.append("Wrong Answers: ").append(rs.getInt("wrong_answers")).append("\n");
                    details.append("Unanswered: ").append(rs.getInt("unanswered")).append("\n");
                }
                
            } catch (SQLException e) {
                details.append("Error loading additional details: ").append(e.getMessage());
            }
            
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false);
            textArea.setBackground(new Color(248, 249, 250));
            textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "Result Details - " + studentName, 
                JOptionPane.INFORMATION_MESSAGE);
        }
        
        private void exportResults() {
            int rowCount = tableModel.getRowCount();
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, 
                    "No results to export. Load some results first.", 
                    "No Data", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            StringBuilder csv = new StringBuilder();
            
            // Add headers
            for (int col = 0; col < tableModel.getColumnCount(); col++) {
                csv.append(tableModel.getColumnName(col));
                if (col < tableModel.getColumnCount() - 1) csv.append(",");
            }
            csv.append("\n");
            
            // Add data rows
            for (int row = 0; row < rowCount; row++) {
                for (int col = 0; col < tableModel.getColumnCount(); col++) {
                    Object value = tableModel.getValueAt(row, col);
                    csv.append(value != null ? value.toString().replace(",", ";") : "");
                    if (col < tableModel.getColumnCount() - 1) csv.append(",");
                }
                csv.append("\n");
            }
            
            // Show export data in dialog (in real implementation, this would save to file)
            JTextArea exportArea = new JTextArea(csv.toString());
            exportArea.setEditable(false);
            exportArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
            
            JScrollPane scrollPane = new JScrollPane(exportArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "Export Results (CSV Format)", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
