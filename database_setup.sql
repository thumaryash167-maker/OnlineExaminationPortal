-- Complete Database Setup for Online Examination Portal
-- Execute this script in MySQL Workbench or MySQL Command Line

-- Create Database
CREATE DATABASE IF NOT EXISTS online_examination_portal;
USE online_examination_portal;

-- Table: users
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Table: exams
CREATE TABLE exams (
    exam_id INT PRIMARY KEY AUTO_INCREMENT,
    exam_title VARCHAR(200) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    description TEXT,
    teacher_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    duration_minutes INT NOT NULL,
    total_marks INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (teacher_id) REFERENCES users(user_id)
);

-- Table: questions
CREATE TABLE questions (
    question_id INT PRIMARY KEY AUTO_INCREMENT,
    exam_id INT NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(500) NOT NULL,
    option_b VARCHAR(500) NOT NULL,
    option_c VARCHAR(500) NOT NULL,
    option_d VARCHAR(500) NOT NULL,
    correct_answer ENUM('A', 'B', 'C', 'D') NOT NULL,
    marks INT DEFAULT 1,
    question_number INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE CASCADE
);

-- Table: student_answers
CREATE TABLE student_answers (
    answer_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    exam_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_answer ENUM('A', 'B', 'C', 'D'),
    is_correct BOOLEAN DEFAULT FALSE,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (exam_id) REFERENCES exams(exam_id),
    FOREIGN KEY (question_id) REFERENCES questions(question_id),
    UNIQUE KEY unique_student_question (student_id, exam_id, question_id)
);

-- Table: results
CREATE TABLE results (
    result_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    exam_id INT NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    wrong_answers INT NOT NULL,
    unanswered INT NOT NULL,
    total_marks INT NOT NULL,
    obtained_marks INT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,
    grade CHAR(2),
    start_time DATETIME,
    end_time DATETIME,
    time_taken INT, -- in minutes
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (exam_id) REFERENCES exams(exam_id),
    UNIQUE KEY unique_student_exam (student_id, exam_id)
);

-- Insert Sample Data

-- Insert Users
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin', 'admin123', 'admin@examportal.com', 'System Administrator', 'ADMIN'),
('teacher1', 'teacher123', 'teacher1@examportal.com', 'John Smith', 'TEACHER'),
('teacher2', 'teacher123', 'teacher2@examportal.com', 'Sarah Wilson', 'TEACHER'),
('student1', 'student123', 'student1@examportal.com', 'Alice Johnson', 'STUDENT'),
('student2', 'student123', 'student2@examportal.com', 'Bob Martinez', 'STUDENT'),
('vasu', 'vasu123', 'vasu@examportal.com', 'vasu bhadani', 'STUDENT');

-- Insert Sample Exams with future dates
INSERT INTO exams (exam_title, subject, description, teacher_id, start_time, end_time, duration_minutes) VALUES
('Java Programming Basics', 'Computer Science', 'Basic Java programming concepts', 2, DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), 90),
('Database Management', 'Information Technology', 'SQL and database concepts', 2, DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 60),
('Web Development Quiz', 'Computer Science', 'HTML, CSS, JavaScript basics', 3, DATE_ADD(NOW(), INTERVAL 3 HOUR), DATE_ADD(NOW(), INTERVAL 4 HOUR), 60);

-- Insert Sample Questions for Exam 1 (Java Programming)
INSERT INTO questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_answer, marks, question_number) VALUES
(1, 'Which keyword is used to define a class in Java?', 'class', 'Class', 'define', 'struct', 'A', 2, 1),
(1, 'What is the correct way to declare a main method in Java?', 'public void main(String args[])', 'public static void main(String[] args)', 'static void main(String args[])', 'void main(String[] args)', 'B', 2, 2),
(1, 'Which data type is used to store whole numbers in Java?', 'float', 'double', 'int', 'char', 'C', 2, 3),
(1, 'What does JVM stand for?', 'Java Variable Machine', 'Java Virtual Machine', 'Java Version Manager', 'Java Vendor Machine', 'B', 2, 4),
(1, 'Which operator is used for string concatenation in Java?', '&', '+', '*', '||', 'B', 2, 5);

-- Insert Sample Questions for Exam 2 (Database)
INSERT INTO questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_answer, marks, question_number) VALUES
(2, 'Which SQL command is used to retrieve data from a database?', 'GET', 'SELECT', 'RETRIEVE', 'FETCH', 'B', 3, 1),
(2, 'What does ACID stand for in database transactions?', 'Atomicity, Consistency, Isolation, Durability', 'Access, Control, Integration, Data', 'Application, Computer, Information, Database', 'All, Create, Insert, Delete', 'A', 3, 2),
(2, 'Which constraint ensures that all values in a column are different?', 'PRIMARY KEY', 'FOREIGN KEY', 'UNIQUE', 'CHECK', 'C', 3, 3);

-- Insert Sample Questions for Exam 3 (Web Development)
INSERT INTO questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_answer, marks, question_number) VALUES
(3, 'Which HTML tag is used to define a paragraph?', '<p>', '<para>', '<paragraph>', '<text>', 'A', 2, 1),
(3, 'Which CSS property is used to change the text color?', 'text-color', 'font-color', 'color', 'text-style', 'C', 2, 2),
(3, 'Which JavaScript function is used to display an alert box?', 'msgBox()', 'alertBox()', 'alert()', 'message()', 'C', 2, 3);

-- Update total marks for exams
UPDATE exams SET total_marks = (SELECT SUM(marks) FROM questions WHERE exam_id = 1) WHERE exam_id = 1;
UPDATE exams SET total_marks = (SELECT SUM(marks) FROM questions WHERE exam_id = 2) WHERE exam_id = 2;
UPDATE exams SET total_marks = (SELECT SUM(marks) FROM questions WHERE exam_id = 3) WHERE exam_id = 3;

-- Create indexes for better performance
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_exams_teacher ON exams(teacher_id);
CREATE INDEX idx_exams_datetime ON exams(start_time, end_time);
CREATE INDEX idx_student_answers_student_exam ON student_answers(student_id, exam_id);
CREATE INDEX idx_results_student ON results(student_id);

-- Display setup completion message
SELECT 'Database setup completed successfully!' AS message;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_exams FROM exams;
SELECT COUNT(*) AS total_questions FROM questions;
