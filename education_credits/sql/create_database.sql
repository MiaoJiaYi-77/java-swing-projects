-- 创建数据库
CREATE DATABASE IF NOT EXISTS education_credits DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE education_credits;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('student', 'teacher', 'admin') NOT NULL,
    name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建班级表
CREATE TABLE IF NOT EXISTS classes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    class_name VARCHAR(50) NOT NULL,
    grade VARCHAR(20) NOT NULL,
    monitor_id INT,
    head_teacher_id INT,
    counselor_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (monitor_id) REFERENCES users(id),
    FOREIGN KEY (head_teacher_id) REFERENCES users(id),
    FOREIGN KEY (counselor_id) REFERENCES users(id)
);

-- 创建学生表
CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    student_number VARCHAR(20) NOT NULL UNIQUE,
    class_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (class_id) REFERENCES classes(id)
);

-- 创建教师表
CREATE TABLE IF NOT EXISTS teachers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    teacher_number VARCHAR(20) NOT NULL UNIQUE,
    position VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 创建德育学分评分标准表
CREATE TABLE IF NOT EXISTS credit_standards (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    score_type ENUM('base', 'bonus', 'deduction') NOT NULL,
    min_score DECIMAL(5,2) NOT NULL,
    max_score DECIMAL(5,2) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建学分记录表
CREATE TABLE IF NOT EXISTS credit_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    standard_id INT NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    evidence_file VARCHAR(255),
    status ENUM('pending', 'approved', 'rejected') NOT NULL DEFAULT 'pending',
    reviewer_id INT,
    review_comment TEXT,
    academic_year VARCHAR(20) NOT NULL,
    semester INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (standard_id) REFERENCES credit_standards(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

-- 插入管理员账号
INSERT INTO users (username, password, role, name) 
VALUES ('admin', 'admin123', 'admin', '系统管理员');

-- 插入一些德育学分评分标准示例数据
INSERT INTO credit_standards (category, item_name, score_type, min_score, max_score, description) VALUES
('基础分', '学习态度', 'base', 0, 20, '课堂出勤、参与度等'),
('基础分', '行为规范', 'base', 0, 20, '遵守校规校纪情况'),
('加分项', '志愿服务', 'bonus', 0, 5, '参与志愿服务活动'),
('加分项', '学生干部', 'bonus', 0, 10, '担任学生干部职务'),
('加分项', '竞赛获奖', 'bonus', 0, 15, '参加各类比赛获奖'),
('扣分项', '违纪处分', 'deduction', -20, 0, '受到校纪处分'),
('扣分项', '考试作弊', 'deduction', -10, 0, '考试违纪行为'); 