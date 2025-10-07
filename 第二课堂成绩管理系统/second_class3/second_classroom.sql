-- 删除已存在的数据库
DROP DATABASE IF EXISTS second_classroom;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS second_classroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE second_classroom;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    user_type ENUM('学生', '教师') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 学生信息表
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    name VARCHAR(50) NOT NULL,
    college VARCHAR(50) NOT NULL,
    major VARCHAR(50) NOT NULL,
    class_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (username) REFERENCES users(username)
);

-- 活动表
CREATE TABLE IF NOT EXISTS activities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    time VARCHAR(50),
    location VARCHAR(100),
    status ENUM('待审核', '已审核', '已拒绝') NOT NULL,
    creator VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator) REFERENCES users(username)
);

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    activity_id INT NOT NULL,
    student_username VARCHAR(50) NOT NULL,
    status ENUM('已报名', '已签到') NOT NULL,
    register_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (activity_id) REFERENCES activities(id),
    FOREIGN KEY (student_username) REFERENCES users(username)
);

-- 学生组织表
CREATE TABLE IF NOT EXISTS organizations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    establish_time DATE NOT NULL,
    leader VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 组织成员表
CREATE TABLE IF NOT EXISTS organization_members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    org_id INT NOT NULL,
    username VARCHAR(50) NOT NULL,
    role ENUM('成员', '管理员') NOT NULL,
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (org_id) REFERENCES organizations(id),
    FOREIGN KEY (username) REFERENCES users(username)
);

-- 学分申请表
CREATE TABLE IF NOT EXISTS credit_applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    certificate_name VARCHAR(100) NOT NULL,
    award_level ENUM('校级', '市级', '省级', '国家级') NOT NULL,
    award_time DATE NOT NULL,
    status ENUM('待审核', '已通过', '已拒绝') NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_username) REFERENCES users(username)
);

-- 活动学时统计表
CREATE TABLE IF NOT EXISTS activity_credits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    activity_id INT NOT NULL,
    credit_hours DECIMAL(5,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES users(username),
    FOREIGN KEY (activity_id) REFERENCES activities(id)
);

-- 权限表
CREATE TABLE IF NOT EXISTS permissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    org_id INT NOT NULL,
    permission_type ENUM('活动审核', '成员管理', '信息导出') NOT NULL,
    granted_by VARCHAR(50) NOT NULL,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES users(username),
    FOREIGN KEY (org_id) REFERENCES organizations(id),
    FOREIGN KEY (granted_by) REFERENCES users(username)
);

-- 插入测试数据
INSERT INTO users (username, password, user_type) VALUES
('admin', '123456', '教师'),
('student1', '123456', '学生'),
('student2', '123456', '学生');

INSERT INTO students (student_id, username, name, college, major, class_name) VALUES
('2024001', 'student1', '张三', '计算机学院', '软件工程', '软件2401'),
('2024002', 'student2', '李四', '计算机学院', '计算机科学', '计科2401');

-- 插入更多用户数据
INSERT INTO users (username, password, user_type) VALUES
('teacher1', 'teacher123', '教师'),
('teacher2', 'teacher123', '教师'),
('student3', 'student123', '学生'),
('student4', 'student123', '学生'),
('student5', 'student123', '学生');

-- 插入更多学生信息
INSERT INTO students (student_id, username, name, college, major, class_name) VALUES
('2024003', 'student3', '王五', '信息学院', '通信工程', '通信2401'),
('2024004', 'student4', '赵六', '经管学院', '工商管理', '工管2401'),
('2024005', 'student5', '孙七', '艺术学院', '数字媒体', '媒体2401');

-- 插入活动数据
INSERT INTO activities (name, time, location, status, creator) VALUES
('程序设计大赛', '2025-04-15 14:00', '计算机楼102', '已审核', 'teacher1'),
('创新创业讲座', '2025-04-20 15:30', '图书馆报告厅', '已审核', 'teacher2'),
('社团招新活动', '2025-04-25 10:00', '学生活动中心', '待审核', 'student1'),
('志愿者服务日', '2025-05-01 09:00', '校园广场', '已审核', 'teacher1'),
('文化艺术节', '2025-05-10 14:00', '大礼堂', '待审核', 'student2');

-- 插入活动报名数据
INSERT INTO activity_registrations (activity_id, student_username, status) VALUES
(1, 'student1', '已报名'),
(1, 'student2', '已签到'),
(2, 'student1', '已签到'),
(2, 'student3', '已报名'),
(3, 'student4', '已报名'),
(4, 'student5', '已报名');

-- 插入学生组织数据
INSERT INTO organizations (name, establish_time, leader, description) VALUES
('计算机协会', '2023-09-01', 'student1', '致力于推广计算机知识和技术交流'),
('创新创业协会', '2023-09-15', 'student2', '培养学生创新精神和创业能力'),
('志愿者协会', '2023-10-01', 'student3', '组织各类志愿服务活动'),
('文学社', '2023-10-15', 'student4', '交流文学创作和阅读心得'),
('摄影协会', '2023-11-01', 'student5', '培养摄影爱好者，记录校园生活');

-- 插入组织成员数据
INSERT INTO organization_members (org_id, username, role) VALUES
(1, 'student1', '管理员'),
(1, 'student2', '成员'),
(2, 'student2', '管理员'),
(2, 'student3', '成员'),
(3, 'student3', '管理员'),
(3, 'student4', '成员'),
(4, 'student4', '管理员'),
(4, 'student5', '成员'),
(5, 'student5', '管理员'),
(5, 'student1', '成员');

-- 插入学分申请数据
INSERT INTO credit_applications (student_username, certificate_name, award_level, award_time, status) VALUES
('student1', '程序设计大赛一等奖', '校级', '2024-03-15', '待审核'),
('student2', '创新创业大赛二等奖', '市级', '2024-03-20', '已通过'),
('student3', '志愿者服务证书', '校级', '2024-03-25', '待审核'),
('student4', '演讲比赛三等奖', '校级', '2024-03-30', '已通过'),
('student5', '摄影比赛优秀奖', '省级', '2024-04-01', '待审核');

-- 插入活动学时数据
INSERT INTO activity_credits (username, activity_id, credit_hours) VALUES
('student1', 1, 2.0),
('student2', 1, 2.0),
('student1', 2, 1.5),
('student3', 2, 1.5),
('student4', 3, 1.0),
('student5', 4, 2.5);

-- 插入权限数据
INSERT INTO permissions (username, org_id, permission_type, granted_by) VALUES
('student1', 1, '活动审核', 'teacher1'),
('student2', 2, '成员管理', 'teacher1'),
('student3', 3, '信息导出', 'teacher2'),
('student4', 4, '活动审核', 'teacher2'),
('student5', 5, '成员管理', 'teacher1'); 