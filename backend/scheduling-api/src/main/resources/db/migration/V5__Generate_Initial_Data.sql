-- V5__Generate_Initial_Data.sql
-- H2兼容的初始数据生成脚本
-- 生成45位教师、40间教室、20个班级、60门课程

-- 教师数据 (45位)
INSERT INTO teacher (name, gender, age, teaching_years, department, title, subject, phone, email, status) VALUES
-- 语文组 (8人)
('王明华', '男', 45, 20, '语文组', '高级教师', '语文', '13800101001', 'wangmh@school.edu.cn', 'ACTIVE'),
('李秀英', '女', 42, 18, '语文组', '高级教师', '语文', '13800101002', 'lixy@school.edu.cn', 'ACTIVE'),
('张文静', '女', 35, 10, '语文组', '一级教师', '语文', '13800101003', 'zhangwj@school.edu.cn', 'ACTIVE'),
('刘建国', '男', 38, 12, '语文组', '一级教师', '语文', '13800101004', 'liujg@school.edu.cn', 'ACTIVE'),
('陈晓燕', '女', 30, 6, '语文组', '二级教师', '语文', '13800101005', 'chenxy@school.edu.cn', 'ACTIVE'),
('赵志强', '男', 52, 28, '语文组', '特级教师', '语文', '13800101006', 'zhaozq@school.edu.cn', 'ACTIVE'),
('孙丽华', '女', 40, 15, '语文组', '高级教师', '语文', '13800101007', 'sunlh@school.edu.cn', 'ACTIVE'),
('周文博', '男', 33, 8, '语文组', '一级教师', '语文', '13800101008', 'zhouwb@school.edu.cn', 'ACTIVE'),
-- 数学组 (10人)
('吴国强', '男', 48, 24, '数学组', '特级教师', '数学', '13800102001', 'wugq@school.edu.cn', 'ACTIVE'),
('郑美玲', '女', 39, 14, '数学组', '高级教师', '数学', '13800102002', 'zhengml@school.edu.cn', 'ACTIVE'),
('黄志远', '男', 44, 20, '数学组', '高级教师', '数学', '13800102003', 'huangzy@school.edu.cn', 'ACTIVE'),
('林小红', '女', 32, 8, '数学组', '一级教师', '数学', '13800102004', 'linxh@school.edu.cn', 'ACTIVE'),
('杨建军', '男', 50, 26, '数学组', '特级教师', '数学', '13800102005', 'yangjj@school.edu.cn', 'ACTIVE'),
('徐雅琴', '女', 36, 11, '数学组', '一级教师', '数学', '13800102006', 'xuyq@school.edu.cn', 'ACTIVE'),
('马伟明', '男', 41, 16, '数学组', '高级教师', '数学', '13800102007', 'mawm@school.edu.cn', 'ACTIVE'),
('朱晓芳', '女', 28, 5, '数学组', '二级教师', '数学', '13800102008', 'zhuxf@school.edu.cn', 'ACTIVE'),
('胡国华', '男', 55, 30, '数学组', '特级教师', '数学', '13800102009', 'hugh@school.edu.cn', 'ACTIVE'),
('郭丽娟', '女', 34, 9, '数学组', '一级教师', '数学', '13800102010', 'guolj@school.edu.cn', 'ACTIVE'),
-- 英语组 (8人)
('何雪梅', '女', 43, 19, '英语组', '高级教师', '英语', '13800103001', 'hexm@school.edu.cn', 'ACTIVE'),
('罗志刚', '男', 37, 12, '英语组', '一级教师', '英语', '13800103002', 'luozg@school.edu.cn', 'ACTIVE'),
('梁晓燕', '女', 31, 7, '英语组', '一级教师', '英语', '13800103003', 'liangxy@school.edu.cn', 'ACTIVE'),
('宋文杰', '男', 46, 22, '英语组', '高级教师', '英语', '13800103004', 'songwj@school.edu.cn', 'ACTIVE'),
('唐雅静', '女', 29, 5, '英语组', '二级教师', '英语', '13800103005', 'tangyj@school.edu.cn', 'ACTIVE'),
('许明辉', '男', 40, 15, '英语组', '高级教师', '英语', '13800103006', 'xumh@school.edu.cn', 'ACTIVE'),
('韩晓红', '女', 35, 10, '英语组', '一级教师', '英语', '13800103007', 'hanxh@school.edu.cn', 'ACTIVE'),
('冯志远', '男', 51, 27, '英语组', '特级教师', '英语', '13800103008', 'fengzy@school.edu.cn', 'ACTIVE'),
-- 物理组 (6人)
('邓国强', '男', 47, 23, '物理组', '高级教师', '物理', '13800104001', 'denggq@school.edu.cn', 'ACTIVE'),
('曹晓丽', '女', 33, 9, '物理组', '一级教师', '物理', '13800104002', 'caoxl@school.edu.cn', 'ACTIVE'),
('彭志华', '男', 42, 18, '物理组', '高级教师', '物理', '13800104003', 'pengzh@school.edu.cn', 'ACTIVE'),
('蒋文静', '女', 27, 4, '物理组', '二级教师', '物理', '13800104004', 'jiangwj@school.edu.cn', 'ACTIVE'),
('蔡建国', '男', 54, 29, '物理组', '特级教师', '物理', '13800104005', 'caijg@school.edu.cn', 'ACTIVE'),
('贾晓燕', '女', 38, 13, '物理组', '一级教师', '物理', '13800104006', 'jiaxy@school.edu.cn', 'ACTIVE'),
-- 化学组 (5人)
('薛志强', '男', 44, 20, '化学组', '高级教师', '化学', '13800105001', 'xuezq@school.edu.cn', 'ACTIVE'),
('阎丽华', '女', 36, 11, '化学组', '一级教师', '化学', '13800105002', 'yanlh@school.edu.cn', 'ACTIVE'),
('潘文博', '男', 30, 6, '化学组', '二级教师', '化学', '13800105003', 'panwb@school.edu.cn', 'ACTIVE'),
('董秀英', '女', 49, 25, '化学组', '特级教师', '化学', '13800105004', 'dongxy@school.edu.cn', 'ACTIVE'),
('程志远', '男', 41, 16, '化学组', '高级教师', '化学', '13800105005', 'chengzy@school.edu.cn', 'ACTIVE'),
-- 生物组 (4人)
('魏国华', '男', 39, 14, '生物组', '高级教师', '生物', '13800106001', 'weigb@school.edu.cn', 'ACTIVE'),
('石晓芳', '女', 32, 8, '生物组', '一级教师', '生物', '13800106002', 'shixf@school.edu.cn', 'ACTIVE'),
('叶志明', '男', 46, 21, '生物组', '高级教师', '生物', '13800106003', 'yezm@school.edu.cn', 'ACTIVE'),
('余雅琴', '女', 28, 5, '生物组', '二级教师', '生物', '13800106004', 'yuyq@school.edu.cn', 'ACTIVE'),
-- 政治组 (2人)
('田文杰', '男', 45, 21, '政治组', '高级教师', '政治', '13800107001', 'tianwj@school.edu.cn', 'ACTIVE'),
('杜晓红', '女', 37, 12, '政治组', '一级教师', '政治', '13800107002', 'duxh@school.edu.cn', 'ACTIVE'),
-- 历史组 (2人)
('丁志刚', '男', 50, 26, '历史组', '特级教师', '历史', '13800108001', 'dingzg@school.edu.cn', 'ACTIVE'),
('沈丽娟', '女', 34, 9, '历史组', '一级教师', '历史', '13800108002', 'shenlj@school.edu.cn', 'ACTIVE');

-- 教室数据 (40间)
INSERT INTO room (code, campus, capacity, multimedia, floor, room_type, equipment, status) VALUES
-- A栋教学楼 (15间)
('A101', '主校区', 50, TRUE, 1, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('A102', '主校区', 45, FALSE, 1, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('A103', '主校区', 50, TRUE, 1, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('A201', '主校区', 55, TRUE, 2, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('A202', '主校区', 45, FALSE, 2, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('A203', '主校区', 50, TRUE, 2, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('A301', '主校区', 60, TRUE, 3, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('A302', '主校区', 50, FALSE, 3, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('A303', '主校区', 55, TRUE, 3, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('A401', '主校区', 50, TRUE, 4, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('A402', '主校区', 45, FALSE, 4, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'MAINTENANCE'),
('A403', '主校区', 50, TRUE, 4, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('A501', '主校区', 55, TRUE, 5, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('A502', '主校区', 50, FALSE, 5, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('A503', '主校区', 45, TRUE, 5, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
-- B栋教学楼 (10间)
('B101', '主校区', 80, TRUE, 1, 'LECTURE', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true,"microphone":true}', 'NORMAL'),
('B102', '主校区', 70, TRUE, 1, 'LECTURE', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('B201', '主校区', 60, TRUE, 2, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('B202', '主校区', 55, FALSE, 2, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('B301', '主校区', 65, TRUE, 3, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL'),
('B302', '主校区', 50, FALSE, 3, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('B401', '主校区', 60, TRUE, 4, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('B402', '主校区', 55, FALSE, 4, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'DISABLED'),
('B501', '主校区', 75, TRUE, 5, 'LECTURE', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true,"microphone":true}', 'NORMAL'),
('B502', '主校区', 50, TRUE, 5, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
-- C栋实验楼 (10间实验室)
('C101', '主校区', 40, TRUE, 1, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C102', '主校区', 35, TRUE, 1, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C201', '主校区', 40, TRUE, 2, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C202', '主校区', 35, TRUE, 2, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'MAINTENANCE'),
('C301', '主校区', 45, TRUE, 3, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C302', '主校区', 40, TRUE, 3, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C401', '主校区', 35, TRUE, 4, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C402', '主校区', 30, TRUE, 4, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C501', '主校区', 40, TRUE, 5, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
('C502', '主校区', 35, TRUE, 5, 'LAB', '{"projector":true,"computer":true,"air_conditioner":true,"lab_equipment":true,"safety_equipment":true}', 'NORMAL'),
-- D栋教学楼 (5间)
('D101', '东校区', 50, TRUE, 1, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('D102', '东校区', 45, FALSE, 1, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('D201', '东校区', 55, TRUE, 2, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true}', 'NORMAL'),
('D202', '东校区', 50, FALSE, 2, 'ORDINARY', '{"whiteboard":true,"air_conditioner":true}', 'NORMAL'),
('D301', '东校区', 60, TRUE, 3, 'MULTIMEDIA', '{"projector":true,"computer":true,"air_conditioner":true,"whiteboard":true,"sound_system":true}', 'NORMAL');

-- 班级数据 (20个)
INSERT INTO class_group (name, major, grade, student_count, head_teacher_id, head_teacher_name, established_date, classroom, status) VALUES
-- 高一年级 (5个班)
('高一(1)班', '理科', 10, 45, 1, '王明华', '2023-09-01 00:00:00', 'A101', 'ACTIVE'),
('高一(2)班', '理科', 10, 43, 2, '李秀英', '2023-09-01 00:00:00', 'A102', 'ACTIVE'),
('高一(3)班', '文科', 10, 42, 3, '张文静', '2023-09-01 00:00:00', 'A103', 'ACTIVE'),
('高一(4)班', '文科', 10, 44, 4, '刘建国', '2023-09-01 00:00:00', 'A201', 'ACTIVE'),
('高一(5)班', '综合', 10, 40, 5, '陈晓燕', '2023-09-01 00:00:00', 'A202', 'ACTIVE'),
-- 高二年级 (5个班)
('高二(1)班', '理科', 11, 46, 9, '吴国强', '2022-09-01 00:00:00', 'A301', 'ACTIVE'),
('高二(2)班', '理科', 11, 44, 10, '郑美玲', '2022-09-01 00:00:00', 'A302', 'ACTIVE'),
('高二(3)班', '文科', 11, 41, 11, '黄志远', '2022-09-01 00:00:00', 'A303', 'ACTIVE'),
('高二(4)班', '文科', 11, 43, 12, '林小红', '2022-09-01 00:00:00', 'A401', 'ACTIVE'),
('高二(5)班', '综合', 11, 39, 13, '杨建军', '2022-09-01 00:00:00', 'A403', 'ACTIVE'),
-- 高三年级 (5个班)
('高三(1)班', '理科', 12, 47, 17, '何雪梅', '2021-09-01 00:00:00', 'A501', 'ACTIVE'),
('高三(2)班', '理科', 12, 45, 18, '罗志刚', '2021-09-01 00:00:00', 'A502', 'ACTIVE'),
('高三(3)班', '文科', 12, 42, 19, '梁晓燕', '2021-09-01 00:00:00', 'A503', 'ACTIVE'),
('高三(4)班', '文科', 12, 44, 20, '宋文杰', '2021-09-01 00:00:00', 'B201', 'ACTIVE'),
('高三(5)班', '综合', 12, 38, 21, '唐雅静', '2021-09-01 00:00:00', 'B202', 'ACTIVE'),
-- 初中年级 (5个班)
('初三(1)班', '综合', 9, 48, 25, '邓国强', '2022-09-01 00:00:00', 'B301', 'ACTIVE'),
('初三(2)班', '综合', 9, 46, 26, '曹晓丽', '2022-09-01 00:00:00', 'B302', 'ACTIVE'),
('初二(1)班', '综合', 8, 50, 30, '薛志强', '2023-09-01 00:00:00', 'B401', 'ACTIVE'),
('初二(2)班', '综合', 8, 47, 31, '阎丽华', '2023-09-01 00:00:00', 'D101', 'ACTIVE'),
('初一(1)班', '综合', 7, 52, 35, '魏国华', '2024-09-01 00:00:00', 'D102', 'ACTIVE');

-- 学期数据
INSERT INTO semester (semester_id, name, start_date, end_date, teaching_weeks, is_current, is_active) VALUES
('2024-2025-1', '2024-2025学年第一学期', '2024-09-01', '2025-01-15', 20, FALSE, TRUE),
('2024-2025-2', '2024-2025学年第二学期', '2025-02-17', '2025-07-05', 20, FALSE, TRUE),
('2025-2026-1', '2025-2026学年第一学期', '2025-09-01', '2026-01-15', 20, FALSE, TRUE),
('2025-2026-2', '2025-2026学年第二学期', '2026-02-16', '2026-07-03', 20, TRUE, TRUE);

-- 课程数据 (60门)
INSERT INTO course (name, code, credits, weekly_hours, total_hours, student_count, require_multimedia, teacher_id, teacher_name, class_group_id, class_group_name, course_type, applicable_grade, semester, description, status) VALUES
-- 语文课程 (10门)
('语文', 'YW-001', 4, 4, 80, 45, FALSE, 1, '王明华', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-002', 4, 4, 80, 43, FALSE, 2, '李秀英', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-003', 4, 4, 80, 42, FALSE, 3, '张文静', 3, '高一(3)班', 'REQUIRED', '10', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-004', 4, 4, 80, 46, FALSE, 4, '刘建国', 4, '高一(4)班', 'REQUIRED', '10', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-005', 4, 4, 80, 44, FALSE, 5, '陈晓燕', 5, '高一(5)班', 'REQUIRED', '10', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-006', 4, 4, 80, 46, FALSE, 6, '赵志强', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-007', 4, 4, 80, 44, FALSE, 7, '孙丽华', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文', 'YW-008', 4, 4, 80, 42, FALSE, 8, '周文博', 8, '高二(3)班', 'REQUIRED', '11', '2025-2026-2', '高中语文必修课程', 'ACTIVE'),
('语文阅读与写作', 'YW-X01', 2, 2, 40, 45, FALSE, 1, '王明华', 1, '高一(1)班', 'ELECTIVE', '10', '2025-2026-2', '语文拓展选修课', 'ACTIVE'),
('语文阅读与写作', 'YW-X02', 2, 2, 40, 46, FALSE, 6, '赵志强', 6, '高二(1)班', 'ELECTIVE', '11', '2025-2026-2', '语文拓展选修课', 'ACTIVE'),
-- 数学课程 (12门)
('数学', 'SX-001', 5, 5, 100, 45, FALSE, 9, '吴国强', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-002', 5, 5, 100, 43, FALSE, 10, '郑美玲', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-003', 5, 5, 100, 42, FALSE, 11, '黄志远', 3, '高一(3)班', 'REQUIRED', '10', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-004', 5, 5, 100, 44, FALSE, 12, '林小红', 4, '高一(4)班', 'REQUIRED', '10', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-005', 5, 5, 100, 40, FALSE, 13, '杨建军', 5, '高一(5)班', 'REQUIRED', '10', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-006', 5, 5, 100, 46, FALSE, 14, '徐雅琴', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-007', 5, 5, 100, 44, FALSE, 15, '马伟明', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-008', 5, 5, 100, 41, FALSE, 16, '朱晓芳', 8, '高二(3)班', 'REQUIRED', '11', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-009', 5, 5, 100, 47, FALSE, 17, '胡国华', 11, '高三(1)班', 'REQUIRED', '12', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学', 'SX-010', 5, 5, 100, 45, FALSE, 18, '郭丽娟', 12, '高三(2)班', 'REQUIRED', '12', '2025-2026-2', '高中数学必修课程', 'ACTIVE'),
('数学竞赛辅导', 'SX-X01', 2, 2, 40, 45, FALSE, 9, '吴国强', 1, '高一(1)班', 'ELECTIVE', '10', '2025-2026-2', '数学竞赛辅导课程', 'ACTIVE'),
('数学竞赛辅导', 'SX-X02', 2, 2, 40, 47, FALSE, 17, '胡国华', 11, '高三(1)班', 'ELECTIVE', '12', '2025-2026-2', '数学竞赛辅导课程', 'ACTIVE'),
-- 英语课程 (10门)
('英语', 'YY-001', 4, 4, 80, 45, TRUE, 19, '何雪梅', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-002', 4, 4, 80, 43, TRUE, 20, '罗志刚', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-003', 4, 4, 80, 42, TRUE, 21, '梁晓燕', 3, '高一(3)班', 'REQUIRED', '10', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-004', 4, 4, 80, 44, TRUE, 22, '宋文杰', 4, '高一(4)班', 'REQUIRED', '10', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-005', 4, 4, 80, 40, TRUE, 23, '唐雅静', 5, '高一(5)班', 'REQUIRED', '10', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-006', 4, 4, 80, 46, TRUE, 24, '许明辉', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-007', 4, 4, 80, 44, TRUE, 25, '韩晓红', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语', 'YY-008', 4, 4, 80, 42, TRUE, 26, '冯志远', 8, '高二(3)班', 'REQUIRED', '11', '2025-2026-2', '高中英语必修课程', 'ACTIVE'),
('英语口语', 'YY-X01', 2, 2, 40, 45, TRUE, 19, '何雪梅', 1, '高一(1)班', 'ELECTIVE', '10', '2025-2026-2', '英语口语选修课', 'ACTIVE'),
('英语口语', 'YY-X02', 2, 2, 40, 46, TRUE, 24, '许明辉', 6, '高二(1)班', 'ELECTIVE', '11', '2025-2026-2', '英语口语选修课', 'ACTIVE'),
-- 物理课程 (8门)
('物理', 'WL-001', 4, 4, 80, 45, TRUE, 27, '邓国强', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理', 'WL-002', 4, 4, 80, 43, TRUE, 28, '曹晓丽', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理', 'WL-003', 4, 4, 80, 46, TRUE, 29, '彭志华', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理', 'WL-004', 4, 4, 80, 44, TRUE, 30, '蒋文静', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理', 'WL-005', 4, 4, 80, 47, TRUE, 31, '蔡建国', 11, '高三(1)班', 'REQUIRED', '12', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理', 'WL-006', 4, 4, 80, 45, TRUE, 32, '贾晓燕', 12, '高三(2)班', 'REQUIRED', '12', '2025-2026-2', '高中物理必修课程', 'ACTIVE'),
('物理实验', 'WL-S01', 2, 2, 40, 45, TRUE, 27, '邓国强', 1, '高一(1)班', 'PRACTICE', '10', '2025-2026-2', '物理实验课程', 'ACTIVE'),
('物理实验', 'WL-S02', 2, 2, 40, 46, TRUE, 29, '彭志华', 6, '高二(1)班', 'PRACTICE', '11', '2025-2026-2', '物理实验课程', 'ACTIVE'),
-- 化学课程 (6门)
('化学', 'HX-001', 4, 4, 80, 45, TRUE, 33, '薛志强', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中化学必修课程', 'ACTIVE'),
('化学', 'HX-002', 4, 4, 80, 43, TRUE, 34, '阎丽华', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中化学必修课程', 'ACTIVE'),
('化学', 'HX-003', 4, 4, 80, 46, TRUE, 35, '潘文博', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中化学必修课程', 'ACTIVE'),
('化学', 'HX-004', 4, 4, 80, 44, TRUE, 36, '董秀英', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中化学必修课程', 'ACTIVE'),
('化学实验', 'HX-S01', 2, 2, 40, 45, TRUE, 33, '薛志强', 1, '高一(1)班', 'PRACTICE', '10', '2025-2026-2', '化学实验课程', 'ACTIVE'),
('化学实验', 'HX-S02', 2, 2, 40, 46, TRUE, 35, '潘文博', 6, '高二(1)班', 'PRACTICE', '11', '2025-2026-2', '化学实验课程', 'ACTIVE'),
-- 生物课程 (5门)
('生物', 'SW-001', 3, 3, 60, 45, TRUE, 37, '魏国华', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中生物必修课程', 'ACTIVE'),
('生物', 'SW-002', 3, 3, 60, 43, TRUE, 38, '石晓芳', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中生物必修课程', 'ACTIVE'),
('生物', 'SW-003', 3, 3, 60, 46, TRUE, 39, '叶志明', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中生物必修课程', 'ACTIVE'),
('生物', 'SW-004', 3, 3, 60, 44, TRUE, 40, '余雅琴', 7, '高二(2)班', 'REQUIRED', '11', '2025-2026-2', '高中生物必修课程', 'ACTIVE'),
('生物实验', 'SW-S01', 2, 2, 40, 45, TRUE, 37, '魏国华', 1, '高一(1)班', 'PRACTICE', '10', '2025-2026-2', '生物实验课程', 'ACTIVE'),
-- 政治课程 (3门)
('思想政治', 'ZZ-001', 3, 3, 60, 45, FALSE, 41, '田文杰', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中思想政治必修课程', 'ACTIVE'),
('思想政治', 'ZZ-002', 3, 3, 60, 43, FALSE, 42, '杜晓红', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中思想政治必修课程', 'ACTIVE'),
('思想政治', 'ZZ-003', 3, 3, 60, 46, FALSE, 41, '田文杰', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中思想政治必修课程', 'ACTIVE'),
-- 历史课程 (3门)
('历史', 'LS-001', 3, 3, 60, 45, FALSE, 43, '丁志刚', 1, '高一(1)班', 'REQUIRED', '10', '2025-2026-2', '高中历史必修课程', 'ACTIVE'),
('历史', 'LS-002', 3, 3, 60, 43, FALSE, 44, '沈丽娟', 2, '高一(2)班', 'REQUIRED', '10', '2025-2026-2', '高中历史必修课程', 'ACTIVE'),
('历史', 'LS-003', 3, 3, 60, 46, FALSE, 43, '丁志刚', 6, '高二(1)班', 'REQUIRED', '11', '2025-2026-2', '高中历史必修课程', 'ACTIVE'),
-- 初中课程 (3门)
('初中语文', 'CZ-YW-001', 4, 4, 80, 48, FALSE, 1, '王明华', 16, '初三(1)班', 'REQUIRED', '9', '2025-2026-2', '初中语文课程', 'ACTIVE'),
('初中数学', 'CZ-SX-001', 5, 5, 100, 48, FALSE, 9, '吴国强', 16, '初三(1)班', 'REQUIRED', '9', '2025-2026-2', '初中数学课程', 'ACTIVE'),
('初中英语', 'CZ-YY-001', 4, 4, 80, 48, TRUE, 19, '何雪梅', 16, '初三(1)班', 'REQUIRED', '9', '2025-2026-2', '初中英语课程', 'ACTIVE');
