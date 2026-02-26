-- Quick Database Verification Script
-- Execute this in MySQL Workbench after running database_setup.sql

USE online_examination_portal;

-- Check if all tables exist
SHOW TABLES;

-- Check users data
SELECT 'USERS TABLE:' as info;
SELECT user_id, username, full_name, role FROM users;

-- Check exams data  
SELECT 'EXAMS TABLE:' as info;
SELECT exam_id, exam_title, subject, teacher_id, total_marks FROM exams;

-- Check questions data
SELECT 'QUESTIONS TABLE:' as info;
SELECT exam_id, COUNT(*) as question_count FROM questions GROUP BY exam_id;

-- Show setup completion status
SELECT 'DATABASE SETUP VERIFICATION COMPLETE!' as status;
SELECT 
    (SELECT COUNT(*) FROM users) as total_users,
    (SELECT COUNT(*) FROM exams) as total_exams,
    (SELECT COUNT(*) FROM questions) as total_questions;
