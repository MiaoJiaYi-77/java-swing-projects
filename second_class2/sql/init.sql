-- 创建数据库
CREATE DATABASE IF NOT EXISTS second_classroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE second_classroom;

-- 院系专业表
CREATE TABLE IF NOT EXISTS department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '院系名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 专业表
CREATE TABLE IF NOT EXISTS major (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '专业名称',
    department_id INT NOT NULL COMMENT '所属院系ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id)
);

-- 班级表
CREATE TABLE IF NOT EXISTS class (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major_id INT NOT NULL COMMENT '所属专业ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (major_id) REFERENCES major(id)
);

-- 用户角色表
CREATE TABLE IF NOT EXISTS role (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL COMMENT '角色名称',
    description VARCHAR(100) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 初始化角色数据
INSERT INTO role (name, description) VALUES 
('admin', '系统管理员'),
('teacher', '教师'),
('student', '学生'),
('organization_admin', '学生组织管理员');

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/学号/工号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(20) NOT NULL COMMENT '真实姓名',
    role_id INT NOT NULL COMMENT '角色ID',
    class_id INT COMMENT '班级ID，仅学生有',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES role(id),
    FOREIGN KEY (class_id) REFERENCES class(id)
);

-- 学生组织表
CREATE TABLE IF NOT EXISTS organization (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '组织名称',
    description TEXT COMMENT '组织描述',
    logo VARCHAR(255) COMMENT '组织logo路径',
    admin_id INT COMMENT '组织管理员ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES user(id)
);

-- 组织成员表
CREATE TABLE IF NOT EXISTS organization_member (
    id INT PRIMARY KEY AUTO_INCREMENT,
    organization_id INT NOT NULL COMMENT '组织ID',
    user_id INT NOT NULL COMMENT '用户ID',
    position VARCHAR(50) COMMENT '职位',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id) REFERENCES organization(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 活动类型表
CREATE TABLE IF NOT EXISTS activity_type (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '类型名称',
    credit DECIMAL(5,2) DEFAULT 0 COMMENT '默认学时',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 初始化活动类型数据
INSERT INTO activity_type (name, credit) VALUES 
('学术讲座', 2),
('志愿服务', 3),
('文体活动', 1.5),
('社会实践', 4),
('创新创业', 3),
('技能培训', 2);

-- 活动表
CREATE TABLE IF NOT EXISTS activity (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    description TEXT COMMENT '活动描述',
    location VARCHAR(100) COMMENT '活动地点',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    registration_deadline DATETIME COMMENT '报名截止时间',
    max_participants INT COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    type_id INT NOT NULL COMMENT '活动类型ID',
    credit DECIMAL(5,2) DEFAULT 0 COMMENT '活动学时',
    organization_id INT COMMENT '组织ID，如果是组织举办',
    creator_id INT NOT NULL COMMENT '创建者ID',
    reviewer_id INT COMMENT '审核者ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (type_id) REFERENCES activity_type(id),
    FOREIGN KEY (organization_id) REFERENCES organization(id),
    FOREIGN KEY (creator_id) REFERENCES user(id),
    FOREIGN KEY (reviewer_id) REFERENCES user(id)
);

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registration (
    id INT PRIMARY KEY AUTO_INCREMENT,
    activity_id INT NOT NULL COMMENT '活动ID',
    user_id INT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-已报名，1-已签到，2-已完成',
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    checkin_time DATETIME COMMENT '签到时间',
    FOREIGN KEY (activity_id) REFERENCES activity(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 荣誉证书表
CREATE TABLE IF NOT EXISTS honor_certificate (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    title VARCHAR(100) NOT NULL COMMENT '证书标题',
    description TEXT COMMENT '证书描述',
    issue_date DATE COMMENT '颁发日期',
    image_path VARCHAR(255) COMMENT '证书图片路径',
    credit DECIMAL(5,2) DEFAULT 0 COMMENT '申请学时',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    reviewer_id INT COMMENT '审核者ID',
    review_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (reviewer_id) REFERENCES user(id)
);

-- 权限表
CREATE TABLE IF NOT EXISTS permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '权限名称',
    description VARCHAR(100) COMMENT '权限描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 初始化权限数据
INSERT INTO permission (name, description) VALUES 
('activity_manage', '活动管理权限'),
('organization_manage', '学生组织管理权限'),
('transcript_manage', '成绩单管理权限'),
('student_manage', '学生信息管理权限'),
('department_manage', '院系专业管理权限'),
('permission_manage', '权限管理权限'),
('statistics_manage', '数据统计权限'),
('honor_review', '荣誉证书审核权限');

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_id INT NOT NULL COMMENT '角色ID',
    permission_id INT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES role(id),
    FOREIGN KEY (permission_id) REFERENCES permission(id)
);

-- 初始化角色权限关联
INSERT INTO role_permission (role_id, permission_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), -- 管理员拥有所有权限
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 7), (2, 8), -- 教师拥有除权限管理外的所有权限
(4, 1), (4, 8); -- 学生组织管理员拥有活动管理和荣誉证书审核权限

-- 创建管理员账户
INSERT INTO department (name) VALUES ('系统管理');
INSERT INTO major (name, department_id) VALUES ('系统管理', 1);
INSERT INTO class (name, major_id) VALUES ('系统管理', 1);
INSERT INTO user (username, password, real_name, role_id, class_id) VALUES ('admin', 'admin123', '系统管理员', 1, 1); 