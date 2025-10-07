USE sports_meetings;

-- 插入测试用户数据
INSERT INTO users (username, password, real_name, student_id, department, role) VALUES
('zhangsan', '123456', '张三', '202401001', '计算机科学与技术学院', 0),
('lisi', '123456', '李四', '202401002', '计算机科学与技术学院', 0),
('wangwu', '123456', '王五', '202401003', '电子信息工程学院', 0),
('zhaoliu', '123456', '赵六', '202401004', '电子信息工程学院', 0),
('sunqi', '123456', '孙七', '202401005', '机械工程学院', 0),
('zhouba', '123456', '周八', '202401006', '机械工程学院', 0),
('wujiu', '123456', '吴九', '202401007', '材料科学与工程学院', 0),
('zhengshi', '123456', '郑十', '202401008', '材料科学与工程学院', 0),
('teacher1', '123456', '教师一', '100001', '体育部', 1),
('teacher2', '123456', '教师二', '100002', '体育部', 1);

-- 插入测试项目数据
INSERT INTO events (name, type, gender, description, event_date, location, max_participants, status) VALUES
('100米', '径赛', '男子', '男子100米短跑比赛', '2025-06-01', '田径场', 32, '报名中'),
('100米', '径赛', '女子', '女子100米短跑比赛', '2025-06-01', '田径场', 32, '报名中'),
('200米', '径赛', '男子', '男子200米短跑比赛', '2025-06-02', '田径场', 32, '报名中'),
('200米', '径赛', '女子', '女子200米短跑比赛', '2025-06-02', '田径场', 32, '报名中'),
('400米', '径赛', '男子', '男子400米短跑比赛', '2025-06-03', '田径场', 24, '报名中'),
('400米', '径赛', '女子', '女子400米短跑比赛', '2025-06-03', '田径场', 24, '报名中'),
('800米', '径赛', '男子', '男子800米中距离跑比赛', '2025-06-04', '田径场', 24, '报名中'),
('800米', '径赛', '女子', '女子800米中距离跑比赛', '2025-06-04', '田径场', 24, '报名中'),
('1500米', '径赛', '男子', '男子1500米中距离跑比赛', '2025-06-05', '田径场', 20, '报名中'),
('1500米', '径赛', '女子', '女子1500米中距离跑比赛', '2025-06-05', '田径场', 20, '报名中'),
('跳高', '田赛', '男子', '男子跳高比赛', '2025-06-06', '田径场', 16, '报名中'),
('跳高', '田赛', '女子', '女子跳高比赛', '2025-06-06', '田径场', 16, '报名中'),
('跳远', '田赛', '男子', '男子跳远比赛', '2025-06-07', '田径场', 16, '报名中'),
('跳远', '田赛', '女子', '女子跳远比赛', '2025-06-07', '田径场', 16, '报名中'),
('铅球', '田赛', '男子', '男子铅球比赛', '2025-06-08', '田径场', 16, '报名中'),
('铅球', '田赛', '女子', '女子铅球比赛', '2025-06-08', '田径场', 16, '报名中'),
('4x100米接力', '径赛', '男子', '男子4x100米接力比赛', '2025-06-09', '田径场', 8, '报名中'),
('4x100米接力', '径赛', '女子', '女子4x100米接力比赛', '2025-06-09', '田径场', 8, '报名中');

-- 插入测试报名记录数据
-- 张三报名男子100米和200米
INSERT INTO registrations (user_id, event_id, status) VALUES
(2, 1, '已通过'),  -- 张三报名男子100米
(2, 3, '已通过');  -- 张三报名男子200米

-- 李四报名男子100米和跳远
INSERT INTO registrations (user_id, event_id, status) VALUES
(3, 1, '已通过'),  -- 李四报名男子100米
(3, 13, '已通过'); -- 李四报名男子跳远

-- 王五报名男子400米和800米
INSERT INTO registrations (user_id, event_id, status) VALUES
(4, 5, '已通过'),  -- 王五报名男子400米
(4, 7, '已通过');  -- 王五报名男子800米

-- 赵六报名男子1500米和铅球
INSERT INTO registrations (user_id, event_id, status) VALUES
(5, 9, '已通过'),  -- 赵六报名男子1500米
(5, 15, '已通过'); -- 赵六报名男子铅球

-- 孙七报名女子100米和200米
INSERT INTO registrations (user_id, event_id, status) VALUES
(6, 2, '已通过'),  -- 孙七报名女子100米
(6, 4, '已通过');  -- 孙七报名女子200米

-- 周八报名女子400米和800米
INSERT INTO registrations (user_id, event_id, status) VALUES
(7, 6, '已通过'),  -- 周八报名女子400米
(7, 8, '已通过');  -- 周八报名女子800米

-- 吴九报名女子1500米和跳高
INSERT INTO registrations (user_id, event_id, status) VALUES
(8, 10, '已通过'), -- 吴九报名女子1500米
(8, 12, '已通过'); -- 吴九报名女子跳高

-- 郑十报名女子跳远和铅球
INSERT INTO registrations (user_id, event_id, status) VALUES
(9, 14, '已通过'), -- 郑十报名女子跳远
(9, 16, '已通过'); -- 郑十报名女子铅球

-- 设置一些项目为已结束并添加成绩
-- 更新男子100米为已结束
UPDATE events SET status = '已结束' WHERE id = 1;

-- 添加男子100米成绩和排名
UPDATE registrations SET result = '10.85', ranking = 1, group_number = '1', track_number = '4' WHERE user_id = 2 AND event_id = 1; -- 张三第一名
UPDATE registrations SET result = '11.02', ranking = 2, group_number = '1', track_number = '5' WHERE user_id = 3 AND event_id = 1; -- 李四第二名

-- 更新男子跳远为已结束
UPDATE events SET status = '已结束' WHERE id = 13;

-- 添加男子跳远成绩和排名
UPDATE registrations SET result = '7.15', ranking = 1, group_number = '1', track_number = '1' WHERE user_id = 3 AND event_id = 13; -- 李四第一名

-- 更新女子100米为已结束
UPDATE events SET status = '已结束' WHERE id = 2;

-- 添加女子100米成绩和排名
UPDATE registrations SET result = '12.35', ranking = 1, group_number = '1', track_number = '4' WHERE user_id = 6 AND event_id = 2; -- 孙七第一名

-- 更新女子跳远为已结束
UPDATE events SET status = '已结束' WHERE id = 14;

-- 添加女子跳远成绩和排名
UPDATE registrations SET result = '5.85', ranking = 1, group_number = '1', track_number = '1' WHERE user_id = 9 AND event_id = 14; -- 郑十第一名

-- 添加团体积分
INSERT INTO team_scores (department, event_id, score) VALUES
('计算机科学与技术学院', 1, 12),  -- 男子100米
('计算机科学与技术学院', 13, 7),  -- 男子跳远
('机械工程学院', 2, 7),           -- 女子100米
('材料科学与工程学院', 14, 7);    -- 女子跳远

-- 添加破记录信息
INSERT INTO records (event_id, user_id, old_record, new_record) VALUES
(1, 2, '10.92', '10.85'),  -- 张三打破男子100米记录
(14, 9, '5.75', '5.85');   -- 郑十打破女子跳远记录

-- 更新项目记录
UPDATE events SET record = '10.85', record_holder = '张三' WHERE id = 1;
UPDATE events SET record = '5.85', record_holder = '郑十' WHERE id = 14; 