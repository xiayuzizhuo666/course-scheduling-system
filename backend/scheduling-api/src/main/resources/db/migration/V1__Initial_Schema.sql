-- V1__Initial_Schema.sql
-- 智能课程排课系统数据库初始化脚本 - H2兼容版本

CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    department VARCHAR(64) NOT NULL,
    title VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS class_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    major VARCHAR(128) NOT NULL,
    grade INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    campus VARCHAR(64) NOT NULL,
    capacity INT NOT NULL,
    multimedia BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    weekly_hours INT NOT NULL,
    student_count INT NOT NULL,
    require_multimedia BOOLEAN NOT NULL DEFAULT FALSE,
    teacher_id BIGINT NOT NULL,
    class_group_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_course_teacher_class ON course(teacher_id, class_group_id);

ALTER TABLE course ADD CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id);
ALTER TABLE course ADD CONSTRAINT fk_course_class_group FOREIGN KEY (class_group_id) REFERENCES class_group (id);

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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_timetable_semester ON timetable_assignment(semester_id);
CREATE INDEX IF NOT EXISTS idx_timetable_teacher_time ON timetable_assignment(teacher_id, day_of_week, period);
CREATE INDEX IF NOT EXISTS idx_timetable_class_time ON timetable_assignment(class_group_id, day_of_week, period);
CREATE INDEX IF NOT EXISTS idx_timetable_room_time ON timetable_assignment(room_id, day_of_week, period);

CREATE TABLE IF NOT EXISTS data_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(32) NOT NULL,
    entity_id BIGINT NOT NULL,
    operation_type VARCHAR(16) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    operator VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_history_entity ON data_history(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_history_time ON data_history(created_at);
