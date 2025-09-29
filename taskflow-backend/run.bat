@echo off
echo ========================================
echo    TaskFlow Helpdesk System Backend
echo ========================================
echo.
echo Starting the application...
echo.
echo The application will be available at:
echo - Main API: http://localhost:8080/api
echo - H2 Database Console: http://localhost:8080/h2-console
echo.
echo Database credentials:
echo - JDBC URL: jdbc:h2:mem:taskflow
echo - Username: sa
echo - Password: password
echo.
echo Test accounts available:
echo - Student: student1@sliit.lk / password123
echo - IT Staff: itstaff1@sliit.lk / password123
echo - Admin: admin@sliit.lk / password123
echo.
echo ========================================
echo.
mvn spring-boot:run
pause