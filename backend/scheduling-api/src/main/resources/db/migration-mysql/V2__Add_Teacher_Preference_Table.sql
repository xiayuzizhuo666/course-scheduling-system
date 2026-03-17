-- V2__Add_Teacher_Preference_Table.sql
-- 教师偏好设置表 - MySQL版本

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

CREATE TABLE IF NOT EXISTS export_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    semester_id VARCHAR(32) NOT NULL,
    dimension VARCHAR(16) NOT NULL,
    format VARCHAR(8) NOT NULL,
    entity_ids VARCHAR(500),
    file_name VARCHAR(256),
    file_size BIGINT,
    status VARCHAR(16) NOT NULL,
    error_message TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    INDEX idx_export_log_user (user_id),
    INDEX idx_export_log_semester (semester_id),
    INDEX idx_export_log_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
