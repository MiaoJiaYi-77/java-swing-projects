-- 创建数据库
CREATE DATABASE IF NOT EXISTS film_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE film_db;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    user_type ENUM('NORMAL', 'VIP', 'ADMIN') NOT NULL DEFAULT 'NORMAL',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 影院表
CREATE TABLE IF NOT EXISTS cinema (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    phone VARCHAR(20),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 电影表
CREATE TABLE IF NOT EXISTS movie (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    duration INT COMMENT '时长(分钟)',
    type VARCHAR(50) COMMENT '电影类型',
    price DECIMAL(10,2) NOT NULL,
    vip_price DECIMAL(10,2) NOT NULL,
    release_date DATE,
    is_preview BOOLEAN DEFAULT FALSE COMMENT '是否提前上映',
    favorite_count INT DEFAULT 0 COMMENT '收藏数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 影厅表
CREATE TABLE IF NOT EXISTS hall (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    capacity INT NOT NULL COMMENT '座位数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 放映计划表
CREATE TABLE IF NOT EXISTS screening (
    id INT PRIMARY KEY AUTO_INCREMENT,
    movie_id INT NOT NULL,
    hall_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    vip_price DECIMAL(10,2) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movie(id),
    FOREIGN KEY (hall_id) REFERENCES hall(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    screening_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'PAID', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (screening_id) REFERENCES screening(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评论表
CREATE TABLE IF NOT EXISTS comment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    content TEXT NOT NULL,
    parent_id INT COMMENT '回复的评论ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (movie_id) REFERENCES movie(id),
    FOREIGN KEY (parent_id) REFERENCES comment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (movie_id) REFERENCES movie(id),
    UNIQUE KEY unique_favorite (user_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入管理员账号
INSERT INTO user (username, password, nickname, user_type) 
VALUES ('admin', 'admin123', '系统管理员', 'ADMIN');

-- 插入测试数据
-- 影院数据
INSERT INTO cinema (name, address, phone) 
VALUES 
('万达影城', '北京市朝阳区建国路93号万达广场', '010-12345678'),
('星美国际影城', '上海市浦东新区张杨路501号', '021-87654321');

-- 电影数据
INSERT INTO movie (title, description, duration, type, price, vip_price, release_date) 
VALUES 
('复仇者联盟', '漫威超级英雄电影', 180, '科幻', 50.00, 40.00, '2023-01-01'),
('建国大业', '历史题材电影', 150, '历史', 45.00, 36.00, '2023-02-01');

-- 影厅数据
INSERT INTO hall (name, capacity) 
VALUES 
('1号厅', 100),
('2号厅', 80);
-- 插入测试用户数据
INSERT INTO user (username, password, nickname, phone, user_type) VALUES
                                                                      ('user1', '123456', '张三', '13800138001', 'NORMAL'),
                                                                      ('user2', '123456', '李四', '13800138002', 'VIP'),
                                                                      ('user3', '123456', '王五', '13800138003', 'NORMAL');

-- 插入测试影厅数据
INSERT INTO hall (name, capacity) VALUES
                                      ('3号厅', 120),
                                      ('4号厅', 80),
                                      ('5号IMAX厅', 60);

-- 插入测试电影数据
INSERT INTO movie (title, description, duration, type, price, vip_price, release_date) VALUES
                                                                                           ('流浪地球2', '科幻巨制，讲述人类为拯救地球而奋斗的故事', 173, '科幻', 60.00, 48.00, '2023-01-22'),
                                                                                           ('满江红', '悬疑剧情片，讲述宋朝时期的一段历史故事', 146, '历史', 50.00, 40.00, '2023-01-22'),
                                                                                           ('熊出没·伴我熊芯', '合家欢动画电影', 110, '动画', 45.00, 36.00, '2023-01-22'),
                                                                                           ('无名', '谍战片，讲述隐姓埋名的革命者的故事', 128, '动作', 50.00, 40.00, '2023-01-28'),
                                                                                           ('深海', '动画电影，讲述深海冒险的故事', 112, '动画', 45.00, 36.00, '2023-01-22');

-- 插入测试放映计划数据
INSERT INTO screening (movie_id, hall_id, start_time, end_time, price, vip_price) VALUES
                                                                                      (3, 1, '2023-06-01 10:00:00', '2023-06-01 12:00:00', 45.00, 36.00),
                                                                                      (3, 2, '2023-06-01 13:00:00', '2023-06-01 15:00:00', 45.00, 36.00),
                                                                                      (4, 3, '2023-06-01 14:00:00', '2023-06-01 16:30:00', 50.00, 40.00),
                                                                                      (5, 1, '2023-06-01 16:00:00', '2023-06-01 18:00:00', 45.00, 36.00),
                                                                                      (4, 2, '2023-06-01 19:00:00', '2023-06-01 21:30:00', 50.00, 40.00),
                                                                                      (3, 3, '2023-06-02 10:00:00', '2023-06-02 12:00:00', 45.00, 36.00),
                                                                                      (5, 1, '2023-06-02 13:00:00', '2023-06-02 15:00:00', 45.00, 36.00),
                                                                                      (4, 2, '2023-06-02 14:00:00', '2023-06-02 16:30:00', 50.00, 40.00),
                                                                                      (3, 3, '2023-06-02 16:00:00', '2023-06-02 18:00:00', 45.00, 36.00),
                                                                                      (5, 1, '2023-06-02 19:00:00', '2023-06-02 21:00:00', 45.00, 36.00);

-- 插入测试订单数据（已支付状态）
INSERT INTO orders (user_id, screening_id, seat_number, amount, status, create_time) VALUES
                                                                                         (1, 1, 'A1', 45.00, 'PAID', '2023-06-01 09:15:23'),
                                                                                         (1, 1, 'A2', 45.00, 'PAID', '2023-06-01 09:15:23'),
                                                                                         (2, 2, 'B3', 36.00, 'PAID', '2023-06-01 10:20:45'),
                                                                                         (2, 3, 'C5', 40.00, 'PAID', '2023-06-01 11:05:12'),
                                                                                         (3, 4, 'D7', 45.00, 'PAID', '2023-06-01 14:30:55'),
                                                                                         (1, 5, 'E2', 50.00, 'PAID', '2023-06-01 16:45:33'),
                                                                                         (2, 6, 'F4', 36.00, 'PAID', '2023-06-02 09:10:22'),
                                                                                         (3, 7, 'G6', 45.00, 'PAID', '2023-06-02 11:25:41'),
                                                                                         (1, 8, 'H8', 50.00, 'PAID', '2023-06-02 12:40:18'),
                                                                                         (2, 9, 'I3', 36.00, 'PAID', '2023-06-02 14:55:37'),
                                                                                         (3, 10, 'J5', 45.00, 'PAID', '2023-06-02 17:30:29'),
                                                                                         (1, 1, 'A3', 45.00, 'PAID', '2023-06-03 09:20:15'),
                                                                                         (2, 3, 'C6', 40.00, 'PAID', '2023-06-03 11:15:42'),
                                                                                         (3, 5, 'E3', 50.00, 'PAID', '2023-06-03 16:50:33'),
                                                                                         (1, 7, 'G7', 45.00, 'PAID', '2023-06-04 11:30:41'),
                                                                                         (2, 9, 'I4', 36.00, 'PAID', '2023-06-04 15:00:37'),
                                                                                         (3, 2, 'B4', 45.00, 'PAID', '2023-06-05 10:25:45'),
                                                                                         (1, 4, 'D8', 45.00, 'PAID', '2023-06-05 14:35:55'),
                                                                                         (2, 6, 'F5', 36.00, 'PAID', '2023-06-05 09:15:22'),
                                                                                         (3, 8, 'H9', 50.00, 'PAID', '2023-06-05 12:45:18');

-- 插入一些未支付和取消的订单
INSERT INTO orders (user_id, screening_id, seat_number, amount, status, create_time) VALUES
                                                                                         (1, 10, 'J6', 45.00, 'PENDING', '2023-06-05 17:35:29'),
                                                                                         (2, 1, 'A4', 45.00, 'CANCELLED', '2023-06-06 09:25:15'),
                                                                                         (3, 3, 'C7', 40.00, 'PENDING', '2023-06-06 11:20:42');