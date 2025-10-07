 -- 创建数据库
CREATE DATABASE IF NOT EXISTS mental_health_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mental_health_system;

-- 用户表
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户登录名',
    password VARCHAR(255) NOT NULL COMMENT '用户密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    age INT NOT NULL COMMENT '年龄',
    gender ENUM('男', '女') NOT NULL COMMENT '性别',
    id_card VARCHAR(18) UNIQUE NOT NULL COMMENT '身份证号',
    id_card_photo VARCHAR(255) NOT NULL COMMENT '身份证照片路径',
    phone VARCHAR(20) NOT NULL COMMENT '手机号码',
    email VARCHAR(100) NOT NULL COMMENT '电子邮箱',
    status ENUM('active', 'inactive', 'blocked') DEFAULT 'active' COMMENT '用户状态',
    last_login TIMESTAMP NULL COMMENT '最后登录时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户信息表';

-- 管理员表
CREATE TABLE administrators (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '管理员登录名',
    password VARCHAR(255) NOT NULL COMMENT '管理员密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    role ENUM('咨询师', '辅导员') NOT NULL COMMENT '管理员角色',
    phone VARCHAR(20) NOT NULL COMMENT '手机号码',
    email VARCHAR(100) NOT NULL COMMENT '电子邮箱',
    status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '管理员状态',
    last_login TIMESTAMP NULL COMMENT '最后登录时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '管理员信息表';

-- 管理员权限表
CREATE TABLE admin_permissions (
    permission_id INT PRIMARY KEY AUTO_INCREMENT,
    admin_id INT NOT NULL COMMENT '管理员ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_description TEXT COMMENT '权限描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES administrators(admin_id)
) COMMENT '管理员权限表';

-- 问卷表
CREATE TABLE questionnaires (
    questionnaire_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL COMMENT '问卷标题',
    description TEXT COMMENT '问卷描述',
    created_by INT NOT NULL COMMENT '创建者ID',
    category VARCHAR(50) COMMENT '问卷类别',
    estimated_time INT COMMENT '预计完成时间(分钟)',
    status ENUM('draft', 'published', 'archived') DEFAULT 'draft' COMMENT '问卷状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES administrators(admin_id)
) COMMENT '心理测评问卷表';

-- 问题表
CREATE TABLE questions (
    question_id INT PRIMARY KEY AUTO_INCREMENT,
    questionnaire_id INT NOT NULL COMMENT '所属问卷ID',
    question_text TEXT NOT NULL COMMENT '问题内容',
    question_type ENUM('single_choice') DEFAULT 'single_choice' COMMENT '问题类型',
    question_order INT NOT NULL COMMENT '问题顺序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(questionnaire_id)
) COMMENT '问卷题目表';

-- 选项表
CREATE TABLE options (
    option_id INT PRIMARY KEY AUTO_INCREMENT,
    question_id INT NOT NULL COMMENT '所属问题ID',
    option_text VARCHAR(255) NOT NULL COMMENT '选项内容',
    score INT NOT NULL COMMENT '选项分数',
    option_order INT NOT NULL COMMENT '选项顺序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(question_id)
) COMMENT '题目选项表';

-- 测评记录表
CREATE TABLE evaluations (
    evaluation_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    questionnaire_id INT NOT NULL COMMENT '问卷ID',
    total_score INT NOT NULL COMMENT '总分',
    evaluation_result TEXT COMMENT '评估结果',
    completion_time INT COMMENT '完成用时(秒)',
    status ENUM('in_progress', 'completed', 'abandoned') DEFAULT 'in_progress' COMMENT '测评状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL COMMENT '完成时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(questionnaire_id)
) COMMENT '测评记录表';

-- 答题详情表
CREATE TABLE evaluation_answers (
    answer_id INT PRIMARY KEY AUTO_INCREMENT,
    evaluation_id INT NOT NULL COMMENT '测评ID',
    question_id INT NOT NULL COMMENT '问题ID',
    selected_option_id INT NOT NULL COMMENT '选择的选项ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (evaluation_id) REFERENCES evaluations(evaluation_id),
    FOREIGN KEY (question_id) REFERENCES questions(question_id),
    FOREIGN KEY (selected_option_id) REFERENCES options(option_id)
) COMMENT '答题详情表';

-- 咨询消息表
CREATE TABLE messages (
    message_id INT PRIMARY KEY AUTO_INCREMENT,
    sender_type ENUM('user', 'admin') NOT NULL COMMENT '发送者类型',
    sender_id INT NOT NULL COMMENT '发送者ID',
    receiver_type ENUM('user', 'admin') NOT NULL COMMENT '接收者类型',
    receiver_id INT NOT NULL COMMENT '接收者ID',
    message_content TEXT NOT NULL COMMENT '消息内容',
    message_type ENUM('text', 'image', 'file') DEFAULT 'text' COMMENT '消息类型',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) COMMENT '咨询消息表';

-- 在线聊天会话表
CREATE TABLE chat_sessions (
    session_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    admin_id INT NOT NULL COMMENT '管理员ID',
    status ENUM('waiting', 'active', 'closed') DEFAULT 'waiting' COMMENT '会话状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    started_at TIMESTAMP NULL COMMENT '开始时间',
    closed_at TIMESTAMP NULL COMMENT '结束时间',
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_id) REFERENCES administrators(admin_id)
) COMMENT '在线聊天会话表';

-- 聊天消息表
CREATE TABLE chat_messages (
    message_id INT PRIMARY KEY AUTO_INCREMENT,
    session_id INT NOT NULL COMMENT '会话ID',
    sender_type ENUM('user', 'admin') NOT NULL COMMENT '发送者类型',
    sender_id INT NOT NULL COMMENT '发送者ID',
    message_content TEXT NOT NULL COMMENT '消息内容',
    message_type ENUM('text', 'image', 'file') DEFAULT 'text' COMMENT '消息类型',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES chat_sessions(session_id)
) COMMENT '聊天消息表';

-- 创建索引
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_admin_username ON administrators(username);
CREATE INDEX idx_questionnaire_status ON questionnaires(status);
CREATE INDEX idx_evaluation_user ON evaluations(user_id);
CREATE INDEX idx_chat_session_status ON chat_sessions(status);
CREATE INDEX idx_messages_receiver ON messages(receiver_type, receiver_id);

-- 插入用户数据
 INSERT INTO users (username, password, real_name, age, gender, id_card, id_card_photo, phone, email) VALUES
                                                                                                          ('user1', '123456', '张三', 20, '男', '110101200301011234', '/photos/id_card1.jpg', '13800138001', 'zhangsan@email.com'),
                                                                                                          ('user2', '123456', '李四', 22, '女', '110101200101011235', '/photos/id_card2.jpg', '13800138002', 'lisi@email.com'),
                                                                                                          ('user3', '123456', '王五', 19, '男', '110101200401011236', '/photos/id_card3.jpg', '13800138003', 'wangwu@email.com');

-- 插入管理员数据
 INSERT INTO administrators (username, password, real_name, role, phone, email) VALUES
                                                                                    ('admin1', '123456', '李咨询', '咨询师', '13900139001', 'lizixun@email.com'),
                                                                                    ('admin2', '123456', '王辅导', '辅导员', '13900139002', 'wangfudao@email.com'),
                                                                                    ('admin3', '123456', '张咨询', '咨询师', '13900139003', 'zhangzixun@email.com');

-- 插入管理员权限数据
 INSERT INTO admin_permissions (admin_id, permission_name, permission_description) VALUES
                                                                                       (1, '问卷管理', '创建和管理心理测评问卷'),
                                                                                       (1, '咨询管理', '处理用户咨询请求'),
                                                                                       (2, '学生管理', '管理学生信息和记录'),
                                                                                       (3, '问卷管理', '创建和管理心理测评问卷');

-- 插入问卷数据
 INSERT INTO questionnaires (title, description, created_by, category, estimated_time, status) VALUES
                                                                                                   ('大学生心理健康测评', '评估大学生的整体心理健康状况', 1, '心理健康', 30, 'published'),
                                                                                                   ('压力评估问卷', '评估当前的压力水平和应对能力', 1, '压力管理', 20, 'published'),
                                                                                                   ('学习适应性测评', '评估学生的学习适应情况', 2, '学习适应', 25, 'published');

-- 插入问题数据 - 大学生心理健康测评
 INSERT INTO questions (questionnaire_id, question_text, question_type, question_order) VALUES
                                                                                            (1, '您最近的睡眠质量如何？', 'single_choice', 1),
                                                                                            (1, '您对目前的学习状态满意吗？', 'single_choice', 2),
                                                                                            (1, '您是否经常感到焦虑？', 'single_choice', 3);

-- 插入问题数据 - 压力评估问卷
 INSERT INTO questions (questionnaire_id, question_text, question_type, question_order) VALUES
                                                                                            (2, '您最近是否经常感到压力很大？', 'single_choice', 1),
                                                                                            (2, '您是否有效地管理了自己的时间？', 'single_choice', 2),
                                                                                            (2, '您是否有适当的压力释放方式？', 'single_choice', 3);

-- 插入选项数据 - 大学生心理健康测评
 INSERT INTO options (question_id, option_text, score, option_order) VALUES
                                                                         (1, '很好', 5, 1),
                                                                         (1, '一般', 3, 2),
                                                                         (1, '较差', 1, 3),
                                                                         (2, '非常满意', 5, 1),
                                                                         (2, '基本满意', 3, 2),
                                                                         (2, '不太满意', 1, 3),
                                                                         (3, '从不', 5, 1),
                                                                         (3, '偶尔', 3, 2),
                                                                         (3, '经常', 1, 3);

-- 插入选项数据 - 压力评估问卷
 INSERT INTO options (question_id, option_text, score, option_order) VALUES
                                                                         (4, '从不', 5, 1),
                                                                         (4, '有时', 3, 2),
                                                                         (4, '经常', 1, 3),
                                                                         (5, '总是', 5, 1),
                                                                         (5, '偶尔', 3, 2),
                                                                         (5, '很少', 1, 3),
                                                                         (6, '有多种方式', 5, 1),
                                                                         (6, '有一些方式', 3, 2),
                                                                         (6, '没有特别的方式', 1, 3);

-- 插入测评记录数据
 INSERT INTO evaluations (user_id, questionnaire_id, total_score, evaluation_result, completion_time, status) VALUES
                                                                                                                  (1, 1, 12, '心理状态良好，建议继续保持', 1200, 'completed'),
                                                                                                                  (2, 1, 8, '存在一定的心理压力，建议适当放松', 900, 'completed'),
                                                                                                                  (3, 2, 10, '压力管理能力尚可，建议学习更多减压方法', 1100, 'completed');

-- 插入答题详情数据
 INSERT INTO evaluation_answers (evaluation_id, question_id, selected_option_id) VALUES
                                                                                     (1, 1, 1),
                                                                                     (1, 2, 4),
                                                                                     (1, 3, 7),
                                                                                     (2, 1, 2),
                                                                                     (2, 2, 5),
                                                                                     (2, 3, 8),
                                                                                     (3, 4, 10),
                                                                                     (3, 5, 13),
                                                                                     (3, 6, 16);

-- 插入聊天会话数据
 INSERT INTO chat_sessions (user_id, admin_id, status, started_at) VALUES
                                                                       (1, 1, 'active', CURRENT_TIMESTAMP),
                                                                       (2, 2, 'active', CURRENT_TIMESTAMP);

-- 插入聊天消息数据
 INSERT INTO chat_messages (session_id, sender_type, sender_id, message_content) VALUES
                                                                                     (1, 'user', 1, '您好，我最近感觉压力很大，想咨询一下。'),
                                                                                     (1, 'admin', 1, '你好，我是心理咨询师李咨询，很高兴为你服务。能具体说说你的困扰吗？'),
                                                                                     (2, 'user', 2, '老师好，我想咨询一下学习方面的问题。'),
                                                                                     (2, 'admin', 2, '你好，我是辅导员王辅导，请说说你的具体情况。');

-- 插入离线消息数据
 INSERT INTO messages (sender_type, sender_id, receiver_type, receiver_id, message_content) VALUES
                                                                                                ('user', 3, 'admin', 1, '想预约下周的心理咨询，请问什么时候方便？'),
                                                                                                ('admin', 1, 'user', 3, '下周二下午2点可以，你看如何？'),
                                                                                                ('user', 2, 'admin', 2, '关于最近的心理测评，我有一些问题想请教。'),
                                                                                                ('admin', 2, 'user', 2, '好的，你可以详细说说你的问题。');