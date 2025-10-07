-- 创建数据库
CREATE DATABASE IF NOT EXISTS second_classroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE second_classroom;

create table users
(
    user_id     varchar(20)                         not null
        primary key,
    name        varchar(50)                         not null,
    password    varchar(100)                        not null,
    role        enum ('admin', 'student')           not null,
    college     varchar(50)                         null,
    major       varchar(50)                         null,
    class_name  varchar(50)                         null,
    create_time timestamp default CURRENT_TIMESTAMP null
);

-- 学生组织表
CREATE TABLE IF NOT EXISTS organizations (
    org_id INT AUTO_INCREMENT PRIMARY KEY,
    org_name VARCHAR(100) NOT NULL,
    description TEXT,
    leader_id VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (leader_id) REFERENCES users(user_id)
);

-- 组织成员表
CREATE TABLE IF NOT EXISTS org_members (
    org_id INT,
    user_id VARCHAR(20),
    role ENUM('member', 'leader') NOT NULL,
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (org_id, user_id),
    FOREIGN KEY (org_id) REFERENCES organizations(org_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 活动表
CREATE TABLE IF NOT EXISTS activities (
    activity_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    location VARCHAR(100),
    credit DECIMAL(3,1) NOT NULL,
    max_participants INT,
    status ENUM('draft', 'published', 'ongoing', 'completed', 'cancelled') NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creator_id VARCHAR(20),
    org_id INT,
    FOREIGN KEY (creator_id) REFERENCES users(user_id),
    FOREIGN KEY (org_id) REFERENCES organizations(org_id)
);

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registrations (
    activity_id INT,
    user_id VARCHAR(20),
    status ENUM('registered', 'attended', 'completed', 'cancelled') NOT NULL,
    register_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (activity_id, user_id),
    FOREIGN KEY (activity_id) REFERENCES activities(activity_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 荣誉证书表
CREATE TABLE IF NOT EXISTS certificates (
    cert_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(20) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    credit DECIMAL(3,1) NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    status ENUM('pending', 'approved', 'rejected') NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 权限表
CREATE TABLE IF NOT EXISTS permissions (
    user_id VARCHAR(20),
    permission_type ENUM('activity_audit', 'cert_audit', 'org_manage', 'student_manage') NOT NULL,
    grant_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, permission_type),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 插入用户
INSERT INTO users (user_id, name, password, role, college, major, class_name)
VALUES
    ('admin01', '王老师', '123456', 'admin', '信息工程学院', '计算机科学与技术', NULL),
    ('s001', '李明', '123456', 'student', '信息工程学院', '计算机科学与技术', '计科1班'),
    ('s002', '张华', '123456', 'student', '信息工程学院', '软件工程', '软工1班'),
    ('s003', '赵强', '123456', 'student', '管理学院', '工商管理', '管本1班');

-- 插入学生组织
INSERT INTO organizations (org_name, description, leader_id)
VALUES
    ('学生会', '学校学生会，负责组织各类学生活动', 's001'),
    ('志愿者协会', '组织志愿服务活动', 's002');

-- 插入组织成员
INSERT INTO org_members (org_id, user_id, role)
VALUES
    (1, 's001', 'leader'),
    (1, 's002', 'member'),
    (2, 's002', 'leader'),
    (2, 's003', 'member');

-- 插入活动
INSERT INTO activities (title, description, start_time, end_time, location, credit, max_participants, status, creator_id, org_id)
VALUES
    ('编程马拉松', '24小时编程挑战赛', '2025-05-01 09:00:00', '2025-05-02 09:00:00', '实验楼101', 2.0, 50, 'published', 'admin01', 1),
    ('志愿服务', '社区志愿服务活动', '2025-06-10 14:00:00', '2025-06-10 18:00:00', '社区服务中心', 1.0, 30, 'published', 's002', 2);

-- 插入活动报名
INSERT INTO activity_registrations (activity_id, user_id, status)
VALUES
    (1, 's001', 'completed'),
    (1, 's002', 'attended'),
    (2, 's002', 'completed'),
    (2, 's003', 'registered');

-- 插入荣誉证书
INSERT INTO certificates (user_id, title, description, credit, image_path, status)
VALUES
    ('s001', '优秀学生干部', '在学生会表现突出，获评优秀学生干部', 1.0, '/images/cert1.jpg', 'approved'),
    ('s002', '志愿服务之星', '积极参与志愿服务，表现优异', 1.5, '/images/cert2.jpg', 'pending'),
    ('s003', '创新创业奖', '在创新创业大赛中获奖', 2.0, '/images/cert3.jpg', 'rejected');

-- 插入权限（假设s001为学生会干部，拥有部分管理权限）
INSERT INTO permissions (user_id, permission_type)
VALUES
    ('admin01', 'activity_audit'),
    ('admin01', 'cert_audit'),
    ('admin01', 'org_manage'),
    ('admin01', 'student_manage'),
    ('s001', 'activity_audit'),
    ('s001', 'org_manage');