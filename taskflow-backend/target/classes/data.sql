-- Sample Data for TaskFlow Helpdesk System
-- This file will automatically populate the database with test data

-- Insert sample users
INSERT INTO users (id, user_id, email, first_name, last_name, password, role, is_active, created_at) VALUES
('1', 'IT24100001', 'student1@sliit.lk', 'John', 'Doe', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'STUDENT', true, CURRENT_TIMESTAMP),
('2', 'IT24100002', 'student2@sliit.lk', 'Jane', 'Smith', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'STUDENT', true, CURRENT_TIMESTAMP),
('3', 'L001', 'lecturer1@sliit.lk', 'Dr. Sarah', 'Johnson', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'LECTURER', true, CURRENT_TIMESTAMP),
('4', 'AC001', 'coordinator1@sliit.lk', 'Prof. Michael', 'Brown', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'ACADEMIC_COORDINATOR', true, CURRENT_TIMESTAMP),
('5', 'IT001', 'itstaff1@sliit.lk', 'David', 'Wilson', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'IT_OFFICER', true, CURRENT_TIMESTAMP),
('6', 'ADMIN001', 'admin@sliit.lk', 'Admin', 'User', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci9lgDo/Xv8s3nO3pzf8vDtMZFxz2m', 'ADMINISTRATOR', true, CURRENT_TIMESTAMP);

-- Insert sample tickets
INSERT INTO tickets (id, ticket_number, subject, description, category, priority, status, student_id, assignee_id, created_at, updated_at) VALUES
('T1', 'HD-2025-001', 'Cannot access SLIIT LMS', 'I am unable to log into the Learning Management System. Getting error message "Invalid credentials" even though I am using correct password.', 'ACADEMIC', 'HIGH', 'OPEN', '1', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('T2', 'HD-2025-002', 'WiFi connectivity issues in library', 'The WiFi connection in the library keeps dropping. This is affecting my research work.', 'TECHNICAL', 'MEDIUM', 'IN_PROGRESS', '2', '5', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('T3', 'HD-2025-003', 'Request for transcript', 'I need an official transcript for my job application. Please provide certified copies.', 'ADMINISTRATIVE', 'LOW', 'RESOLVED', '1', '4', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('T4', 'HD-2025-004', 'Exam timetable clarification', 'There seems to be a conflict in my exam schedule. Two exams are scheduled at the same time.', 'ACADEMIC', 'HIGH', 'OPEN', '2', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample ticket replies
INSERT INTO ticket_replies (id, ticket_id, author_id, message, is_internal, created_at) VALUES
('R1', 'T2', '5', 'I have checked the network logs and identified the issue. The WiFi router in that section needs to be replaced. I will schedule this for tomorrow morning.', false, CURRENT_TIMESTAMP),
('R2', 'T2', '2', 'Thank you for the quick response! When approximately will the maintenance be completed?', false, CURRENT_TIMESTAMP),
('R3', 'T2', '5', 'The maintenance is scheduled for 9:00 AM to 11:00 AM tomorrow. WiFi should be fully functional after that.', false, CURRENT_TIMESTAMP),
('R4', 'T3', '4', 'Your transcript request has been processed. Please visit the registrar office with your ID to collect the certified copies.', false, CURRENT_TIMESTAMP);

-- Insert sample ticket history
INSERT INTO ticket_history (id, ticket_id, action, details, performed_by_id, created_at) VALUES
('H1', 'T1', 'created', 'Ticket created', '1', CURRENT_TIMESTAMP),
('H2', 'T2', 'created', 'Ticket created', '2', CURRENT_TIMESTAMP),
('H3', 'T2', 'assigned', 'Assigned to David Wilson', '6', CURRENT_TIMESTAMP),
('H4', 'T2', 'status_changed', 'Status changed from OPEN to IN_PROGRESS', '5', CURRENT_TIMESTAMP),
('H5', 'T3', 'created', 'Ticket created', '1', CURRENT_TIMESTAMP),
('H6', 'T3', 'assigned', 'Assigned to Prof. Michael Brown', '6', CURRENT_TIMESTAMP),
('H7', 'T3', 'resolved', 'Ticket resolved: Transcript ready for collection', '4', CURRENT_TIMESTAMP),
('H8', 'T4', 'created', 'Ticket created', '2', CURRENT_TIMESTAMP);

-- Note: Password for all users is "password123" (hashed using BCrypt)
-- You can use these credentials to test the application:
-- Student: student1@sliit.lk / password123
-- Student: student2@sliit.lk / password123  
-- Lecturer: lecturer1@sliit.lk / password123
-- Coordinator: coordinator1@sliit.lk / password123
-- IT Staff: itstaff1@sliit.lk / password123
-- Admin: admin@sliit.lk / password123