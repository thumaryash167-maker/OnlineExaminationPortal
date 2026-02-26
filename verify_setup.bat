@echo off
echo ======================================
echo Online Examination Portal Setup Verification
echo ======================================
echo.

echo Checking project structure...
echo.

echo [1] Checking main source files:
if exist "src\OnlineExaminationPortal.java" (
    echo ✓ Main class found
) else (
    echo ✗ Main class missing
)

if exist "src\models\User.java" (
    echo ✓ Models package found
) else (
    echo ✗ Models package missing
)

if exist "src\controllers\ExamController.java" (
    echo ✓ Controllers package found
) else (
    echo ✗ Controllers package missing
)

if exist "src\utils\DatabaseConnection.java" (
    echo ✓ Utils package found
) else (
    echo ✗ Utils package missing
)

if exist "src\views\LoginForm.java" (
    echo ✓ Views package found
) else (
    echo ✗ Views package missing
)

echo.
echo [2] Checking libraries:
if exist "lib\mysql-connector-j-8.0.33.jar" (
    echo ✓ MySQL Connector JAR found
) else (
    echo ✗ MySQL Connector JAR missing
)

echo.
echo [3] Checking NetBeans project files:
if exist "nbproject\project.xml" (
    echo ✓ NetBeans project configuration found
) else (
    echo ✗ NetBeans project configuration missing
)

if exist "build.xml" (
    echo ✓ Build configuration found
) else (
    echo ✗ Build configuration missing
)

echo.
echo [4] Checking database setup:
if exist "database_setup.sql" (
    echo ✓ Database setup script found
) else (
    echo ✗ Database setup script missing
)

echo.
echo ======================================
echo Setup Verification Complete!
echo ======================================
echo.
echo Next Steps:
echo 1. Open NetBeans 8.0
echo 2. Open this project folder
echo 3. Execute database_setup.sql in MySQL
echo 4. Update database password in DatabaseConnection.java
echo 5. Build and run the project
echo.
pause
