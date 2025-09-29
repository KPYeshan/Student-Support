# TaskFlow Helpdesk System - Spring Boot Backend

A comprehensive helpdesk/ticketing system built with Spring Boot, featuring user management, ticket lifecycle, file attachments, and audit trails.

## 🚀 Quick Start Guide

### Prerequisites

1. **Java 17** or higher
   - Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
   - Verify installation: `java -version`

2. **Maven 3.6+**
   - Download from [Apache Maven](https://maven.apache.org/download.cgi)
   - Verify installation: `mvn -version`

3. **Git** (optional)
   - Download from [Git Official Site](https://git-scm.com/)

### 📦 Installation & Setup

#### Step 1: Navigate to Project Directory
```bash
cd "d:\SLIIT\Y2S1 Projects\SE\TaskFlowForge\taskflow-backend"
```

#### Step 2: Install Dependencies
```bash
mvn clean install
```

#### Step 3: Run the Application
```bash
mvn spring-boot:run
```

**Alternative: Run with IDE**
- Open the project in IntelliJ IDEA or Eclipse
- Run the `TaskFlowApplication.java` file

### 🎯 Application URLs

Once the application is running:

- **Main API**: http://localhost:8080/api
- **H2 Database Console**: http://localhost:8080/h2-console
- **Health Check**: http://localhost:8080/actuator/health (if actuator is enabled)

### 🗃️ Database Access

The application uses H2 in-memory database for easy testing:

**H2 Console Access:**
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:taskflow`
- Username: `sa`
- Password: `password`

### 👥 Test User Accounts

The system comes pre-loaded with test data:

| Role | Email | Password | User ID |
|------|-------|----------|---------|
| Student | student1@sliit.lk | password123 | IT24100001 |
| Student | student2@sliit.lk | password123 | IT24100002 |
| Lecturer | lecturer1@sliit.lk | password123 | L001 |
| Academic Coordinator | coordinator1@sliit.lk | password123 | AC001 |
| IT Officer | itstaff1@sliit.lk | password123 | IT001 |
| Administrator | admin@sliit.lk | password123 | ADMIN001 |

## 🔧 API Testing Guide

### Using Postman or Thunder Client

#### 1. Authentication

**Login**
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "student1@sliit.lk",
  "password": "password123"
}
```

**Get Current User**
```http
GET http://localhost:8080/api/auth/me
```

#### 2. User Management

**Get All Users**
```http
GET http://localhost:8080/api/users
```

**Get User by ID**
```http
GET http://localhost:8080/api/users/1
```

**Get Users by Role**
```http
GET http://localhost:8080/api/users/role/student
```

**Create New User**
```http
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "userId": "IT24100005",
  "email": "newstudent@sliit.lk",
  "firstName": "New",
  "lastName": "Student",
  "password": "password123",
  "role": "STUDENT",
  "isActive": true
}
```

#### 3. Ticket Management

**Get All Tickets**
```http
GET http://localhost:8080/api/tickets
```

**Get Tickets with Filters**
```http
GET http://localhost:8080/api/tickets?status=open&category=technical&priority=high
```

**Get Tickets by Student**
```http
GET http://localhost:8080/api/tickets/student/1
```

**Create New Ticket**
```http
POST http://localhost:8080/api/tickets
Content-Type: application/json
X-User-Id: 1

{
  "subject": "Test Ticket",
  "description": "This is a test ticket description",
  "category": "TECHNICAL",
  "priority": "MEDIUM",
  "studentId": "1"
}
```

**Update Ticket**
```http
PUT http://localhost:8080/api/tickets/T1
Content-Type: application/json
X-User-Id: 5

{
  "status": "IN_PROGRESS",
  "assigneeId": "5"
}
```

**Assign Ticket**
```http
PATCH http://localhost:8080/api/tickets/T1/assign
Content-Type: application/json
X-User-Id: 6

{
  "assigneeId": "5"
}
```

**Resolve Ticket**
```http
PATCH http://localhost:8080/api/tickets/T1/resolve
Content-Type: application/json
X-User-Id: 5

{
  "resolution": "Issue has been resolved by restarting the service"
}
```

## 🎮 User Testing Scenarios

### Scenario 1: Student User Experience

1. **Login as Student**
   ```http
   POST http://localhost:8080/api/auth/login
   {
     "email": "student1@sliit.lk",
     "password": "password123"
   }
   ```

2. **View Own Tickets**
   ```http
   GET http://localhost:8080/api/tickets/student/1
   ```

3. **Create New Ticket**
   ```http
   POST http://localhost:8080/api/tickets
   X-User-Id: 1
   {
     "subject": "Cannot access course materials",
     "description": "I am unable to download the lecture slides from the LMS",
     "category": "ACADEMIC",
     "priority": "MEDIUM",
     "studentId": "1"
   }
   ```

### Scenario 2: IT Staff Experience

1. **Login as IT Staff**
   ```http
   POST http://localhost:8080/api/auth/login
   {
     "email": "itstaff1@sliit.lk",
     "password": "password123"
   }
   ```

2. **View All Open Tickets**
   ```http
   GET http://localhost:8080/api/tickets?status=open
   ```

3. **Assign Ticket to Self**
   ```http
   PATCH http://localhost:8080/api/tickets/T1/assign
   X-User-Id: 5
   {
     "assigneeId": "5"
   }
   ```

4. **Update Ticket Status**
   ```http
   PUT http://localhost:8080/api/tickets/T1
   X-User-Id: 5
   {
     "status": "IN_PROGRESS"
   }
   ```

### Scenario 3: Administrator Experience

1. **Login as Admin**
   ```http
   POST http://localhost:8080/api/auth/login
   {
     "email": "admin@sliit.lk",
     "password": "password123"
   }
   ```

2. **View All Users**
   ```http
   GET http://localhost:8080/api/users
   ```

3. **Create New Staff User**
   ```http
   POST http://localhost:8080/api/users
   {
     "userId": "IT002",
     "email": "newit@sliit.lk",
     "firstName": "New",
     "lastName": "ITStaff",
     "password": "password123",
     "role": "IT_OFFICER",
     "isActive": true
   }
   ```

## 📊 Database Schema

The application automatically creates the following tables:

- `users` - User accounts with roles
- `tickets` - Support tickets
- `ticket_replies` - Threaded replies to tickets
- `ticket_attachments` - File attachments
- `ticket_history` - Audit trail
- `spring_session` - Session management

## 🔍 Monitoring & Debugging

### Application Logs
The application logs are configured to show:
- SQL queries (for debugging)
- Spring Security details
- Application-specific logs

### H2 Database Queries
You can run SQL queries in the H2 console:

```sql
-- View all users
SELECT * FROM users;

-- View all tickets
SELECT * FROM tickets;

-- View tickets with user details
SELECT t.ticket_number, t.subject, t.status, u.first_name, u.last_name 
FROM tickets t 
JOIN users u ON t.student_id = u.id;

-- View ticket history
SELECT * FROM ticket_history ORDER BY created_at DESC;
```

## 🚨 Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   - Change port in `application.properties`: `server.port=8081`
   - Or kill the process using port 8080

2. **Maven build fails**
   - Ensure Java 17+ is installed
   - Run `mvn clean install -U` to force update dependencies

3. **H2 Console not accessible**
   - Ensure `spring.h2.console.enabled=true` in application.properties
   - Check if application is running on http://localhost:8080

4. **Authentication issues**
   - Verify email and password are correct
   - Check if user account is active

### Reset Database
To reset the database with fresh sample data:
1. Stop the application
2. Restart the application (H2 in-memory database will be recreated)

## 🎯 Next Steps

1. **Frontend Integration**: Connect your React frontend to these APIs
2. **File Upload**: Implement file attachment endpoints
3. **Email Notifications**: Configure SMTP for email notifications
4. **Production Database**: Switch to PostgreSQL or MySQL for production
5. **Security Enhancement**: Implement JWT tokens or OAuth2

## 📝 API Documentation

For complete API documentation, you can:
1. Import the Postman collection (create one from the examples above)
2. Use Swagger/OpenAPI (add springdoc-openapi dependency)
3. Refer to the controller classes for all available endpoints

## 🤝 Support

If you encounter any issues:
1. Check the application logs
2. Verify database connectivity in H2 console
3. Test API endpoints with the provided examples
4. Review the troubleshooting section above