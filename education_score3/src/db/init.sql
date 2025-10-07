-- 创建数据库
CREATE DATABASE IF NOT EXISTS education_scores DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE education_scores;



-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    name VARCHAR(50) NOT NULL,
    role INT NOT NULL COMMENT '1:学生,2:班长,3:班主任,4:辅导员,5:管理员'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学生基本信息表（只存储基本信息，减少更新）
CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    class_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (id) REFERENCES users(id),
    INDEX idx_student_id (student_id),
    INDEX idx_class_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评分项表（可以有多个评分项）
CREATE TABLE IF NOT EXISTS score_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(20) NOT NULL COMMENT '加分项/扣分项',
    score DOUBLE NOT NULL,
    description TEXT,
    requirements TEXT,
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评分记录表（一个学生一条记录）
CREATE TABLE IF NOT EXISTS score_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    base_score DOUBLE DEFAULT 0 COMMENT '基础分',
    exam_score DOUBLE DEFAULT 0 COMMENT '考察分',
    bonus_score DOUBLE DEFAULT 0 COMMENT '加分总计',
    deduct_score DOUBLE DEFAULT 0 COMMENT '扣分总计',
    total_score DOUBLE DEFAULT 0 COMMENT '总分',
    class_rank INT DEFAULT 0 COMMENT '班级排名',
    grade_rank INT DEFAULT 0 COMMENT '年级排名',
    submit_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id),
    UNIQUE KEY idx_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评分记录项目表（记录每个评分项的得分）
CREATE TABLE IF NOT EXISTS score_record_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    score_record_id INT NOT NULL,
    score_item_id INT NOT NULL,
    score DOUBLE NOT NULL COMMENT '实际得分',
    proof_material VARCHAR(255) COMMENT '证明材料路径',
    status VARCHAR(20) DEFAULT '待审核' COMMENT '待审核/已通过/已拒绝',
    comment TEXT COMMENT '审核意见',
    submitter_id INT NOT NULL COMMENT '提交人ID',
    submit_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (score_record_id) REFERENCES score_records(id),
    FOREIGN KEY (score_item_id) REFERENCES score_items(id),
    FOREIGN KEY (submitter_id) REFERENCES users(id),
    INDEX idx_record_status (score_record_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 班级教师关联表
CREATE TABLE IF NOT EXISTS class_teacher (
    id INT PRIMARY KEY AUTO_INCREMENT,
    class_name VARCHAR(50) NOT NULL,
    teacher_id INT NOT NULL,
    role INT NOT NULL COMMENT '3:班主任,4:辅导员',
    FOREIGN KEY (teacher_id) REFERENCES users(id),
    INDEX idx_class_teacher (class_name, teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;




-- 插入管理员账号
INSERT INTO users (username, password, name, role)
VALUES ('admin', '123456', '系统管理员', 5);

-- 插入教师账号
INSERT INTO users (username, password, name, role) VALUES
                                                       ('t001', '123456', '张老师', 3),
                                                       ('t002', '123456', '李老师', 3),
                                                       ('t003', '123456', '王辅导', 4),
                                                       ('t004', '123456', '赵辅导', 4);

-- 关联教师和班级
INSERT INTO class_teacher (class_name, teacher_id, role) VALUES
                                                             ('计算机2401', 2, 3),
                                                             ('计算机2402', 3, 3),
                                                             ('计算机2401', 4, 4),
                                                             ('计算机2402', 5, 4);

-- 插入学生账号（包括班长）
INSERT INTO users (username, password, name, role) VALUES
-- 计算机2401班
('2024001', '123456', '张三', 2),  -- 班长
('2024002', '123456', '李四', 1),
('2024003', '123456', '王五', 1),
('2024004', '123456', '赵六', 1),
('2024005', '123456', '钱七', 1),
-- 计算机2402班
('2024006', '123456', '孙八', 2),  -- 班长
('2024007', '123456', '周九', 1),
('2024008', '123456', '吴十', 1),
('2024009', '123456', '郑十一', 1),
('2024010', '123456', '王十二', 1);

-- 关联学生信息
INSERT INTO students (id, student_id, class_name) VALUES
                                                      (6, '2024001', '计算机2401'),
                                                      (7, '2024002', '计算机2401'),
                                                      (8, '2024003', '计算机2401'),
                                                      (9, '2024004', '计算机2401'),
                                                      (10, '2024005', '计算机2401'),
                                                      (11, '2024006', '计算机2402'),
                                                      (12, '2024007', '计算机2402'),
                                                      (13, '2024008', '计算机2402'),
                                                      (14, '2024009', '计算机2402'),
                                                      (15, '2024010', '计算机2402');

-- 插入评分项
INSERT INTO score_items (name, category, score, description, requirements) VALUES
                                                                               ('担任班干部', '加分项', 5.0, '担任班级干部并认真履职', '班主任证明'),
                                                                               ('获得奖学金', '加分项', 3.0, '获得校级及以上奖学金', '奖学金证书'),
                                                                               ('志愿服务', '加分项', 2.0, '参与志愿服务活动', '志愿服务证明'),
                                                                               ('学科竞赛获奖', '加分项', 4.0, '在学科竞赛中获奖', '获奖证书'),
                                                                               ('违反校规', '扣分项', -5.0, '违反学校规章制度', '处分文件'),
                                                                               ('旷课', '扣分项', -2.0, '无故旷课', '考勤记录'),
                                                                               ('迟到早退', '扣分项', -1.0, '上课迟到或早退', '考勤记录');

-- 创建学生成绩记录
INSERT INTO score_records (student_id, base_score, exam_score) VALUES
                                                                   (6, 80.0, 85.0),
                                                                   (7, 75.0, 82.0),
                                                                   (8, 78.0, 80.0),
                                                                   (9, 82.0, 78.0),
                                                                   (10, 85.0, 88.0),
                                                                   (11, 79.0, 83.0),
                                                                   (12, 81.0, 85.0),
                                                                   (13, 76.0, 79.0),
                                                                   (14, 83.0, 86.0),
                                                                   (15, 80.0, 82.0);

-- 插入一些评分记录项目
INSERT INTO score_record_items (score_record_id, score_item_id, score, status, submitter_id, comment) VALUES
-- 张三的评分记录
(1, 1, 5.0, '已通过', 6, '担任班长，表现优秀'),
(1, 2, 3.0, '已通过', 6, '获得二等奖学金'),
-- 李四的评分记录
(2, 3, 2.0, '已通过', 7, '参与社区志愿服务'),
-- 王五的评分记录
(3, 4, 4.0, '待审核', 8, '在数学竞赛中获得三等奖'),
-- 赵六的评分记录
(4, 6, -2.0, '已通过', 9, '无故旷课2次'),
-- 孙八的评分记录
(6, 1, 5.0, '已通过', 11, '担任班长，工作认真'),
(6, 2, 3.0, '待审核', 11, '获得三等奖学金'),
-- 周九的评分记录
(7, 3, 2.0, '已通过', 12, '参与校园清洁志愿活动'),
-- 吴十的评分记录
(8, 5, -5.0, '已拒绝', 13, '违反宿舍管理规定');

-- 更新总分和排名
UPDATE score_records r1
SET total_score = base_score + exam_score +
                  COALESCE((SELECT SUM(si.score)
                            FROM score_record_items sri
                                     JOIN score_items si ON sri.score_item_id = si.id
                            WHERE sri.score_record_id = r1.id
                              AND sri.status = '已通过'), 0);

-- 更新班级排名
SET @rank = 0;
UPDATE score_records r1
    JOIN students s1 ON r1.student_id = s1.id
SET r1.class_rank = (
    SELECT rank_num FROM (
                             SELECT r2.id, (@rank := @rank + 1) as rank_num
                             FROM score_records r2
                                      JOIN students s2 ON r2.student_id = s2.id
                             WHERE s2.class_name = s1.class_name
                             ORDER BY r2.total_score DESC
                         ) ranks
    WHERE ranks.id = r1.id
);

-- 更新年级排名
SET @rank = 0;
UPDATE score_records r1
SET r1.grade_rank = (
    SELECT rank_num FROM (
                             SELECT r2.id, (@rank := @rank + 1) as rank_num
                             FROM score_records r2
                             ORDER BY r2.total_score DESC
                         ) ranks
    WHERE ranks.id = r1.id
);