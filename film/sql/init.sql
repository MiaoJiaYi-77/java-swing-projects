CREATE DATABASE IF NOT EXISTS film_ticket_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE film_ticket_system;

-- 1. 用户表
CREATE TABLE user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role ENUM('user', 'vip', 'admin', 'cinema_admin') DEFAULT 'user',
    is_vip BOOLEAN DEFAULT FALSE,
    vip_expire_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO user (username, password, nickname, phone, email, role, is_vip)
VALUES
('alice', '123456', 'Alice', '13800000001', 'alice@example.com', 'user', FALSE),
('bob', '123456', 'Bob', '13800000002', 'bob@example.com', 'vip', TRUE),
('admin', 'admin123', 'SuperAdmin', '13800000003', 'admin@example.com', 'admin', FALSE),
('cinema_mgr', 'mgr123', 'CinemaMgr', '13800000004', 'mgr@example.com', 'cinema_admin', FALSE);

-- 2. 管理员表
CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    name VARCHAR(50),
    phone VARCHAR(20),
    role ENUM('super_admin', 'cinema_admin') DEFAULT 'cinema_admin',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO admin (username, password, name, phone, role)
VALUES
('admin', '123456', '超级管理员', '13800000003', 'super_admin'),
('cinema_mgr', '123456', '影院管理员', '13800000004', 'cinema_admin');

-- 3. 影院表
CREATE TABLE cinema (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200),
    admin_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES admin(id)
);

INSERT INTO cinema (name, address, admin_id)
VALUES
('星美国际影城', '北京市朝阳区建国路88号', 2),
('万达影城', '上海市浦东新区世纪大道100号', 2);

-- 4. 影厅表
CREATE TABLE hall (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    cinema_id INT NOT NULL,
    seat_map TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cinema_id) REFERENCES cinema(id)
);

INSERT INTO hall (name, cinema_id, seat_map)
VALUES
('1号厅', 1, 'A1,A2,A3,B1,B2,B3'),
('2号厅', 1, 'A1,A2,A3,B1,B2,B3'),
('1号厅', 2, 'A1,A2,A3,B1,B2,B3');

-- 5. 影片表
CREATE TABLE movie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50),
    description TEXT,
    duration INT,
    director VARCHAR(50),
    actors VARCHAR(200),
    release_date DATE,
    is_advance BOOLEAN DEFAULT FALSE,
    poster_url VARCHAR(200),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO movie (name, type, description, duration, director, actors, release_date, is_advance)
VALUES
('复仇者联盟', '动作', '超级英雄集结对抗外星入侵。', 143, '乔斯·韦登', '小罗伯特·唐尼, 克里斯·埃文斯', '2012-05-04', FALSE),
('建国大业', '历史', '讲述新中国成立的故事。', 138, '黄建新', '唐国强, 张国立', '2009-09-16', FALSE),
('星际穿越', '科幻', '人类寻找新家园的故事。', 169, '克里斯托弗·诺兰', '马修·麦康纳, 安妮·海瑟薇', '2014-11-07', TRUE);

-- 6. 排片表
CREATE TABLE schedule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT NOT NULL,
    hall_id INT NOT NULL,
    start_time DATETIME,
    end_time DATETIME,
    price DECIMAL(8,2),
    is_advance BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movie(id),
    FOREIGN KEY (hall_id) REFERENCES hall(id)
);

INSERT INTO schedule (movie_id, hall_id, start_time, end_time, price, is_advance)
VALUES
(1, 1, '2024-06-01 19:00:00', '2024-06-01 21:23:00', 60.00, FALSE),
(2, 2, '2024-06-01 20:00:00', '2024-06-01 22:18:00', 50.00, FALSE),
(3, 3, '2024-06-02 18:00:00', '2024-06-02 20:49:00', 80.00, TRUE);

-- 7. 订单表
CREATE TABLE `order` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(8,2),
    status ENUM('已支付', '未支付', '已取消') DEFAULT '未支付',
    pay_time DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

INSERT INTO `order` (user_id, total_amount, status, pay_time)
VALUES
(1, 60.00, '已支付', '2024-05-30 10:00:00'),
(2, 80.00, '已支付', '2024-05-30 11:00:00');

-- 8. 影票表
CREATE TABLE ticket (
    id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id INT NOT NULL,
    user_id INT NOT NULL,
    seat_no VARCHAR(10),
    price DECIMAL(8,2),
    status ENUM('已支付', '已退票', '已取消') DEFAULT '已支付',
    order_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id) REFERENCES schedule(id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (order_id) REFERENCES `order`(id)
);

INSERT INTO ticket (schedule_id, user_id, seat_no, price, status, order_id)
VALUES
(1, 1, 'A1', 60.00, '已支付', 1),
(3, 2, 'B2', 80.00, '已支付', 2);

-- 9. 评论表
CREATE TABLE comment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    content TEXT,
    parent_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (movie_id) REFERENCES movie(id)
);

INSERT INTO comment (user_id, movie_id, content)
VALUES
(1, 1, '超级好看！'),
(2, 3, '剧情很烧脑，值得一看。');

-- 10. 收藏表
CREATE TABLE favorite (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (movie_id) REFERENCES movie(id)
);

INSERT INTO favorite (user_id, movie_id)
VALUES
(1, 1),
(2, 3);

-- 11. 账单表
CREATE TABLE bill (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    amount DECIMAL(8,2),
    type ENUM('购票', '退票'),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES `order`(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

INSERT INTO bill (order_id, user_id, amount, type)
VALUES
(1, 1, 60.00, '购票'),
(2, 2, 80.00, '购票'); 