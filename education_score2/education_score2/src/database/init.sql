-- 创建数据库
CREATE DATABASE IF NOT EXISTS education_point DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE education_score;

-- 创建角色表
CREATE TABLE roles (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200)
);

-- 创建班级表
CREATE TABLE classes (
    class_id INT PRIMARY KEY AUTO_INCREMENT,
    class_name VARCHAR(50) NOT NULL,
    grade_year INT NOT NULL,
    major VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建用户表
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    class_id INT,
    student_id VARCHAR(20) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES classes(class_id)
);

-- 创建用户角色关联表
CREATE TABLE user_roles (
    user_id INT,
    role_id INT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

-- 创建评分标准表
CREATE TABLE score_standards (
    standard_id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    base_score DECIMAL(5,2),
    max_score DECIMAL(5,2),
    min_score DECIMAL(5,2),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建加分项表
CREATE TABLE bonus_items (
    bonus_id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    score_value DECIMAL(5,2) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建学生加分申请表
CREATE TABLE student_bonus_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    bonus_id INT,
    proof_materials TEXT,
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    score DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (bonus_id) REFERENCES bonus_items(bonus_id)
);

-- 创建评分记录表
CREATE TABLE score_records (
    record_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    academic_year VARCHAR(20) NOT NULL,
    base_score DECIMAL(5,2) DEFAULT 0,
    exam_score DECIMAL(5,2) DEFAULT 0,
    bonus_score DECIMAL(5,2) DEFAULT 0,
    deduction_score DECIMAL(5,2) DEFAULT 0,
    total_score DECIMAL(5,2) DEFAULT 0,
    status ENUM('draft', 'submitted', 'approved') DEFAULT 'draft',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

-- 创建审核记录表
CREATE TABLE audit_records (
    audit_id INT PRIMARY KEY AUTO_INCREMENT,
    record_id INT,
    auditor_id INT,
    audit_type ENUM('self', 'monitor', 'teacher', 'counselor') NOT NULL,
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    comments TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (record_id) REFERENCES score_records(record_id),
    FOREIGN KEY (auditor_id) REFERENCES users(user_id)
);

-- 创建扣分项表
drop table if exists deduction_items;
CREATE TABLE deduction_items (
    deduction_id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    score_value DECIMAL(5,2) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建学生扣分申请表
drop table if exists student_deduction_applications;
CREATE TABLE student_deduction_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    deduction_id INT,
    proof_materials TEXT,
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    score DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (deduction_id) REFERENCES deduction_items(deduction_id)
);

-- 插入角色数据
INSERT INTO roles (role_name, description) VALUES
('admin', '系统管理员'),
('student', '学生'),
('monitor', '班长'),
('teacher', '班主任'),
('counselor', '辅导员');

-- 插入班级数据
INSERT INTO classes (class_name, grade_year, major) VALUES
('软件2401', 2024, '软件工程'),
('软件2402', 2024, '软件工程'),
('软件2401', 2024, '软件工程');

-- 插入管理员用户
INSERT INTO users (username, password, real_name, email) VALUES
('admin1', '123456', '系统管理员', 'admin@example.com');

-- 为管理员分配角色
INSERT INTO user_roles (user_id, role_id) 
SELECT u.user_id, r.role_id 
FROM users u, roles r 
WHERE u.username = 'admin1' AND r.role_name = 'admin';

-- 插入评分标准
INSERT INTO score_standards (category, item_name, base_score, max_score, min_score, description) VALUES
('基础分', '思想政治', 20, 20, 0, '思想政治表现评分'),
('基础分', '学习态度', 20, 20, 0, '学习态度评分'),
('考察分', '出勤情况', 10, 10, 0, '课程出勤情况'),
('考察分', '课堂表现', 10, 10, 0, '课堂参与度和表现');

-- 插入加分项
INSERT INTO bonus_items (category, item_name, score_value, description) VALUES
('学生干部', '班长', 5, '担任班长职务'),
('学生干部', '学习委员', 3, '担任学习委员职务'),
('竞赛获奖', '国家级比赛一等奖', 10, '在国家级比赛中获得一等奖'),
('竞赛获奖', '省级比赛一等奖', 8, '在省级比赛中获得一等奖'),
('社会实践', '志愿服务', 2, '参与志愿服务活动'),
('创新创业', '发表论文', 5, '在核心期刊发表论文');

-- 插入示例学生
INSERT INTO users (username, password, real_name, student_id, class_id, email, phone) VALUES
('2023001', '123456', '张三', '2023001', 1, 'zhangsan@example.com', '13800138001'),
('2023002', '123456', '李四', '2023002', 1, 'lisi@example.com', '13800138002'),
('2023003', '123456', '王五', '2023003', 2, 'wangwu@example.com', '13800138003');

-- 为学生分配角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE u.username IN ('2023001', '2023002', '2023003') AND r.role_name = 'student';

-- 为班长分配额外角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE u.username = '2023001' AND r.role_name = 'monitor';

-- 插入示例教师
INSERT INTO users (username, password, real_name, email, phone) VALUES
('teacher1.1', '123456', '张老师', 'teacher1@example.com', '13900139001'),
('counselor1.1', '123456', '李辅导员', 'counselor1@example.com', '13900139002');

-- 为教师分配角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE u.username = 'teacher1.1' AND r.role_name = 'teacher';

INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE u.username = 'counselor1.1' AND r.role_name = 'counselor';







