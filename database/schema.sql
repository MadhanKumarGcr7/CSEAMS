-- ============================================================
-- CSEAMS - College Sports & Extracurricular Management System
-- Database Schema (MySQL 8.0)
-- Normalized to Third Normal Form (3NF)
-- ============================================================

CREATE DATABASE IF NOT EXISTS cseams CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cseams;

-- ============================================================
-- 1. DEPARTMENT
-- ============================================================
CREATE TABLE IF NOT EXISTS department (
    dept_id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    dept_name    VARCHAR(100) NOT NULL,
    dept_code    VARCHAR(20)  NOT NULL UNIQUE,
    hod_name     VARCHAR(100),
    is_active    TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (dept_id)
) ENGINE=InnoDB;

-- ============================================================
-- 2. USER
-- ============================================================
CREATE TABLE IF NOT EXISTS user (
    user_id         INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            ENUM('Admin','Staff','Student') NOT NULL,
    is_active       TINYINT(1)  NOT NULL DEFAULT 1,
    failed_attempts INT          NOT NULL DEFAULT 0,
    locked_until    TIMESTAMP    NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login      TIMESTAMP    NULL,
    PRIMARY KEY (user_id),
    INDEX idx_user_email (email),
    INDEX idx_user_role  (role)
) ENGINE=InnoDB;

-- ============================================================
-- 3. STUDENT
-- ============================================================
CREATE TABLE IF NOT EXISTS student (
    student_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       INT UNSIGNED NOT NULL UNIQUE,
    roll_number   VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    department_id INT UNSIGNED NOT NULL,
    year_of_study TINYINT      NOT NULL CHECK (year_of_study BETWEEN 1 AND 4),
    email         VARCHAR(100) NOT NULL,
    mobile        VARCHAR(15),
    profile_photo VARCHAR(255),
    PRIMARY KEY (student_id),
    CONSTRAINT fk_student_user       FOREIGN KEY (user_id)       REFERENCES user(user_id)       ON DELETE CASCADE,
    CONSTRAINT fk_student_department FOREIGN KEY (department_id) REFERENCES department(dept_id),
    INDEX idx_student_roll   (roll_number),
    INDEX idx_student_dept   (department_id),
    INDEX idx_student_year   (year_of_study)
) ENGINE=InnoDB;

-- ============================================================
-- 4. STAFF
-- ============================================================
CREATE TABLE IF NOT EXISTS staff (
    staff_id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       INT UNSIGNED NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    department_id INT UNSIGNED NOT NULL,
    designation   VARCHAR(100),
    email         VARCHAR(100) NOT NULL,
    mobile        VARCHAR(15),
    PRIMARY KEY (staff_id),
    CONSTRAINT fk_staff_user       FOREIGN KEY (user_id)       REFERENCES user(user_id)       ON DELETE CASCADE,
    CONSTRAINT fk_staff_department FOREIGN KEY (department_id) REFERENCES department(dept_id),
    INDEX idx_staff_dept (department_id)
) ENGINE=InnoDB;

-- ============================================================
-- 5. CLUB
-- ============================================================
CREATE TABLE IF NOT EXISTS club (
    club_id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    club_name        VARCHAR(100) NOT NULL,
    category         VARCHAR(50)  NOT NULL,
    advisor_staff_id INT UNSIGNED,
    is_active        TINYINT(1)   NOT NULL DEFAULT 1,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (club_id),
    CONSTRAINT fk_club_advisor FOREIGN KEY (advisor_staff_id) REFERENCES staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- 6. EVENT
-- ============================================================
CREATE TABLE IF NOT EXISTS event (
    event_id         INT UNSIGNED NOT NULL AUTO_INCREMENT,
    event_name       VARCHAR(150) NOT NULL,
    category         ENUM('Sports','Cultural','Technical','Workshop','Seminar','Club Activity') NOT NULL,
    description      TEXT,
    event_date       DATE         NOT NULL,
    venue            VARCHAR(200) NOT NULL,
    organiser        VARCHAR(100) NOT NULL,
    reg_deadline     DATE         NOT NULL,
    max_participants INT          NOT NULL DEFAULT 0,
    status           ENUM('Upcoming','Ongoing','Completed','Cancelled') NOT NULL DEFAULT 'Upcoming',
    dept_id          INT UNSIGNED,
    created_by       INT UNSIGNED NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id),
    CONSTRAINT fk_event_dept       FOREIGN KEY (dept_id)    REFERENCES department(dept_id) ON DELETE SET NULL,
    CONSTRAINT fk_event_created_by FOREIGN KEY (created_by) REFERENCES user(user_id),
    INDEX idx_event_status   (status),
    INDEX idx_event_category (category),
    INDEX idx_event_date     (event_date)
) ENGINE=InnoDB;

-- ============================================================
-- 7. EVENT_STAFF (Many-to-Many junction)
-- ============================================================
CREATE TABLE IF NOT EXISTS event_staff (
    id        INT UNSIGNED NOT NULL AUTO_INCREMENT,
    event_id  INT UNSIGNED NOT NULL,
    staff_id  INT UNSIGNED NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_event_staff (event_id, staff_id),
    CONSTRAINT fk_es_event FOREIGN KEY (event_id) REFERENCES event(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_es_staff FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 8. PARTICIPATION
-- ============================================================
CREATE TABLE IF NOT EXISTS participation (
    participation_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    event_id         INT UNSIGNED NOT NULL,
    student_id       INT UNSIGNED NOT NULL,
    reg_date         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approval_status  ENUM('Pending','Approved','Rejected') NOT NULL DEFAULT 'Pending',
    attendance_status ENUM('Present','Absent','Not Marked') NOT NULL DEFAULT 'Not Marked',
    result_position  ENUM('Winner','Runner-Up','Participant','N/A') NOT NULL DEFAULT 'N/A',
    event_level      ENUM('College','Intercollege','National') NOT NULL DEFAULT 'College',
    PRIMARY KEY (participation_id),
    UNIQUE KEY uq_event_student (event_id, student_id),
    CONSTRAINT fk_part_event   FOREIGN KEY (event_id)   REFERENCES event(event_id)   ON DELETE CASCADE,
    CONSTRAINT fk_part_student FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    INDEX idx_part_student        (student_id),
    INDEX idx_part_approval       (approval_status),
    INDEX idx_part_attendance     (attendance_status)
) ENGINE=InnoDB;

-- ============================================================
-- 9. POINTS
-- ============================================================
CREATE TABLE IF NOT EXISTS points (
    point_id         INT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id       INT UNSIGNED NOT NULL,
    event_id         INT UNSIGNED NOT NULL,
    participation_id INT UNSIGNED NOT NULL UNIQUE,
    points_awarded   INT          NOT NULL DEFAULT 0,
    transaction_date TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description      VARCHAR(255),
    PRIMARY KEY (point_id),
    CONSTRAINT fk_pts_student       FOREIGN KEY (student_id)       REFERENCES student(student_id)         ON DELETE CASCADE,
    CONSTRAINT fk_pts_event         FOREIGN KEY (event_id)         REFERENCES event(event_id)             ON DELETE CASCADE,
    CONSTRAINT fk_pts_participation FOREIGN KEY (participation_id) REFERENCES participation(participation_id) ON DELETE CASCADE,
    INDEX idx_pts_student (student_id)
) ENGINE=InnoDB;

-- ============================================================
-- 10. RANKING
-- ============================================================
CREATE TABLE IF NOT EXISTS ranking (
    ranking_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id    INT UNSIGNED NOT NULL UNIQUE,
    total_points  INT          NOT NULL DEFAULT 0,
    events_count  INT          NOT NULL DEFAULT 0,
    overall_rank  INT,
    dept_rank     INT,
    year_rank     INT,
    last_updated  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (ranking_id),
    CONSTRAINT fk_rank_student FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    INDEX idx_rank_overall (overall_rank),
    INDEX idx_rank_dept    (dept_rank),
    INDEX idx_rank_year    (year_rank)
) ENGINE=InnoDB;

-- ============================================================
-- 11. ACHIEVEMENT
-- ============================================================
CREATE TABLE IF NOT EXISTS achievement (
    achievement_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id       INT UNSIGNED NOT NULL,
    event_id         INT UNSIGNED NOT NULL,
    achievement_type ENUM('Winner','Runner-Up','Participation','Special Award') NOT NULL,
    description      VARCHAR(255),
    awarded_date     DATE         NOT NULL,
    certificate_path VARCHAR(500),
    PRIMARY KEY (achievement_id),
    CONSTRAINT fk_ach_student FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_ach_event   FOREIGN KEY (event_id)   REFERENCES event(event_id)   ON DELETE CASCADE,
    INDEX idx_ach_student (student_id),
    INDEX idx_ach_event   (event_id)
) ENGINE=InnoDB;

-- ============================================================
-- 12. NOTIFICATION
-- ============================================================
CREATE TABLE IF NOT EXISTS notification (
    notification_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    title           VARCHAR(200) NOT NULL,
    message         TEXT         NOT NULL,
    target_role     ENUM('Admin','Staff','Student','All') NOT NULL DEFAULT 'All',
    target_dept_id  INT UNSIGNED,
    is_read         TINYINT(1)   NOT NULL DEFAULT 0,
    created_by      INT UNSIGNED NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    CONSTRAINT fk_notif_dept FOREIGN KEY (target_dept_id) REFERENCES department(dept_id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_user FOREIGN KEY (created_by)     REFERENCES user(user_id),
    INDEX idx_notif_role    (target_role),
    INDEX idx_notif_created (created_at)
) ENGINE=InnoDB;

-- ============================================================
-- 13. AUDIT_LOG
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_log (
    log_id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id     INT UNSIGNED,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   INT UNSIGNED,
    details     TEXT,
    ip_address  VARCHAR(45),
    timestamp   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id),
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE SET NULL,
    INDEX idx_audit_user      (user_id),
    INDEX idx_audit_timestamp (timestamp),
    INDEX idx_audit_action    (action)
) ENGINE=InnoDB;

-- ============================================================
-- POINTS CONFIGURATION TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS points_config (
    config_id    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    level        ENUM('College','Intercollege','National') NOT NULL,
    position     ENUM('Winner','Runner-Up','Participant') NOT NULL,
    points_value INT          NOT NULL DEFAULT 0,
    updated_by   INT UNSIGNED,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (config_id),
    UNIQUE KEY uq_level_position (level, position),
    CONSTRAINT fk_pc_user FOREIGN KEY (updated_by) REFERENCES user(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Default points configuration per SRS FR-047
INSERT INTO points_config (level, position, points_value) VALUES
    ('College',      'Participant', 10),
    ('College',      'Runner-Up',   20),
    ('College',      'Winner',      30),
    ('Intercollege', 'Participant', 20),
    ('Intercollege', 'Runner-Up',   30),
    ('Intercollege', 'Winner',      50),
    ('National',     'Participant', 75),
    ('National',     'Runner-Up',   90),
    ('National',     'Winner',      100);
