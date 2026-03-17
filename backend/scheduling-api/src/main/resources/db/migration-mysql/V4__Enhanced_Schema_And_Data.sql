-- V4__Enhanced_Schema_And_Data.sql
-- MySQL版本增强版表结构

-- 教师表：添加新列
ALTER TABLE teacher ADD COLUMN gender VARCHAR(8);
ALTER TABLE teacher ADD COLUMN age INT;
ALTER TABLE teacher ADD COLUMN teaching_years INT;
ALTER TABLE teacher ADD COLUMN subject VARCHAR(64);
ALTER TABLE teacher ADD COLUMN phone VARCHAR(20);
ALTER TABLE teacher ADD COLUMN email VARCHAR(128);
ALTER TABLE teacher ADD COLUMN status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX idx_teacher_department ON teacher(department);
CREATE INDEX idx_teacher_status ON teacher(status);

-- 教室表：添加新列
ALTER TABLE room ADD COLUMN floor INT;
ALTER TABLE room ADD COLUMN room_type VARCHAR(32) DEFAULT 'ORDINARY';
ALTER TABLE room ADD COLUMN equipment VARCHAR(512);
ALTER TABLE room ADD COLUMN status VARCHAR(16) DEFAULT 'NORMAL';

CREATE INDEX idx_room_campus ON room(campus);
CREATE INDEX idx_room_status ON room(status);
CREATE INDEX idx_room_type ON room(room_type);

-- 班级表：添加新列
ALTER TABLE class_group ADD COLUMN student_count INT;
ALTER TABLE class_group ADD COLUMN head_teacher_id BIGINT;
ALTER TABLE class_group ADD COLUMN head_teacher_name VARCHAR(64);
ALTER TABLE class_group ADD COLUMN established_date DATETIME;
ALTER TABLE class_group ADD COLUMN classroom VARCHAR(32);
ALTER TABLE class_group ADD COLUMN status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX idx_class_grade ON class_group(grade);
CREATE INDEX idx_class_major ON class_group(major);
CREATE INDEX idx_class_head_teacher ON class_group(head_teacher_id);

-- 课程表：添加新列
ALTER TABLE course ADD COLUMN code VARCHAR(32);
ALTER TABLE course ADD COLUMN credits INT;
ALTER TABLE course ADD COLUMN total_hours INT;
ALTER TABLE course ADD COLUMN teacher_name VARCHAR(64);
ALTER TABLE course ADD COLUMN class_group_name VARCHAR(64);
ALTER TABLE course ADD COLUMN course_type VARCHAR(32) DEFAULT 'REQUIRED';
ALTER TABLE course ADD COLUMN applicable_grade VARCHAR(32);
ALTER TABLE course ADD COLUMN semester VARCHAR(32);
ALTER TABLE course ADD COLUMN description VARCHAR(512);
ALTER TABLE course ADD COLUMN status VARCHAR(16) DEFAULT 'ACTIVE';

CREATE INDEX idx_course_code ON course(code);
CREATE INDEX idx_course_type ON course(course_type);
CREATE INDEX idx_course_semester ON course(semester);
