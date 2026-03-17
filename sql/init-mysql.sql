-- MySQL数据库初始化脚本
-- 智能课程排课系统
-- 执行前请确保MySQL服务正在运行

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS course_scheduling 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE course_scheduling;

-- 3. 创建教师表
CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    department VARCHAR(64) NOT NULL,
    title VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. 创建班级表
CREATE TABLE IF NOT EXISTS class_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    major VARCHAR(128) NOT NULL,
    grade INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. 创建教室表
CREATE TABLE IF NOT EXISTS room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    campus VARCHAR(64) NOT NULL,
    capacity INT NOT NULL,
    multimedia TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. 创建课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    weekly_hours INT NOT NULL,
    student_count INT NOT NULL,
    require_multimedia TINYINT(1) NOT NULL DEFAULT 0,
    teacher_id BIGINT NOT NULL,
    class_group_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_teacher_class (teacher_id, class_group_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_course_class_group FOREIGN KEY (class_group_id) REFERENCES class_group (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. 创建排课安排表
CREATE TABLE IF NOT EXISTS timetable_assignment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    semester_id VARCHAR(32) NOT NULL,
    course_id BIGINT NOT NULL,
    course_name VARCHAR(128) NOT NULL,
    teacher_id BIGINT NOT NULL,
    class_group_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    room_code VARCHAR(32) NOT NULL,
    day_of_week INT NOT NULL,
    period INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_timetable_semester (semester_id),
    INDEX idx_timetable_teacher_time (teacher_id, day_of_week, period),
    INDEX idx_timetable_class_time (class_group_id, day_of_week, period),
    INDEX idx_timetable_room_time (room_id, day_of_week, period)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. 创建数据历史表
CREATE TABLE IF NOT EXISTS data_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(32) NOT NULL,
    entity_id BIGINT NOT NULL,
    operation_type VARCHAR(16) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    operator VARCHAR(64),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_history_entity (entity_type, entity_id),
    INDEX idx_history_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. 创建教师偏好表
CREATE TABLE IF NOT EXISTS teacher_preference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    teacher_id BIGINT NOT NULL,
    semester_id VARCHAR(32) NOT NULL,
    preference_type VARCHAR(32) NOT NULL,
    day_of_week INT,
    start_period INT,
    end_period INT,
    room_id BIGINT,
    priority INT NOT NULL DEFAULT 1,
    weight DOUBLE NOT NULL DEFAULT 1.0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_teacher_pref_teacher (teacher_id),
    INDEX idx_teacher_pref_semester (semester_id),
    INDEX idx_teacher_pref_type (preference_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. 创建导出日志表
CREATE TABLE IF NOT EXISTS export_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    semester_id VARCHAR(32) NOT NULL,
    export_dimension VARCHAR(32) NOT NULL,
    export_format VARCHAR(16) NOT NULL,
    entity_ids TEXT,
    file_name VARCHAR(256),
    record_count INT,
    export_time_ms BIGINT,
    status VARCHAR(16) NOT NULL,
    error_message TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_export_log_user (user_id),
    INDEX idx_export_log_semester (semester_id),
    INDEX idx_export_log_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. 创建学期表
CREATE TABLE IF NOT EXISTS semester (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    semester_id VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(64) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    teaching_weeks INT,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    is_current TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_semester_active (is_active),
    INDEX idx_semester_current (is_current)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. 创建通知表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(32) NOT NULL,
    channel VARCHAR(16) NOT NULL DEFAULT 'SYSTEM',
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    read_at DATETIME,
    reference_type VARCHAR(32),
    reference_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notification_user (user_id),
    INDEX idx_notification_type (type),
    INDEX idx_notification_read (is_read),
    INDEX idx_notification_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. 插入初始数据
INSERT INTO teacher(name, department, title) VALUES
('张老师', '计算机学院', '副教授'),
('李老师', '计算机学院', '讲师');

INSERT INTO class_group(name, major, grade) VALUES
('计科2201', '计算机科学与技术', 2022),
('软工2201', '软件工程', 2022);

INSERT INTO room(code, campus, capacity, multimedia) VALUES
('A101', '主校区', 60, 1),
('A102', '主校区', 40, 0);

INSERT INTO course(name, weekly_hours, student_count, require_multimedia, teacher_id, class_group_id) VALUES
('数据结构', 2, 45, 1, 1, 1),
('操作系统', 2, 45, 1, 1, 1),
('软件工程导论', 2, 38, 0, 2, 2);

INSERT INTO semester (semester_id, name, start_date, end_date, teaching_weeks, is_active, is_current) VALUES
('2025-Fall', '2025年秋季学期', '2025-09-01', '2026-01-15', 18, 1, 1),
('2026-Spring', '2026年春季学期', '2026-02-20', '2026-07-10', 18, 1, 0);

-- 14. 显示创建结果
SELECT '初始化完成!' AS Status;
SHOW TABLES;
