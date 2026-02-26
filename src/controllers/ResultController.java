package controllers;

import models.Question;
import utils.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Result Controller Class
 * Handles exam results and automatic grading
 */
public class ResultController {
    
    /**
     * Submit student answer for a question
     * @param studentId Student ID
     * @param examId Exam ID
     * @param questionId Question ID
     * @param selectedAnswer Selected answer (A, B, C, D)
     * @return true if successful
     */
    public static boolean submitAnswer(int studentId, int examId, int questionId, String selectedAnswer) {
        System.out.println("[DEBUG] Submitting answer - Student: " + studentId + ", Exam: " + examId + 
                          ", Question: " + questionId + ", Answer: " + selectedAnswer);
                          
        String query = "INSERT INTO student_answers (student_id, exam_id, question_id, selected_answer, is_correct) " +
                      "VALUES (?, ?, ?, ?, ?) " +
                      "ON DUPLICATE KEY UPDATE selected_answer = VALUES(selected_answer), is_correct = VALUES(is_correct)";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("[ERROR] Failed to get database connection");
                return false;
            }
            
            // Check if answer is correct
            boolean isCorrect = checkAnswer(questionId, selectedAnswer);
            System.out.println("[DEBUG] Answer check result: " + (isCorrect ? "CORRECT" : "WRONG"));
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, studentId);
                pstmt.setInt(2, examId);
                pstmt.setInt(3, questionId);
                pstmt.setString(4, selectedAnswer);
                pstmt.setBoolean(5, isCorrect);
                
                int result = pstmt.executeUpdate();
                System.out.println("[DEBUG] Answer submitted successfully. Rows affected: " + result);
                return result > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Error submitting answer: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Check if submitted answer is correct
     * @param questionId Question ID
     * @param selectedAnswer Selected answer
     * @return true if correct, false otherwise
     */
    private static boolean checkAnswer(int questionId, String selectedAnswer) {
        String query = "SELECT correct_answer FROM questions WHERE question_id = ?";
        System.out.println("[DEBUG] Checking answer for question " + questionId + " - Selected: " + selectedAnswer);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String correctAnswer = rs.getString("correct_answer");
                System.out.println("[DEBUG] Correct answer: " + correctAnswer + ", Selected: " + selectedAnswer);
                boolean isCorrect = correctAnswer.equals(selectedAnswer);
                System.out.println("[DEBUG] Answer is " + (isCorrect ? "CORRECT" : "INCORRECT"));
                return isCorrect;
            } else {
                System.err.println("[ERROR] Question not found: " + questionId);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Error checking answer: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Calculate and save final exam result
     * @param studentId Student ID
     * @param examId Exam ID
     * @param startTime Exam start time
     * @param endTime Exam end time
     * @return true if successful
     */
    public static boolean calculateResult(int studentId, int examId, LocalDateTime startTime, LocalDateTime endTime) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Calculate result statistics
            String statsQuery = "SELECT " +
                               "COUNT(*) as total_questions, " +
                               "SUM(CASE WHEN sa.is_correct = TRUE THEN 1 ELSE 0 END) as correct_answers, " +
                               "SUM(CASE WHEN sa.is_correct = FALSE THEN 1 ELSE 0 END) as wrong_answers, " +
                               "SUM(CASE WHEN sa.selected_answer IS NULL THEN 1 ELSE 0 END) as unanswered, " +
                               "SUM(CASE WHEN sa.is_correct = TRUE THEN q.marks ELSE 0 END) as obtained_marks, " +
                               "SUM(q.marks) as total_marks " +
                               "FROM questions q " +
                               "LEFT JOIN student_answers sa ON q.question_id = sa.question_id AND sa.student_id = ? AND sa.exam_id = ? " +
                               "WHERE q.exam_id = ?";
            
            try (PreparedStatement pstmt = conn.prepareStatement(statsQuery)) {
                pstmt.setInt(1, studentId);
                pstmt.setInt(2, examId);
                pstmt.setInt(3, examId);
                
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int totalQuestions = rs.getInt("total_questions");
                    int correctAnswers = rs.getInt("correct_answers");
                    int wrongAnswers = rs.getInt("wrong_answers");
                    int unanswered = rs.getInt("unanswered");
                    int obtainedMarks = rs.getInt("obtained_marks");
                    int totalMarks = rs.getInt("total_marks");
                    
                    double percentage = (totalMarks > 0) ? (double) obtainedMarks / totalMarks * 100 : 0;
                    String grade = calculateGrade(percentage);
                    
                    // Calculate time taken in minutes
                    long timeTaken = java.time.Duration.between(startTime, endTime).toMinutes();
                    
                    // Insert result
                    String insertQuery = "INSERT INTO results (student_id, exam_id, total_questions, correct_answers, " +
                                        "wrong_answers, unanswered, total_marks, obtained_marks, percentage, grade, " +
                                        "start_time, end_time, time_taken) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                                        "ON DUPLICATE KEY UPDATE " +
                                        "total_questions = VALUES(total_questions), " +
                                        "correct_answers = VALUES(correct_answers), " +
                                        "wrong_answers = VALUES(wrong_answers), " +
                                        "unanswered = VALUES(unanswered), " +
                                        "total_marks = VALUES(total_marks), " +
                                        "obtained_marks = VALUES(obtained_marks), " +
                                        "percentage = VALUES(percentage), " +
                                        "grade = VALUES(grade), " +
                                        "end_time = VALUES(end_time), " +
                                        "time_taken = VALUES(time_taken)";
                    
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                        insertStmt.setInt(1, studentId);
                        insertStmt.setInt(2, examId);
                        insertStmt.setInt(3, totalQuestions);
                        insertStmt.setInt(4, correctAnswers);
                        insertStmt.setInt(5, wrongAnswers);
                        insertStmt.setInt(6, unanswered);
                        insertStmt.setInt(7, totalMarks);
                        insertStmt.setInt(8, obtainedMarks);
                        insertStmt.setDouble(9, percentage);
                        insertStmt.setString(10, grade);
                        insertStmt.setTimestamp(11, Timestamp.valueOf(startTime));
                        insertStmt.setTimestamp(12, Timestamp.valueOf(endTime));
                        insertStmt.setLong(13, timeTaken);
                        
                        int result = insertStmt.executeUpdate();
                        return result > 0;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating result: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Calculate grade based on percentage
     * @param percentage Score percentage
     * @return Grade string
     */
    private static String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        else if (percentage >= 80) return "A";
        else if (percentage >= 70) return "B+";
        else if (percentage >= 60) return "B";
        else if (percentage >= 50) return "C+";
        else if (percentage >= 40) return "C";
        else if (percentage >= 35) return "D";
        else return "F";
    }
    
    /**
     * Get student result for a specific exam
     * @param studentId Student ID
     * @param examId Exam ID
     * @return Result data as string, null if not found
     */
    public static String getStudentResult(int studentId, int examId) {
        String query = "SELECT * FROM results WHERE student_id = ? AND exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return String.format("Score: %d/%d (%.2f%%) - Grade: %s", 
                    rs.getInt("obtained_marks"),
                    rs.getInt("total_marks"),
                    rs.getDouble("percentage"),
                    rs.getString("grade"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting student result: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Check if student has already taken an exam
     * @param studentId Student ID
     * @param examId Exam ID
     * @return true if exam already taken
     */
    public static boolean hasStudentTakenExam(int studentId, int examId) {
        String query = "SELECT COUNT(*) FROM results WHERE student_id = ? AND exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking if student took exam: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get all results for exams created by a teacher
     * @param teacherId Teacher ID
     * @return List of all results for teacher's exams
     */
    public static java.util.List<String> getResultsForTeacher(int teacherId) {
        java.util.List<String> results = new java.util.ArrayList<>();
        
        String query = "SELECT r.*, e.exam_title, e.subject, u.full_name as student_name " +
                      "FROM results r " +
                      "JOIN exams e ON r.exam_id = e.exam_id " +
                      "JOIN users u ON r.student_id = u.user_id " +
                      "WHERE e.teacher_id = ? ORDER BY r.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String result = String.format("%s - %s (%s): %d/%d (%.1f%%) - %s",
                    rs.getString("student_name"),
                    rs.getString("exam_title"),
                    rs.getString("subject"),
                    rs.getInt("obtained_marks"),
                    rs.getInt("total_marks"),
                    rs.getDouble("percentage"),
                    rs.getString("grade"));
                results.add(result);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Error getting teacher results: " + e.getMessage());
            e.printStackTrace();
        }
        
        return results;
    }
}
