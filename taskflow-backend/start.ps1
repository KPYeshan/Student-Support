# TaskFlow Backend Startup Script
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   TaskFlow Helpdesk System Backend" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Starting the application..." -ForegroundColor Green
Write-Host ""
Write-Host "The application will be available at:" -ForegroundColor Yellow
Write-Host "- Main API: http://localhost:8080/api" -ForegroundColor White
Write-Host "- H2 Database Console: http://localhost:8080/h2-console" -ForegroundColor White
Write-Host ""
Write-Host "Database credentials:" -ForegroundColor Yellow
Write-Host "- JDBC URL: jdbc:h2:mem:taskflow" -ForegroundColor White
Write-Host "- Username: sa" -ForegroundColor White
Write-Host "- Password: password" -ForegroundColor White
Write-Host ""
Write-Host "Test accounts available:" -ForegroundColor Yellow
Write-Host "- Student: student1@sliit.lk / password123" -ForegroundColor White
Write-Host "- IT Staff: itstaff1@sliit.lk / password123" -ForegroundColor White
Write-Host "- Admin: admin@sliit.lk / password123" -ForegroundColor White
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set location to the backend directory
Set-Location -Path (Split-Path -Parent $MyInvocation.MyCommand.Path)

# Try running with the JAR file
Write-Host "Attempting to start with JAR file..." -ForegroundColor Green
java -jar target\taskflow-backend-0.0.1-SNAPSHOT.jar

if ($LASTEXITCODE -ne 0) {
    Write-Host "JAR execution failed, trying Maven..." -ForegroundColor Yellow
    mvn spring-boot:run
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Yellow
Read-Host