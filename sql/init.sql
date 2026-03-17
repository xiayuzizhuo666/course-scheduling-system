CREATE DATABASE IF NOT EXISTS course_scheduling DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE course_scheduling;

CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    department VARCHAR(64) NOT NULL,
    title VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS class_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    major VARCHAR(128) NOT NULL,
    grade INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    campus VARCHAR(64) NOT NULL,
    capacity INT NOT NULL,
    multimedia TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    weekly_hours INT NOT NULL,
    student_count INT NOT NULL,
    require_multimedia TINYINT(1) NOT NULL DEFAULT 0,
    teacher_id BIGINT NOT NULL,
    class_group_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_course_teacher_class (teacher_id, class_group_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_course_class_group FOREIGN KEY (class_group_id) REFERENCES class_group (id)
);

CREATE TABLE IF NOT EXISTS timetable_assignment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    semester_id VARCHAR(32) NOT NULL,
    course_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    class_group_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    day_of_week INT NOT NULL,
    period INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_timetable_teacher_time (teacher_id, day_of_week, period),
    INDEX idx_timetable_class_time (class_group_id, day_of_week, period),
    INDEX idx_timetable_room_time (room_id, day_of_week, period)
);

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
