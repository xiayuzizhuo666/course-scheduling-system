-- V3__Add_Semester_And_Notification_Tables.sql
-- 学期管理表和消息通知表 - H2兼容版本

CREATE TABLE IF NOT EXISTS semester (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    semester_id VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(64) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    teaching_weeks INT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_semester_active ON semester(is_active);
CREATE INDEX IF NOT EXISTS idx_semester_current ON semester(is_current);

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(32) NOT NULL,
    channel VARCHAR(16) NOT NULL DEFAULT 'SYSTEM',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP,
    reference_type VARCHAR(32),
    reference_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notification_user ON notification(user_id);
CREATE INDEX IF NOT EXISTS idx_notification_type ON notification(type);
CREATE INDEX IF NOT EXISTS idx_notification_read ON notification(is_read);
CREATE INDEX IF NOT EXISTS idx_notification_time ON notification(created_at);

INSERT INTO semester (semester_id, name, start_date, end_date, teaching_weeks, is_active, is_current) VALUES
('2025-Fall', '2025年秋季学期', '2025-09-01', '2026-01-15', 18, TRUE, TRUE),
('2026-Spring', '2026年春季学期', '2026-02-20', '2026-07-10', 18, TRUE, FALSE);
