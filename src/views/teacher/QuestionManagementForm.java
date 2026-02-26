package views.teacher;

import controllers.ExamController;
import models.Exam;
import models.Question;
import models.Question.CorrectAnswer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Question Management Form
 * Allows teachers to add, edit, and manage questions for their exams
 */
public class QuestionManagementForm extends JDialog {
    
    private Exam currentExam;
    private JTable questionsTable;
    private DefaultTableModel tableModel;
    
    // Question form components
    private JTextArea questionTextArea;
    private JTextField optionAField;
    private JTextField optionBField;
    private JTextField optionCField;
    private JTextField optionDField;
    private JComboBox<CorrectAnswer> correctAnswerCombo;
    private JSpinner marksSpinner;
    
    // Buttons
    private JButton addQuestionButton;
    private JButton editQuestionButton;
    private JButton deleteQuestionButton;
    private JButton closeButton;
    
    public QuestionManagementForm(JFrame parent, Exam exam) {
        super(parent, "Manage Questions - " + exam.getExamTitle(), true);
        this.currentExam = exam;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadQuestions();
        
        setSize(1000, 700);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        // Questions table
        String[] columnNames = {"Q#", "Question Text", "Option A", "Option B", 
                               "Option C", "Option D", "Correct", "Marks"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        questionsTable = new JTable(tableModel);
        questionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionsTable.setRowHeight(30);
        questionsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        
        // Question form components
        questionTextArea = new JTextArea(4, 40);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setBorder(BorderFactory.createLoweredBevelBorder());
        
        optionAField = new JTextField(30);
        optionBField = new JTextField(30);
        optionCField = new JTextField(30);
        optionDField = new JTextField(30);
        
        correctAnswerCombo = new JComboBox<>(CorrectAnswer.values());
        marksSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        
        // Buttons
        addQuestionButton = new JButton("Add Question");
        addQuestionButton.setBackground(new Color(40, 167, 69));
        addQuestionButton.setForeground(Color.WHITE);
        addQuestionButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        editQuestionButton = new JButton("Edit Question");
        editQuestionButton.setBackground(new Color(255, 193, 7));
        editQuestionButton.setForeground(Color.BLACK);
        editQuestionButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        deleteQuestionButton = new JButton("Delete Question");
        deleteQuestionButton.setBackground(new Color(220, 53, 69));
        deleteQuestionButton.setForeground(Color.WHITE);
        deleteQuestionButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        closeButton = new JButton("Close");
        closeButton.setBackground(new Color(108, 117, 125));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFont(new Font("Arial", Font.BOLD, 12));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Manage Questions");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        
        JLabel examInfoLabel = new JLabel("Exam: " + currentExam.getExamTitle() + 
                                        " | Subject: " + currentExam.getSubject());
        examInfoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        examInfoLabel.setForeground(Color.GRAY);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createHorizontalStrut(20));
        titlePanel.add(examInfoLabel);
        
        // Split pane for table and form
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        
        // Left side - Questions table
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Existing Questions"));
        
        JScrollPane tableScrollPane = new JScrollPane(questionsTable);
        leftPanel.add(tableScrollPane, BorderLayout.CENTER);
        
        JPanel tableButtonPanel = new JPanel(new FlowLayout());
        tableButtonPanel.add(editQuestionButton);
        tableButtonPanel.add(Box.createHorizontalStrut(10));
        tableButtonPanel.add(deleteQuestionButton);
        leftPanel.add(tableButtonPanel, BorderLayout.SOUTH);
        
        // Right side - Question form
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Add New Question"));
        
        JPanel formPanel = createQuestionForm();
        rightPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel formButtonPanel = new JPanel(new FlowLayout());
        formButtonPanel.add(addQuestionButton);
        formButtonPanel.add(Box.createHorizontalStrut(10));
        formButtonPanel.add(closeButton);
        rightPanel.add(formButtonPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        add(titlePanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createQuestionForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Question Text
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Question Text:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 0.3;
        panel.add(new JScrollPane(questionTextArea), gbc);
        
        // Option A
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0; gbc.weighty = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Option A:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(optionAField, gbc);
        
        // Option B
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Option B:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(optionBField, gbc);
        
        // Option C
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Option C:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(optionCField, gbc);
        
        // Option D
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Option D:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(optionDField, gbc);
        
        // Correct Answer and Marks
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(new JLabel("Correct Answer:"));
        bottomPanel.add(correctAnswerCombo);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(new JLabel("Marks:"));
        bottomPanel.add(marksSpinner);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(bottomPanel, gbc);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        addQuestionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addNewQuestion();
            }
        });
        
        editQuestionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelectedQuestion();
            }
        });
        
        deleteQuestionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedQuestion();
            }
        });
        
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    private void addNewQuestion() {
        // Validate input
        if (!validateQuestionInput()) {
            return;
        }
        
        // Get next question number
        int questionNumber = tableModel.getRowCount() + 1;
        
        // Create question object
        Question question = new Question();
        question.setExamId(currentExam.getExamId());
        question.setQuestionText(questionTextArea.getText().trim());
        question.setOptionA(optionAField.getText().trim());
        question.setOptionB(optionBField.getText().trim());
        question.setOptionC(optionCField.getText().trim());
        question.setOptionD(optionDField.getText().trim());
        question.setCorrectAnswer((CorrectAnswer) correctAnswerCombo.getSelectedItem());
        question.setMarks((Integer) marksSpinner.getValue());
        question.setQuestionNumber(questionNumber);
        
        // Add to database
        boolean success = ExamController.addQuestionToExam(question);
        
        if (success) {
            JOptionPane.showMessageDialog(this, 
                "Question added successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadQuestions();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to add question. Please try again.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateQuestionInput() {
        if (questionTextArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter question text!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            questionTextArea.requestFocus();
            return false;
        }
        
        if (optionAField.getText().trim().isEmpty() || 
            optionBField.getText().trim().isEmpty() ||
            optionCField.getText().trim().isEmpty() || 
            optionDField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all option fields!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        questionTextArea.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        correctAnswerCombo.setSelectedIndex(0);
        marksSpinner.setValue(1);
        questionTextArea.requestFocus();
    }
    
    private void loadQuestions() {
        tableModel.setRowCount(0);
        
        List<Question> questions = ExamController.getQuestionsByExam(currentExam.getExamId());
        
        for (Question question : questions) {
            Object[] row = {
                question.getQuestionNumber(),
                truncateText(question.getQuestionText(), 50),
                truncateText(question.getOptionA(), 20),
                truncateText(question.getOptionB(), 20),
                truncateText(question.getOptionC(), 20),
                truncateText(question.getOptionD(), 20),
                question.getCorrectAnswer(),
                question.getMarks()
            };
            tableModel.addRow(row);
        }
        
        // Update dialog title with question count
        setTitle("Manage Questions - " + currentExam.getExamTitle() + 
                " (" + questions.size() + " questions)");
    }
    
    private String truncateText(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
    
    private void editSelectedQuestion() {
        int selectedRow = questionsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a question to edit!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JOptionPane.showMessageDialog(this, 
            "Question editing functionality will be implemented next.", 
            "Feature Coming Soon", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deleteSelectedQuestion() {
        int selectedRow = questionsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a question to delete!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this question?", 
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, 
                "Question deletion functionality will be implemented next.", 
                "Feature Coming Soon", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
