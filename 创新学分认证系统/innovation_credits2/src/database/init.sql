-- 创建数据库
CREATE DATABASE IF NOT EXISTS innovation_credits2 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE innovation_credits2;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('student', 'teacher', 'admin') NOT NULL,
    name VARCHAR(50) NOT NULL,
    college VARCHAR(50),
    student_id VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创新学分标准表
CREATE TABLE IF NOT EXISTS credit_standards (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(100) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    max_score DECIMAL(3,1) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 学生-导师关系表
CREATE TABLE IF NOT EXISTS student_teacher (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    teacher_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (teacher_id) REFERENCES users(id)
);

-- 学分申请表
CREATE TABLE IF NOT EXISTS credit_applications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    teacher_id INT NOT NULL,
    standard_id INT NOT NULL,
    applied_score DECIMAL(3,1) NOT NULL,
    approved_score DECIMAL(3,1),
    content TEXT NOT NULL,
    materials_path VARCHAR(255),
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    feedback TEXT,
    grade VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (teacher_id) REFERENCES users(id),
    FOREIGN KEY (standard_id) REFERENCES credit_standards(id)
);

-- 插入管理员账号
INSERT INTO users (username, password, role, name) 
VALUES ('admin', 'admin123', 'admin', '系统管理员'); 