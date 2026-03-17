-- V2__Add_Teacher_Preference_Table.sql
-- 教师偏好设置表 - H2兼容版本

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
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_teacher_pref_teacher ON teacher_preference(teacher_id);
CREATE INDEX IF NOT EXISTS idx_teacher_pref_semester ON teacher_preference(semester_id);
CREATE INDEX IF NOT EXISTS idx_teacher_pref_type ON teacher_preference(preference_type);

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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_export_log_user ON export_log(user_id);
CREATE INDEX IF NOT EXISTS idx_export_log_semester ON export_log(semester_id);
CREATE INDEX IF NOT EXISTS idx_export_log_time ON export_log(created_at);
