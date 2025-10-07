-- 插入教师用户数据
INSERT INTO users (username, password, role, name) VALUES
('teacher1', '123456', 'teacher', '张老师'),
('teacher2', '123456', 'teacher', '李老师'),
('teacher3', '123456', 'teacher', '王老师'),
('teacher4', '123456', 'teacher', '赵老师');

-- 插入教师信息
INSERT INTO teachers (user_id, teacher_number, position) VALUES
(2, 'T2024001', '班主任'),
(3, 'T2024002', '辅导员'),
(4, 'T2024003', '班主任'),
(5, 'T2024004', '辅导员');

-- 插入班级数据
INSERT INTO classes (class_name, grade, head_teacher_id, counselor_id) VALUES
('计算机1班', '2024', 2, 3),
('计算机2班', '2024', 4, 5);

-- 插入学生用户数据
INSERT INTO users (username, password, role, name) VALUES
('student1', '123456', 'student', '张三'),
('student2', '123456', 'student', '李四'),
('student3', '123456', 'student', '王五'),
('student4', '123456', 'student', '赵六'),
('student5', '123456', 'student', '钱七'),
('student6', '123456', 'student', '孙八');

-- 插入学生信息
INSERT INTO students (user_id, student_number, class_id) VALUES
(6, 'S2024001', 1),
(7, 'S2024002', 1),
(8, 'S2024003', 1),
(9, 'S2024004', 2),
(10, 'S2024005', 2),
(11, 'S2024006', 2);

-- 更新班级班长信息
UPDATE classes SET monitor_id = 6 WHERE id = 1;
UPDATE classes SET monitor_id = 9 WHERE id = 2;

-- 插入一些学分记录示例数据
INSERT INTO credit_records (student_id, standard_id, score, status, reviewer_id, review_comment, academic_year, semester) VALUES
-- 计算机1班学生记录
(1, 1, 18.5, 'approved', 2, '表现良好', '2023-2024', 1),  -- 学习态度
(1, 2, 19.0, 'approved', 2, '遵守纪律', '2023-2024', 1),  -- 行为规范
(1, 3, 4.5, 'approved', 2, '积极参与志愿服务', '2023-2024', 1),  -- 志愿服务
(1, 4, 8.0, 'approved', 2, '担任班长', '2023-2024', 1),  -- 学生干部

(2, 1, 17.0, 'approved', 2, '表现良好', '2023-2024', 1),
(2, 2, 18.5, 'approved', 2, '遵守纪律', '2023-2024', 1),
(2, 5, 10.0, 'approved', 2, '获得校级比赛一等奖', '2023-2024', 1),

(3, 1, 16.5, 'approved', 2, '表现一般', '2023-2024', 1),
(3, 2, 17.0, 'approved', 2, '基本遵守纪律', '2023-2024', 1),
(3, 6, -5.0, 'approved', 2, '轻微违纪', '2023-2024', 1),

-- 计算机2班学生记录
(4, 1, 19.0, 'approved', 4, '表现优秀', '2023-2024', 1),
(4, 2, 19.5, 'approved', 4, '模范遵守纪律', '2023-2024', 1),
(4, 3, 5.0, 'approved', 4, '志愿服务表现突出', '2023-2024', 1),
(4, 4, 10.0, 'approved', 4, '担任班长', '2023-2024', 1),

(5, 1, 18.0, 'approved', 4, '表现良好', '2023-2024', 1),
(5, 2, 18.0, 'approved', 4, '遵守纪律', '2023-2024', 1),
(5, 5, 8.0, 'approved', 4, '获得院级比赛二等奖', '2023-2024', 1),

(6, 1, 17.5, 'approved', 4, '表现良好', '2023-2024', 1),
(6, 2, 17.5, 'approved', 4, '遵守纪律', '2023-2024', 1),
(6, 7, -8.0, 'approved', 4, '考试违纪', '2023-2024', 1); 