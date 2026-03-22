-- ============================================================
-- College Time Table & Event Management System
-- MySQL Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS college_mgmt;
USE college_mgmt;

-- ============================================================
-- TABLE: users (authentication for all roles)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Student', 'Faculty') NOT NULL,
    ref_id INT DEFAULT NULL,  -- references student.id or faculty.id based on role
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: students
-- ============================================================
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    class VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: faculty
-- ============================================================
CREATE TABLE IF NOT EXISTS faculty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: subjects
-- ============================================================
CREATE TABLE IF NOT EXISTS subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(100) NOT NULL,
    subject_code VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: faculty_subjects (many-to-many mapping)
-- ============================================================
CREATE TABLE IF NOT EXISTS faculty_subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    faculty_id INT NOT NULL,
    subject_id INT NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    UNIQUE KEY unique_assignment (faculty_id, subject_id)
);

-- ============================================================
-- TABLE: timetable
-- ============================================================
CREATE TABLE IF NOT EXISTS timetable (
    id INT AUTO_INCREMENT PRIMARY KEY,
    class_name VARCHAR(50) NOT NULL,
    subject_id INT NOT NULL,
    faculty_id INT NOT NULL,
    day_of_week ENUM('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday') NOT NULL,
    time_slot VARCHAR(30) NOT NULL,       -- e.g., '09:00-10:00'
    room VARCHAR(30) NOT NULL,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE CASCADE,
    -- Prevent teacher overlap: same faculty cannot teach two classes at the same time
    UNIQUE KEY unique_faculty_slot (faculty_id, day_of_week, time_slot),
    -- Prevent room overlap: same room cannot be used by two classes at the same time
    UNIQUE KEY unique_room_slot (room, day_of_week, time_slot)
);

-- ============================================================
-- TABLE: events
-- ============================================================
CREATE TABLE IF NOT EXISTS events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_name VARCHAR(150) NOT NULL,
    event_date DATE NOT NULL,
    event_time VARCHAR(30),
    venue VARCHAR(100),
    category ENUM('Academic','Cultural','Sports','Workshop','Seminar','Other') DEFAULT 'Other',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: event_registrations (optional feature)
-- ============================================================
CREATE TABLE IF NOT EXISTS event_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    student_id INT NOT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    UNIQUE KEY unique_registration (event_id, student_id)
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- Admin user
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'Admin');

-- Faculty
INSERT INTO faculty (name, department, email, phone) VALUES
('Dr. Sharma', 'Computer Science', 'sharma@college.edu', '9876543210'),
('Prof. Gupta', 'Mathematics', 'gupta@college.edu', '9876543211'),
('Dr. Patel', 'Computer Science', 'patel@college.edu', '9876543212');

-- Faculty users
INSERT INTO users (username, password, role, ref_id) VALUES
('faculty1', 'pass123', 'Faculty', 1),
('faculty2', 'pass123', 'Faculty', 2),
('faculty3', 'pass123', 'Faculty', 3);

-- Students
INSERT INTO students (name, class, email, phone) VALUES
('Rahul Kumar', 'CS-A', 'rahul@student.edu', '9123456780'),
('Priya Singh', 'CS-A', 'priya@student.edu', '9123456781'),
('Amit Verma', 'CS-B', 'amit@student.edu', '9123456782'),
('Sneha Joshi', 'CS-B', 'sneha@student.edu', '9123456783'),
('Vikram Rathi', 'IT-A', 'vikram@student.edu', '9123456784');

-- Student users
INSERT INTO users (username, password, role, ref_id) VALUES
('student1', 'pass123', 'Student', 1),
('student2', 'pass123', 'Student', 2),
('student3', 'pass123', 'Student', 3),
('student4', 'pass123', 'Student', 4),
('student5', 'pass123', 'Student', 5);

-- Subjects
INSERT INTO subjects (subject_name, subject_code) VALUES
('Data Structures', 'CS201'),
('Operating Systems', 'CS301'),
('Database Management', 'CS302'),
('Discrete Mathematics', 'MA201'),
('Computer Networks', 'CS401');

-- Faculty-Subject assignments
INSERT INTO faculty_subjects (faculty_id, subject_id) VALUES
(1, 1), (1, 3),   -- Dr. Sharma teaches DS and DBMS
(2, 4),            -- Prof. Gupta teaches Discrete Math
(3, 2), (3, 5);   -- Dr. Patel teaches OS and CN

-- Timetable entries
INSERT INTO timetable (class_name, subject_id, faculty_id, day_of_week, time_slot, room) VALUES
('CS-A', 1, 1, 'Monday',    '09:00-10:00', 'Room 101'),
('CS-A', 4, 2, 'Monday',    '10:00-11:00', 'Room 101'),
('CS-A', 2, 3, 'Monday',    '11:00-12:00', 'Room 102'),
('CS-B', 3, 1, 'Monday',    '10:00-11:00', 'Room 103'),
('CS-A', 1, 1, 'Tuesday',   '09:00-10:00', 'Room 101'),
('CS-A', 3, 1, 'Tuesday',   '11:00-12:00', 'Room 101'),
('CS-B', 2, 3, 'Tuesday',   '09:00-10:00', 'Room 103'),
('CS-B', 4, 2, 'Tuesday',   '10:00-11:00', 'Room 103'),
('CS-A', 5, 3, 'Wednesday', '09:00-10:00', 'Room 102'),
('CS-A', 4, 2, 'Wednesday', '10:00-11:00', 'Room 101'),
('CS-B', 1, 1, 'Wednesday', '09:00-10:00', 'Room 103'),
('IT-A', 3, 1, 'Wednesday', '11:00-12:00', 'Room 104'),
('CS-A', 2, 3, 'Thursday',  '09:00-10:00', 'Room 102'),
('CS-B', 5, 3, 'Thursday',  '11:00-12:00', 'Room 103'),
('IT-A', 4, 2, 'Thursday',  '09:00-10:00', 'Room 104'),
('CS-A', 1, 1, 'Friday',    '09:00-10:00', 'Room 101'),
('CS-B', 3, 1, 'Friday',    '10:00-11:00', 'Room 103'),
('IT-A', 5, 3, 'Friday',    '09:00-10:00', 'Room 104');

-- Events
INSERT INTO events (event_name, event_date, event_time, venue, category, description) VALUES
('Annual Tech Fest', '2026-04-15', '10:00 AM', 'Main Auditorium', 'Cultural', 'Annual technical and cultural festival featuring coding competitions, project exhibitions, and performances.'),
('Workshop on AI/ML', '2026-04-05', '02:00 PM', 'Seminar Hall B', 'Workshop', 'Hands-on workshop on Artificial Intelligence and Machine Learning fundamentals.'),
('Inter-College Cricket', '2026-04-20', '08:00 AM', 'Sports Ground', 'Sports', 'Inter-college cricket tournament. Register your team now!'),
('Guest Lecture: Cybersecurity', '2026-03-28', '11:00 AM', 'Lecture Hall 1', 'Seminar', 'Expert lecture on modern cybersecurity threats and defense mechanisms.'),
('Coding Marathon', '2026-04-10', '09:00 AM', 'Computer Lab 1', 'Academic', '12-hour coding marathon. Solve real-world problems and win exciting prizes.');
