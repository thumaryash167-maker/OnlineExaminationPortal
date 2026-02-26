# Online Examination Portal - NetBeans Setup Guide

## 🚀 Complete Setup Instructions for NetBeans 8.0

### Prerequisites
1. **NetBeans IDE 8.0** with Java SE bundle
2. **MySQL Server 8.0+** with MySQL Workbench
3. **Java Development Kit (JDK) 8 or higher**

### Step 1: Database Setup

1. **Start MySQL Server**
   - Ensure MySQL Server is running
   - Open MySQL Workbench

2. **Execute Database Script**
   - Open the file: `database_setup.sql` in MySQL Workbench
   - Execute the entire script
   - Verify tables are created successfully

3. **Update Database Connection**
   - Open `src/utils/DatabaseConnection.java`
   - Update the PASSWORD field with your MySQL root password:
   ```java
   private static final String PASSWORD = "your_mysql_root_password";
   ```

### Step 2: NetBeans Project Setup

1. **Open NetBeans 8.0**

2. **Open Existing Project**
   - File → Open Project
   - Navigate to this folder: `OnlineExaminationPortal`
   - Select the project and click "Open Project"

3. **Verify Project Structure**
   The project should show this structure:
   ```
   OnlineExaminationPortal
   ├── Source Packages
   │   ├── controllers
   │   ├── models
   │   ├── utils
   │   ├── views
   │   ├── views.admin
   │   ├── views.teacher
   │   ├── views.student
   │   └── OnlineExaminationPortal.java (Main Class)
   ├── Libraries
   │   ├── JDK 1.8
   │   └── mysql-connector-j-8.0.33.jar
   └── Test Packages (empty)
   ```

4. **Build the Project**
   - Right-click on project → "Clean and Build"
   - Check for any compilation errors
   - All errors should be resolved automatically

### Step 3: Run the Application

1. **Run the Project**
   - Right-click on project → "Run"
   - Or press F6
   - The login window should appear

2. **Test Login Credentials**

   **Admin Login:**
   - Username: `admin`
   - Password: `admin123`

   **Teacher Login:**
   - Username: `teacher1`
   - Password: `teacher123`
   - Username: `teacher2`
   - Password: `teacher123`

   **Student Login:**
   - Username: `student1`
   - Password: `student123`
   - Username: `student2`
   - Password: `student123`
   - Username: `vasu`
   - Password: `vasu123`

### Step 4: Test Core Features

#### As a Student:
1. Login with student credentials
2. Navigate to "Available Exams" tab
3. Select and start an exam
4. Answer questions and submit
5. Check "My Results" for scores and grades
6. Check "Performance" for detailed analytics

#### As a Teacher:
1. Login with teacher credentials
2. Go to "My Exams" to view created exams
3. Go to "Create Exam" to make new exams
4. Go to "View Results" to see all student results
5. Use filter options and export functionality

#### As an Admin:
1. Login with admin credentials
2. Access system management features
3. Monitor overall system performance

### Key Features

✅ **Automatic Answer Checking** - Real-time validation of student answers
✅ **Instant Result Calculation** - Scores, percentages, and grades computed automatically
✅ **Teacher Results Dashboard** - Complete view of all student performances
✅ **Student Performance Analytics** - Detailed breakdown of exam performance
✅ **Real-time Updates** - Results available immediately after exam completion
✅ **Export Functionality** - Results can be exported in CSV format

### Troubleshooting

#### Database Connection Issues:
- Verify MySQL server is running
- Check credentials in DatabaseConnection.java
- Ensure database exists and has data

#### Compilation Errors:
- Verify MySQL connector JAR is in Libraries
- Clean and rebuild project
- Check import statements

#### GUI Issues:
- Verify all Swing components are properly imported
- Check console for any runtime exceptions

### Project Structure Details

- **models/**: Data models (User, Exam, Question)
- **controllers/**: Business logic (ExamController, ResultController)
- **utils/**: Utility classes (DatabaseConnection)
- **views/**: GUI components for all user interfaces
- **lib/**: External libraries (MySQL Connector)

### Database Schema

The application uses these main tables:
- `users` - Store user information (admin/teacher/student)
- `exams` - Store exam details
- `questions` - Store exam questions with correct answers
- `student_answers` - Store student responses
- `results` - Store calculated exam results

### Success Indicators

If setup is successful, you should see:
1. Login window appears without errors
2. All user types can login successfully
3. Students can take exams and see results
4. Teachers can view all student results
5. Database updates happen in real-time

**🎉 Your Online Examination Portal is ready to use!**
