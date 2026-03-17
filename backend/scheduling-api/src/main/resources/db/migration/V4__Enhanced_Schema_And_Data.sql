-- V4__Enhanced_Schema_And_Data.sql
-- H2兼容的增强版表结构 - 使用ALTER TABLE添加新列

-- 教师表：添加新列
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS gender VARCHAR(8);
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS age INT;
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS teaching_years INT;
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS subject VARCHAR(64);
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS phone VARCHAR(20);
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS email VARCHAR(128);
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX IF NOT EXISTS idx_teacher_department ON teacher(department);
CREATE INDEX IF NOT EXISTS idx_teacher_status ON teacher(status);

-- 教室表：添加新列
ALTER TABLE room ADD COLUMN IF NOT EXISTS floor INT;
ALTER TABLE room ADD COLUMN IF NOT EXISTS room_type VARCHAR(32) DEFAULT 'ORDINARY';
ALTER TABLE room ADD COLUMN IF NOT EXISTS equipment VARCHAR(512);
ALTER TABLE room ADD COLUMN IF NOT EXISTS status VARCHAR(16) DEFAULT 'NORMAL';

CREATE INDEX IF NOT EXISTS idx_room_campus ON room(campus);
CREATE INDEX IF NOT EXISTS idx_room_status ON room(status);
CREATE INDEX IF NOT EXISTS idx_room_type ON room(room_type);

-- 班级表：添加新列
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS student_count INT;
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS head_teacher_id BIGINT;
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS head_teacher_name VARCHAR(64);
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS established_date TIMESTAMP;
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS classroom VARCHAR(32);
ALTER TABLE class_group ADD COLUMN IF NOT EXISTS status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX IF NOT EXISTS idx_class_grade ON class_group(grade);
CREATE INDEX IF NOT EXISTS idx_class_major ON class_group(major);
CREATE INDEX IF NOT EXISTS idx_class_head_teacher ON class_group(head_teacher_id);

-- 课程表：添加新列
ALTER TABLE course ADD COLUMN IF NOT EXISTS code VARCHAR(32);
ALTER TABLE course ADD COLUMN IF NOT EXISTS credits INT;
ALTER TABLE course ADD COLUMN IF NOT EXISTS total_hours INT;
ALTER TABLE course ADD COLUMN IF NOT EXISTS teacher_name VARCHAR(64);
ALTER TABLE course ADD COLUMN IF NOT EXISTS class_group_name VARCHAR(64);
ALTER TABLE course ADD COLUMN IF NOT EXISTS course_type VARCHAR(32) DEFAULT 'REQUIRED';
ALTER TABLE course ADD COLUMN IF NOT EXISTS applicable_grade VARCHAR(32);
ALTER TABLE course ADD COLUMN IF NOT EXISTS semester VARCHAR(32);
ALTER TABLE course ADD COLUMN IF NOT EXISTS description VARCHAR(512);
ALTER TABLE course ADD COLUMN IF NOT EXISTS status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX IF NOT EXISTS idx_course_code ON course(code);
CREATE INDEX IF NOT EXISTS idx_course_type ON course(course_type);
CREATE INDEX IF NOT EXISTS idx_course_semester ON course(semester);

-- 课表安排表：添加新列（如果需要）
ALTER TABLE timetable_assignment ADD COLUMN IF NOT EXISTS semester_id VARCHAR(32);
