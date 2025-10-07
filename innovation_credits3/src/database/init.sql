-- 创建数据库
CREATE DATABASE IF NOT EXISTS innovation_credits3 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE innovation_credits3;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    name VARCHAR(50),
    student_id VARCHAR(20),
    department VARCHAR(50),
    teacher_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (teacher_id) REFERENCES users(id)
);

-- 创建认证标准表
CREATE TABLE IF NOT EXISTS credit_standards (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(100) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    description TEXT,
    max_credits DECIMAL(4,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建学分申请表
CREATE TABLE IF NOT EXISTS credit_applications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    teacher_id INT NOT NULL,
    standard_id INT NOT NULL,
    applied_credits DECIMAL(4,2) NOT NULL,
    approved_credits DECIMAL(4,2),
    content TEXT,
    materials_path VARCHAR(255),
    status VARCHAR(20) DEFAULT 'pending',
    grade VARCHAR(20),
    comment TEXT,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (teacher_id) REFERENCES users(id),
    FOREIGN KEY (standard_id) REFERENCES credit_standards(id)
);

-- 插入默认管理员账号
INSERT INTO users (username, password, role, name) 
VALUES ('admin', 'admin123', 'admin', '系统管理员')
ON DUPLICATE KEY UPDATE username = username; 

-- 插入测试教师数据
INSERT INTO users (username, password, role, name, department) VALUES
('teacher1', 'teacher1123', 'teacher', '张老师', '计算机科学与技术学院'),
('teacher2', 'teacher2123', 'teacher', '李老师', '电子信息工程学院'),
('teacher3', 'teacher3123', 'teacher', '王老师', '机械工程学院')
ON DUPLICATE KEY UPDATE username = username;

-- 插入测试学生数据
INSERT INTO users (username, password, role, name, student_id, department, teacher_id) VALUES
('student1', '123456', 'student', '张三', '2021001', '计算机科学与技术学院', 2),
('student2', '234567', 'student', '李四', '2021002', '计算机科学与技术学院', 2),
('student3', '345678', 'student', '王五', '2021003', '电子信息工程学院', 3),
('student4', '456789', 'student', '赵六', '2021004', '电子信息工程学院', 3),
('student5', '567890', 'student', '钱七', '2021005', '机械工程学院', 4)
ON DUPLICATE KEY UPDATE username = username;

-- 插入学分认证标准
INSERT INTO credit_standards (category, item_name, description, max_credits) VALUES
('学术竞赛', '全国大学生数学竞赛', '参加全国大学生数学竞赛并获得奖项', 2.0),
('学术竞赛', '全国大学生电子设计竞赛', '参加全国大学生电子设计竞赛并获得奖项', 2.0),
('学术竞赛', '全国大学生机械创新设计大赛', '参加全国大学生机械创新设计大赛并获得奖项', 2.0),
('科研项目', '校级科研项目', '参与校级科研项目并完成结题', 1.5),
('科研项目', '省级科研项目', '参与省级科研项目并完成结题', 2.0),
('科研项目', '国家级科研项目', '参与国家级科研项目并完成结题', 3.0),
('学术论文', '核心期刊论文', '以第一作者在核心期刊发表论文', 2.0),
('学术论文', 'SCI/EI论文', '以第一作者发表SCI/EI论文', 3.0),
('专利成果', '实用新型专利', '获得实用新型专利授权', 1.5),
('专利成果', '发明专利', '获得发明专利授权', 2.0);

-- 插入一些测试的学分申请数据
INSERT INTO credit_applications (student_id, teacher_id, standard_id, applied_credits, approved_credits, content, status, grade, comment, applied_at, approved_at) VALUES
(5, 2, 1, 2.0, 2.0, '参加2023年全国大学生数学竞赛获得一等奖', 'approved', '优秀', '材料完整，成绩优异', '2023-12-01 10:00:00', '2023-12-02 14:30:00'),
(6, 2, 2, 2.0, 1.5, '参加2023年全国大学生电子设计竞赛获得二等奖', 'approved', '良好', '材料完整，成绩良好', '2023-12-01 11:00:00', '2023-12-02 15:30:00'),
(7, 3, 3, 2.0, 2.0, '参加2023年全国大学生机械创新设计大赛获得一等奖', 'approved', '优秀', '材料完整，成绩优异', '2023-12-01 12:00:00', '2023-12-02 16:30:00'),
(8, 3, 4, 1.5, 1.5, '参与校级科研项目《人工智能在机械设计中的应用》', 'approved', '良好', '项目完成质量好', '2023-12-01 13:00:00', '2023-12-02 17:30:00'),
(9, 4, 7, 2.0, 2.0, '在《计算机研究与发展》发表论文《深度学习在图像识别中的应用》', 'approved', '优秀', '论文质量高，影响因子好', '2023-12-01 14:00:00', '2023-12-02 18:30:00'),
(5, 2, 5, 2.0, NULL, '参与省级科研项目《大数据分析在智能制造中的应用》', 'pending', NULL, NULL, '2023-12-03 10:00:00', NULL),
(6, 2, 8, 3.0, NULL, '在SCI期刊发表论文《区块链技术在供应链管理中的应用》', 'pending', NULL, NULL, '2023-12-03 11:00:00', NULL); 