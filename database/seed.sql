-- ============================================================
-- CSEAMS - Seed Data for Demonstration
-- Run AFTER schema.sql
-- ============================================================
USE cseams;

-- ============================================================
-- CLEANUP EXISTING DATA (Safe repeatable seeding)
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE points;
TRUNCATE TABLE ranking;
TRUNCATE TABLE achievement;
TRUNCATE TABLE participation;
TRUNCATE TABLE event_staff;
TRUNCATE TABLE event;
TRUNCATE TABLE club;
TRUNCATE TABLE student;
TRUNCATE TABLE staff;
TRUNCATE TABLE notification;
TRUNCATE TABLE audit_log;
TRUNCATE TABLE user;
TRUNCATE TABLE department;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- DEPARTMENTS (12)
-- ============================================================
INSERT INTO department (dept_name, dept_code, hod_name) VALUES
    ('Computer Science & Engineering', 'CSE', 'Dr. D. Sivaganesan'),
    ('Electronics & Communication Engineering', 'ECE', 'Dr. V. K. Sudha'),
    ('Mechanical Engineering', 'MECH', 'Dr. Rama Thirumurugan'),
    ('Civil Engineering', 'CIVIL', 'Dr. R. Venkatasubramani'),
    ('Electrical & Electronics Engineering', 'EEE', 'Dr. A. Senthilkumar'),
    ('Information Technology', 'IT', 'Dr. Meenachi Loganathan'),
    ('Cyber Security', 'CYBER', 'Dr. K. N. Vijeyakumar'),
    ('Artificial Intelligence and Data Science', 'AI-DS', 'Dr. A. Noble Mary Juliet'),
    ('Advanced Communication Technology', 'ACT', 'Dr. R. Sudhakar'),
    ('VLSI Design and Technology', 'VLSI', 'Mr. N. Saravanakumar'),
    ('Master of Computer Applications', 'MCA', 'Dr. R. Muthusami'),
    ('Physical Education & Sports', 'PED', 'Dr. A. Abdul Halik');

-- ============================================================
-- USERS (1 Admin + 12 Staff + 20 Students)
-- All passwords: admin='admin123', staff='staff123', students='password123' (bcrypt hashed, cost 10)
-- ============================================================
-- Admin (user_id = 1)
INSERT INTO user (username, email, password_hash, role) VALUES
    ('admin', 'admin@mcet.in', '$2a$10$Q9FvebkbqXtrwgDGAe6geuFDR4zBcVZIIyN3FDXoOTWUC.nPkOthm', 'Admin');

-- Staff Coordinators (user_id = 2 to 13)
INSERT INTO user (username, email, password_hash, role) VALUES
    ('staff.cse', 'staff.cse@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.ece', 'staff.ece@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.mech', 'staff.mech@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.civil', 'staff.civil@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.eee', 'staff.eee@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.it', 'staff.it@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.cyber', 'staff.cyber@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.aids', 'staff.aids@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.act', 'staff.act@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.vlsi', 'staff.vlsi@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.mca', 'staff.mca@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff'),
    ('staff.sports', 'staff.sports@mcet.in', '$2a$10$NS/qM51MbdaqWmqj2l0SdO441.fD4SwcXLWWOBdQF1PAJEZv8oOOy', 'Staff');

-- Students (20, user_id = 14 to 33)
INSERT INTO user (username, email, password_hash, role) VALUES
    ('stu.21cs001', '21cs001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21cs002', '21cs002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21cs003', '21cs003@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21cs004', '21cs004@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.22cs001', '22cs001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.22cs002', '22cs002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21ec001', '21ec001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21ec002', '21ec002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.22ec001', '22ec001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21me001', '21me001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21me002', '21me002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.22me001', '22me001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21cv001', '21cv001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21cv002', '21cv002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21ee001', '21ee001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.21ee002', '21ee002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.23cs001', '23cs001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.23cs002', '23cs002@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.23ec001', '23ec001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student'),
    ('stu.23me001', '23me001@mcet.in', '$2a$10$OVnOaHDkcOXfbUZPFh5qt.yJqUt6pl9uJaqEMxxM.vS5fY/cZNmsq', 'Student');

-- ============================================================
-- STAFF PROFILES (12 Staff members for all 11 departments + sports)
-- ============================================================
INSERT INTO staff (user_id, full_name, department_id, designation, email, mobile) VALUES
    (2, 'Dr. G. Anupriya',          1, 'Professor',                  'staff.cse@mcet.in',    '9876543210'),
    (3, 'Ms. R. Sherine Jenny',     2, 'Assistant Professor',        'staff.ece@mcet.in',    '9876543211'),
    (4, 'Mr. S. Naveenkumar',       3, 'Assistant Professor',        'staff.mech@mcet.in',   '9876543212'),
    (5, 'Mr. A. Manikandan',        4, 'Assistant Professor',        'staff.civil@mcet.in',  '9876543213'),
    (6, 'Mr. M. Mahendran',         5, 'Assistant Professor',        'staff.eee@mcet.in',    '9876543214'),
    (7, 'Ms. S. Soundariya',        6, 'Assistant Professor',        'staff.it@mcet.in',     '9876543215'),
    (8, 'Ms. M. Jotheeswari',       7, 'Assistant Professor',        'staff.cyber@mcet.in',  '9876543216'),
    (9, 'Mr. M. Arun',              8, 'Assistant Professor',        'staff.aids@mcet.in',   '9876543217'),
    (10, 'Mr. M. Vignesh',          9, 'Assistant Professor',        'staff.act@mcet.in',    '9876543218'),
    (11, 'Mr. S. Mahalingam',       10, 'Assistant Professor',        'staff.vlsi@mcet.in',   '9876543219'),
    (12, 'Mr. K. Madusudanan',      11, 'Assistant Professor',        'staff.mca@mcet.in',    '9876543220'),
    (13, 'Dr. A. Abdul Halik',      12, 'Physical Education Director','staff.sports@mcet.in', '9876543221');

-- ============================================================
-- STUDENT PROFILES (20)
-- ============================================================
INSERT INTO student (user_id, roll_number, full_name, department_id, year_of_study, email, mobile) VALUES
    (14, '21CS001', 'Arjun Mehta',        1, 4, '21cs001@mcet.in', '9000000001'),
    (15, '21CS002', 'Divya Nair',          1, 4, '21cs002@mcet.in', '9000000002'),
    (16, '21CS003', 'Karthik Raja',        1, 4, '21cs003@mcet.in', '9000000003'),
    (17, '21CS004', 'Meera Pillai',        1, 4, '21cs004@mcet.in', '9000000004'),
    (18, '22CS001', 'Rohit Sharma',        1, 3, '22cs001@mcet.in', '9000000005'),
    (19, '22CS002', 'Sneha Iyer',          1, 3, '22cs002@mcet.in', '9000000006'),
    (20, '21EC001', 'Vijay Kumar',         2, 4, '21ec001@mcet.in', '9000000007'),
    (21, '21EC002', 'Priya Devi',          2, 4, '21ec002@mcet.in', '9000000008'),
    (22, '22EC001', 'Naveen Raj',          2, 3, '22ec001@mcet.in', '9000000009'),
    (23, '21ME001', 'Suresh Babu',         3, 4, '21me001@mcet.in', '9000000010'),
    (24, '21ME002', 'Kavitha Selvam',      3, 4, '21me002@mcet.in', '9000000011'),
    (25, '22ME001', 'Dinesh Mohan',        3, 3, '22me001@mcet.in', '9000000012'),
    (26, '21CV001', 'Anand Krishnan',      4, 4, '21cv001@mcet.in', '9000000013'),
    (27, '21CV002', 'Lakshmi Priya',       4, 4, '21cv002@mcet.in', '9000000014'),
    (28, '21EE001', 'Ravi Chandran',       5, 2, '21ee001@mcet.in', '9000000015'),
    (29, '21EE002', 'Deepa Muthuraman',    5, 2, '21ee002@mcet.in', '9000000016'),
    (30, '23CS001', 'Arun Sundar',         1, 2, '23cs001@mcet.in', '9000000017'),
    (31, '23CS002', 'Janani Balaji',       1, 2, '23cs002@mcet.in', '9000000018'),
    (32, '23EC001', 'Ganesh Prabhu',       2, 2, '23ec001@mcet.in', '9000000019'),
    (33, '23ME001', 'Surya Prakash',       3, 2, '23me001@mcet.in', '9000000020');

-- ============================================================
-- CLUBS (11 Official MCET Clubs)
-- ============================================================
INSERT INTO club (club_name, category, advisor_staff_id) VALUES
    ('Cyber Club',                  'Technical', 7),
    ('Science-Maths-Tech Club',     'Technical', 1),
    ('Gyan - Quiz Club',            'Academic',  6),
    ('Fine Arts Club',              'Cultural',  2),
    ('Muthamizh Mandram',           'Cultural',  2),
    ('Photography Club',            'Cultural',  2),
    ('Environmental Club',          'Social',    12),
    ('Climate Action Unit Club',    'Social',    12),
    ('Youth Red Cross (YRC)',       'Social',    12),
    ('Rostrum Club',                'Academic',  11),
    ('Youth Parliament Club (YPC)', 'Academic',  11);

-- ============================================================
-- EVENTS (5 events - mixed statuses)
-- ============================================================
INSERT INTO event (event_name, category, description, event_date, venue, organiser, reg_deadline, max_participants, status, dept_id, created_by) VALUES
    ('Inter-Department Cricket Tournament',   'Sports',        'Annual inter-department cricket tournament. Teams of 11 players each.', '2026-12-15', 'College Cricket Ground', 'Sports Committee', '2026-12-10', 100, 'Upcoming',  NULL, 1),
    ('TechFest 2026 - Coding Challenge',      'Technical',     'Competitive programming event with multiple rounds. Individual participation.', '2026-11-20', 'CSE Lab Block', 'CSE Department', '2026-11-15', 60,  'Upcoming',  1,    1),
    ('Cultural Nite 2026',                    'Cultural',      'Annual cultural celebration featuring dance, music, and drama performances.', '2026-11-30', 'College Auditorium', 'Cultural Committee', '2026-11-25', 200, 'Upcoming',  NULL, 1),
    ('National Robotics Olympiad - Regional', 'Technical',     'Regional qualifier for national robotics competition. Team of 3.', '2026-10-05', 'ECE Seminar Hall', 'ECE Department', '2026-09-30', 30,  'Completed', 2,    1),
    ('Workshop on Machine Learning',          'Workshop',      'Two-day intensive workshop on ML fundamentals and hands-on coding.', '2026-09-20', 'CSE Seminar Hall', 'CSE Department', '2026-09-15', 50,  'Completed', 1,    1);

-- ============================================================
-- EVENT-STAFF ASSIGNMENTS
-- ============================================================
INSERT INTO event_staff (event_id, staff_id) VALUES
    (1, 12), -- Cricket: Sports Coordinator (Dr. A. Abdul Halik)
    (2, 1),  -- TechFest: CSE Staff (Dr. G. Anupriya)
    (3, 2),  -- Cultural: ECE Staff (Ms. R. Sherine Jenny)
    (4, 2),  -- Robotics: ECE Staff (Ms. R. Sherine Jenny)
    (5, 1);  -- ML Workshop: CSE Staff (Dr. G. Anupriya)

-- ============================================================
-- PARTICIPATIONS (for completed events)
-- ============================================================
-- Robotics Olympiad (event 4)
INSERT INTO participation (event_id, student_id, approval_status, attendance_status, result_position, event_level) VALUES
    (4, 1,  'Approved', 'Present', 'Winner',     'National'),
    (4, 2,  'Approved', 'Present', 'Runner-Up',  'National'),
    (4, 7,  'Approved', 'Present', 'Participant', 'National'),
    (4, 9,  'Approved', 'Present', 'Participant', 'National'),
    (4, 11, 'Approved', 'Present', 'Participant', 'National');

-- ML Workshop (event 5)
INSERT INTO participation (event_id, student_id, approval_status, attendance_status, result_position, event_level) VALUES
    (5, 1,  'Approved', 'Present', 'Participant', 'College'),
    (5, 3,  'Approved', 'Present', 'Participant', 'College'),
    (5, 5,  'Approved', 'Present', 'Participant', 'College'),
    (5, 6,  'Approved', 'Present', 'Participant', 'College'),
    (5, 9,  'Approved', 'Present', 'Participant', 'College'),
    (5, 10, 'Approved', 'Absent',  'Participant', 'College');

-- ============================================================
-- POINTS (for completed events)
-- ============================================================
-- Robotics Olympiad points (National level)
INSERT INTO points (student_id, event_id, participation_id, points_awarded, description) VALUES
    (1, 4, 1, 100, 'National Winner - Robotics Olympiad'),
    (2, 4, 2, 90,  'National Runner-Up - Robotics Olympiad'),
    (7, 4, 3, 75,  'National Participant - Robotics Olympiad'),
    (9, 4, 4, 75,  'National Participant - Robotics Olympiad'),
    (11,4, 5, 75,  'National Participant - Robotics Olympiad');

-- ML Workshop points (College Participant)
INSERT INTO points (student_id, event_id, participation_id, points_awarded, description) VALUES
    (1, 5, 6,  10, 'Participant - ML Workshop'),
    (3, 5, 7,  10, 'Participant - ML Workshop'),
    (5, 5, 8,  10, 'Participant - ML Workshop'),
    (6, 5, 9,  10, 'Participant - ML Workshop'),
    (9, 5, 10, 10, 'Participant - ML Workshop');

-- ============================================================
-- RANKINGS (initial computation)
-- ============================================================
INSERT INTO ranking (student_id, total_points, events_count, overall_rank, dept_rank, year_rank) VALUES
    (1,  110, 2, 1, 1, 1),  -- Arjun: 100 + 10
    (2,  90,  1, 2, 2, 2),  -- Divya: 90
    (7,  75,  1, 3, 1, 1),  -- Vijay (ECE): 75
    (9,  85,  2, 4, 3, 1),  -- Rohit: 75 + 10
    (11, 75,  1, 5, 2, 1),  -- Priya Devi: 75
    (3,  10,  1, 6, 4, 2),  -- Karthik: 10
    (5,  10,  1, 7, 5, 1),  -- Rohit Sharma: 10
    (6,  10,  1, 8, 6, 1),  -- Sneha: 10
    (4,  0,   0, 9, 7, 2),
    (8,  0,   0, 10,1, 2),
    (10, 0,   0, 11,2, 1),
    (12, 0,   0, 12,3, 2),
    (13, 0,   0, 13,2, 1),
    (14, 0,   0, 14,1, 2),
    (15, 0,   0, 15,2, 2),
    (16, 0,   0, 16,3, 1),
    (17, 0,   0, 17,1, 2),
    (18, 0,   0, 18,2, 2),
    (19, 0,   0, 19,1, 1),
    (20, 0,   0, 20,2, 1);

-- ============================================================
-- ACHIEVEMENTS
-- ============================================================
INSERT INTO achievement (student_id, event_id, achievement_type, description, awarded_date) VALUES
    (1, 4, 'Winner',     'First Place - National Robotics Olympiad Regional', '2026-10-05'),
    (2, 4, 'Runner-Up',  'Second Place - National Robotics Olympiad Regional', '2026-10-05');

-- ============================================================
-- NOTIFICATIONS
-- ============================================================
INSERT INTO notification (title, message, target_role, created_by) VALUES
    ('TechFest 2025 - Registrations Open!', 'Register now for TechFest 2025 Coding Challenge. Limited seats available!', 'Student', 1),
    ('Cricket Tournament - Team Registration', 'Inter-Department Cricket Tournament registrations are now open. Register your team before Dec 10!', 'Student', 1),
    ('Cultural Nite 2025 - Participate & Shine!', 'Showcase your talent at Cultural Nite 2025. Dance, Music, Drama - all categories open!', 'Student', 1);
