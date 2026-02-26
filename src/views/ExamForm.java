package views;

import controllers.ExamController;
import controllers.ResultController;
import models.User;
import models.Exam;
import models.Question;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Exam Form
 * Interface for students to take exams
 */
public class ExamForm extends JFrame {
    
    private User student;
    private Exam exam;
    private List<Question> questions;
    private Map<Integer, String> studentAnswers;
    private int currentQuestionIndex;
    private LocalDateTime examStartTime;
    private Timer examTimer;
    private int remainingSeconds;
    
    // GUI Components
    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private JLabel questionTextArea;
    private ButtonGroup optionsGroup;
    private JRadioButton optionA, optionB, optionC, optionD;
    private JButton previousButton, nextButton, submitButton;
    private JProgressBar progressBar;
    
    public ExamForm(User student, Exam exam) {
        this.student = student;
        this.exam = exam;
        this.studentAnswers = new HashMap<>();
        this.currentQuestionIndex = 0;
        this.examStartTime = LocalDateTime.now();
        this.remainingSeconds = exam.getDurationMinutes() * 60;
        
        // Load questions
        this.questions = ExamController.getQuestionsByExam(exam.getExamId());
        
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "No questions found for this exam!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
        
        displayQuestion(0);
        startTimer();
    }
    
    private void initializeComponents() {
        timerLabel = new JLabel();
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setForeground(Color.RED);
        
        questionNumberLabel = new JLabel();
        questionNumberLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        questionTextArea = new JLabel();
        questionTextArea.setFont(new Font("Arial", Font.PLAIN, 14));
        questionTextArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        optionA = new JRadioButton();
        optionB = new JRadioButton();
        optionC = new JRadioButton();
        optionD = new JRadioButton();
        
        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionA);
        optionsGroup.add(optionB);
        optionsGroup.add(optionC);
        optionsGroup.add(optionD);
        
        previousButton = new JButton("Previous");
        previousButton.setEnabled(false);
        
        nextButton = new JButton("Next");
        
        submitButton = new JButton("Submit Exam");
        submitButton.setBackground(new Color(220, 53, 69));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        progressBar = new JProgressBar(0, questions.size());
        progressBar.setStringPainted(true);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel examTitleLabel = new JLabel(exam.getExamTitle() + " - " + exam.getSubject());
        examTitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        
        headerPanel.add(examTitleLabel, BorderLayout.WEST);
        headerPanel.add(timerLabel, BorderLayout.EAST);
        
        // Question panel
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBackground(Color.WHITE);
        questionPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel questionHeaderPanel = new JPanel(new BorderLayout());
        questionHeaderPanel.setBackground(Color.WHITE);
        questionHeaderPanel.add(questionNumberLabel, BorderLayout.WEST);
        questionHeaderPanel.add(progressBar, BorderLayout.SOUTH);
        
        // Question text panel
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(Color.WHITE);
        textPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Question"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        textPanel.add(questionTextArea, BorderLayout.CENTER);
        
        // Options panel
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        optionsPanel.setBackground(Color.WHITE);
        optionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Options"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        optionsPanel.add(optionA);
        optionsPanel.add(optionB);
        optionsPanel.add(optionC);
        optionsPanel.add(optionD);
        
        questionPanel.add(questionHeaderPanel, BorderLayout.NORTH);
        questionPanel.add(textPanel, BorderLayout.CENTER);
        questionPanel.add(optionsPanel, BorderLayout.SOUTH);
        
        // Navigation panel
        JPanel navPanel = new JPanel(new FlowLayout());
        navPanel.setBackground(new Color(248, 249, 250));
        navPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        navPanel.add(previousButton);
        navPanel.add(Box.createHorizontalStrut(20));
        navPanel.add(nextButton);
        navPanel.add(Box.createHorizontalStrut(40));
        navPanel.add(submitButton);
        
        add(headerPanel, BorderLayout.NORTH);
        add(questionPanel, BorderLayout.CENTER);
        add(navPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        previousButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveCurrentAnswer();
                if (currentQuestionIndex > 0) {
                    displayQuestion(currentQuestionIndex - 1);
                }
            }
        });
        
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveCurrentAnswer();
                if (currentQuestionIndex < questions.size() - 1) {
                    displayQuestion(currentQuestionIndex + 1);
                }
            }
        });
        
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitExam();
            }
        });
    }
    
    private void setupFrame() {
        setTitle("Exam: " + exam.getExamTitle());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Prevent closing during exam
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                int option = JOptionPane.showConfirmDialog(
                    ExamForm.this,
                    "Are you sure you want to exit the exam? Your answers will be automatically submitted.",
                    "Exit Exam?",
                    JOptionPane.YES_NO_OPTION);
                
                if (option == JOptionPane.YES_OPTION) {
                    submitExam();
                }
            }
        });
    }
    
    private void displayQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            return;
        }
        
        currentQuestionIndex = index;
        Question question = questions.get(index);
        
        questionNumberLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionTextArea.setText("<html><div style='width: 600px;'>" + question.getQuestionText() + "</div></html>");
        
        optionA.setText("A. " + question.getOptionA());
        optionB.setText("B. " + question.getOptionB());
        optionC.setText("C. " + question.getOptionC());
        optionD.setText("D. " + question.getOptionD());
        
        // Load saved answer if exists
        String savedAnswer = studentAnswers.get(question.getQuestionId());
        optionsGroup.clearSelection();
        if (savedAnswer != null) {
            switch (savedAnswer) {
                case "A": optionA.setSelected(true); break;
                case "B": optionB.setSelected(true); break;
                case "C": optionC.setSelected(true); break;
                case "D": optionD.setSelected(true); break;
            }
        }
        
        // Update navigation buttons
        previousButton.setEnabled(index > 0);
        nextButton.setEnabled(index < questions.size() - 1);
        
        // Update progress bar
        progressBar.setValue(index + 1);
        progressBar.setString((index + 1) + "/" + questions.size());
    }
    
    private void saveCurrentAnswer() {
        if (currentQuestionIndex < 0 || currentQuestionIndex >= questions.size()) {
            return;
        }
        
        Question question = questions.get(currentQuestionIndex);
        String selectedAnswer = null;
        
        if (optionA.isSelected()) selectedAnswer = "A";
        else if (optionB.isSelected()) selectedAnswer = "B";
        else if (optionC.isSelected()) selectedAnswer = "C";
        else if (optionD.isSelected()) selectedAnswer = "D";
        
        if (selectedAnswer != null) {
            studentAnswers.put(question.getQuestionId(), selectedAnswer);
        }
    }
    
    private void startTimer() {
        examTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                remainingSeconds--;
                
                int hours = remainingSeconds / 3600;
                int minutes = (remainingSeconds % 3600) / 60;
                int seconds = remainingSeconds % 60;
                
                timerLabel.setText(String.format("Time Remaining: %02d:%02d:%02d", hours, minutes, seconds));
                
                if (remainingSeconds <= 300) { // 5 minutes warning
                    timerLabel.setForeground(Color.RED);
                }
                
                if (remainingSeconds <= 0) {
                    examTimer.stop();
                    JOptionPane.showMessageDialog(ExamForm.this, 
                        "Time's up! Exam will be submitted automatically.", 
                        "Time Over", 
                        JOptionPane.INFORMATION_MESSAGE);
                    submitExam();
                }
            }
        });
        
        examTimer.start();
    }
    
    private void submitExam() {
        examTimer.stop();
        saveCurrentAnswer();
        
        // Submit all answers to database
        for (Map.Entry<Integer, String> entry : studentAnswers.entrySet()) {
            ResultController.submitAnswer(student.getUserId(), exam.getExamId(), entry.getKey(), entry.getValue());
        }
        
        // Calculate final result
        LocalDateTime examEndTime = LocalDateTime.now();
        boolean resultSaved = ResultController.calculateResult(
            student.getUserId(), 
            exam.getExamId(), 
            examStartTime, 
            examEndTime
        );
        
        if (resultSaved) {
            String result = ResultController.getStudentResult(student.getUserId(), exam.getExamId());
            JOptionPane.showMessageDialog(this, 
                "Exam submitted successfully!\n\nYour Result:\n" + result, 
                "Exam Completed", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Exam submitted but there was an error calculating results.", 
                "Submission Complete", 
                JOptionPane.WARNING_MESSAGE);
        }
        
        this.dispose();
    }
}
