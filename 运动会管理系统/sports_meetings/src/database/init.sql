-- 创建数据库
CREATE DATABASE IF NOT EXISTS sports_meetings DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sports_meetings;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    student_id VARCHAR(12) NOT NULL UNIQUE,
    department VARCHAR(50) NOT NULL,
    role INT NOT NULL DEFAULT 0, -- 0: 普通用户, 1: 管理员
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建运动项目表
CREATE TABLE IF NOT EXISTS events (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL, -- 田赛/径赛
    gender VARCHAR(10) NOT NULL, -- 男子/女子
    description TEXT,
    event_date DATE,
    location VARCHAR(100),
    max_participants INT NOT NULL,
    record_holder VARCHAR(50),
    record VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT '未开始', -- 未开始/报名中/已结束
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建报名表
CREATE TABLE IF NOT EXISTS registrations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    event_id INT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT '待审核', -- 待审核/已通过/已拒绝
    group_number VARCHAR(20), -- 分组编号
    track_number VARCHAR(20), -- 赛道编号
    result VARCHAR(20), -- 比赛成绩
    ranking INT, -- 排名
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

-- 创建团体积分表
CREATE TABLE IF NOT EXISTS team_scores (
    id INT PRIMARY KEY AUTO_INCREMENT,
    department VARCHAR(50) NOT NULL,
    event_id INT NOT NULL,
    score INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(id)
);

-- 创建破记录信息表
CREATE TABLE IF NOT EXISTS records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    event_id INT NOT NULL,
    user_id INT NOT NULL,
    old_record VARCHAR(20),
    new_record VARCHAR(20) NOT NULL,
    record_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 插入默认管理员账号
INSERT INTO users (username, password, real_name, student_id, department, role)
VALUES ('admin', '123456', '管理员', '000000000000', '系统管理员', 1)
ON DUPLICATE KEY UPDATE username = username; 