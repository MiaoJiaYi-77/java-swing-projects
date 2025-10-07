-- 创建数据库
CREATE DATABASE IF NOT EXISTS innovation_credit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE innovation_credit;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(32) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建学生表
CREATE TABLE IF NOT EXISTS students (
    id VARCHAR(32) PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    college VARCHAR(50) NOT NULL,
    grade VARCHAR(20) NOT NULL,
    teacher_id VARCHAR(32),
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (teacher_id) REFERENCES users(id)
);

-- 创建教师表
CREATE TABLE IF NOT EXISTS teachers (
    id VARCHAR(32) PRIMARY KEY,
    teacher_id VARCHAR(20) NOT NULL UNIQUE,
    college VARCHAR(50) NOT NULL,
    title VARCHAR(50),
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 创建创新学分申请表
CREATE TABLE IF NOT EXISTS credit_applications (
    id VARCHAR(32) PRIMARY KEY,
    student_id VARCHAR(32) NOT NULL,
    teacher_id VARCHAR(32) NOT NULL,
    type VARCHAR(50) NOT NULL,
    project VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    applied_credits DECIMAL(4,1) NOT NULL,
    approved_credits DECIMAL(4,1),
    grade VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT '待审核',
    comment TEXT,
    materials VARCHAR(255),
    apply_date TIMESTAMP NOT NULL,
    review_date TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (teacher_id) REFERENCES users(id)
);

-- 创建认证标准表
CREATE TABLE IF NOT EXISTS credit_standards (
    id VARCHAR(32) PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    max_credits DECIMAL(4,1) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
); 