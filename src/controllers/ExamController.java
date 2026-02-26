package controllers;

import models.Exam;
import models.Question;
import utils.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Exam Controller Class
 * Handles exam-related operations
 */
public class ExamController {
    
    /**
     * Create a new exam
     * @param exam Exam object to create
     * @return exam ID if successful, -1 otherwise
     */
    public static int createExam(Exam exam) {
        String query = "INSERT INTO exams (exam_title, subject, description, teacher_id, start_time, end_time, duration_minutes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, exam.getExamTitle());
            pstmt.setString(2, exam.getSubject());
            pstmt.setString(3, exam.getDescription());
            pstmt.setInt(4, exam.getTeacherId());
            pstmt.setTimestamp(5, Timestamp.valueOf(exam.getStartTime()));
            pstmt.setTimestamp(6, Timestamp.valueOf(exam.getEndTime()));
            pstmt.setInt(7, exam.getDurationMinutes());
            
            int result = pstmt.executeUpdate();
            
            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating exam: " + e.getMessage());
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Get exams by teacher ID
     * @param teacherId Teacher ID
     * @return List of exams
     */
    public static List<Exam> getExamsByTeacher(int teacherId) {
        List<Exam> exams = new ArrayList<>();
        String query = "SELECT * FROM exams WHERE teacher_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Exam exam = new Exam();
                exam.setExamId(rs.getInt("exam_id"));
                exam.setExamTitle(rs.getString("exam_title"));
                exam.setSubject(rs.getString("subject"));
                exam.setDescription(rs.getString("description"));
                exam.setTeacherId(rs.getInt("teacher_id"));
                exam.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                exam.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                exam.setDurationMinutes(rs.getInt("duration_minutes"));
                exam.setTotalMarks(rs.getInt("total_marks"));
                exam.setActive(rs.getBoolean("is_active"));
                exam.setCreatedAt(rs.getTimestamp("created_at"));
                
                exams.add(exam);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching exams by teacher: " + e.getMessage());
            e.printStackTrace();
        }
        
        return exams;
    }
    
    /**
     * Get all active exams for students
     * @return List of active exams
     */
    public static List<Exam> getActiveExams() {
        List<Exam> exams = new ArrayList<>();
        String query = "SELECT e.*, u.full_name as teacher_name FROM exams e " +
                      "JOIN users u ON e.teacher_id = u.user_id " +
                      "WHERE e.is_active = TRUE AND e.end_time > NOW() " +
                      "ORDER BY e.start_time ASC";
        
        System.out.println("[DEBUG] Executing query: " + query);
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                Exam exam = new Exam();
                exam.setExamId(rs.getInt("exam_id"));
                exam.setExamTitle(rs.getString("exam_title"));
                exam.setSubject(rs.getString("subject"));
                exam.setDescription(rs.getString("description"));
                exam.setTeacherId(rs.getInt("teacher_id"));
                exam.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                exam.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                exam.setDurationMinutes(rs.getInt("duration_minutes"));
                exam.setTotalMarks(rs.getInt("total_marks"));
                exam.setActive(rs.getBoolean("is_active"));
                exam.setCreatedAt(rs.getTimestamp("created_at"));
                
                System.out.println("[DEBUG] Found exam: ID=" + exam.getExamId() + 
                                 ", Title=" + exam.getExamTitle() + 
                                 ", Subject=" + exam.getSubject() + 
                                 ", Start=" + exam.getStartTime() + 
                                 ", End=" + exam.getEndTime());
                
                exams.add(exam);
            }
            
            System.out.println("[DEBUG] Total active exams found: " + count);
            
        } catch (SQLException e) {
            System.err.println("Error fetching active exams: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("[DEBUG] Returning " + exams.size() + " exams");
        return exams;
    }
    
    /**
     * Add question to exam
     * @param question Question object to add
     * @return true if successful, false otherwise
     */
    public static boolean addQuestionToExam(Question question) {
        String query = "INSERT INTO questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_answer, marks, question_number) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, question.getExamId());
            pstmt.setString(2, question.getQuestionText());
            pstmt.setString(3, question.getOptionA());
            pstmt.setString(4, question.getOptionB());
            pstmt.setString(5, question.getOptionC());
            pstmt.setString(6, question.getOptionD());
            pstmt.setString(7, question.getCorrectAnswer().toString());
            pstmt.setInt(8, question.getMarks());
            pstmt.setInt(9, question.getQuestionNumber());
            
            int result = pstmt.executeUpdate();
            
            // Update total marks for exam
            if (result > 0) {
                updateExamTotalMarks(question.getExamId());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding question to exam: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get questions for an exam
     * @param examId Exam ID
     * @return List of questions
     */
    public static List<Question> getQuestionsByExam(int examId) {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM questions WHERE exam_id = ? ORDER BY question_number";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Question question = new Question();
                question.setQuestionId(rs.getInt("question_id"));
                question.setExamId(rs.getInt("exam_id"));
                question.setQuestionText(rs.getString("question_text"));
                question.setOptionA(rs.getString("option_a"));
                question.setOptionB(rs.getString("option_b"));
                question.setOptionC(rs.getString("option_c"));
                question.setOptionD(rs.getString("option_d"));
                question.setCorrectAnswer(Question.CorrectAnswer.valueOf(rs.getString("correct_answer")));
                question.setMarks(rs.getInt("marks"));
                question.setQuestionNumber(rs.getInt("question_number"));
                
                questions.add(question);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching questions for exam: " + e.getMessage());
            e.printStackTrace();
        }
        
        return questions;
    }
    
    /**
     * Update total marks for an exam based on questions
     * @param examId Exam ID
     */
    private static void updateExamTotalMarks(int examId) {
        String query = "UPDATE exams SET total_marks = (SELECT SUM(marks) FROM questions WHERE exam_id = ?) WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            pstmt.setInt(2, examId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating exam total marks: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Check if exam is currently available for students
     * @param examId Exam ID
     * @return true if exam is available, false otherwise
     */
    public static boolean isExamAvailable(int examId) {
        String query = "SELECT start_time, end_time, is_active FROM exams WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                LocalDateTime startTime = rs.getTimestamp("start_time").toLocalDateTime();
                LocalDateTime endTime = rs.getTimestamp("end_time").toLocalDateTime();
                boolean isActive = rs.getBoolean("is_active");
                
                LocalDateTime now = LocalDateTime.now();
                return isActive && !now.isBefore(startTime) && !now.isAfter(endTime);
            }
        } catch (SQLException e) {
            System.err.println("Error checking exam availability: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
}
