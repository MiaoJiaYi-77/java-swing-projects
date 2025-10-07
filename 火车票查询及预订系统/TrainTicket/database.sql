create database train_ticket_system;
use train_ticket_system;
create table cities
(
    city_id   bigint auto_increment
        primary key,
    city_name varchar(50) not null,
    city_code varchar(10) not null,
    constraint city_code
        unique (city_code)
);

create table trains
(
    train_id          bigint auto_increment
        primary key,
    train_number      varchar(20)                         not null,
    departure_city_id bigint                              not null,
    arrival_city_id   bigint                              not null,
    departure_time    time                                not null,
    arrival_time      time                                not null,
    price             decimal(10, 2)                      not null,
    total_seats       int                                 not null,
    remaining_seats   int                                 not null,
    created_at        timestamp default CURRENT_TIMESTAMP null,
    updated_at        timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint train_number
        unique (train_number),
    constraint trains_ibfk_1
        foreign key (departure_city_id) references cities (city_id),
    constraint trains_ibfk_2
        foreign key (arrival_city_id) references cities (city_id)
);

create table train_schedules
(
    schedule_id     bigint auto_increment
        primary key,
    train_id        bigint                                                         not null,
    travel_date     date                                                           not null,
    remaining_seats int                                                            not null,
    status          enum ('NORMAL', 'CANCELLED', 'FULL') default 'NORMAL'          null,
    created_at      timestamp                            default CURRENT_TIMESTAMP null,
    updated_at      timestamp                            default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint unique_train_date
        unique (train_id, travel_date),
    constraint train_schedules_ibfk_1
        foreign key (train_id) references trains (train_id)
);

create table order_locks
(
    lock_id     bigint auto_increment
        primary key,
    schedule_id bigint                                                not null,
    seat_number int                                                   not null,
    status      enum ('LOCKED', 'RELEASED') default 'LOCKED'          null,
    created_at  timestamp                   default CURRENT_TIMESTAMP null,
    expires_at  timestamp                                             not null,
    constraint unique_schedule_seat
        unique (schedule_id, seat_number),
    constraint order_locks_ibfk_1
        foreign key (schedule_id) references train_schedules (schedule_id)
);

create index idx_train_schedules_travel_date
    on train_schedules (travel_date);

create index arrival_city_id
    on trains (arrival_city_id);

create index departure_city_id
    on trains (departure_city_id);

create table users
(
    user_id    bigint auto_increment
        primary key,
    username   varchar(50)                              not null,
    password   varchar(255)                             not null,
    balance    decimal(10, 2) default 0.00              null,
    points     int            default 0                 null,
    created_at timestamp      default CURRENT_TIMESTAMP null,
    updated_at timestamp      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    is_admin   tinyint(1)     default 0                 null,
    constraint username
        unique (username)
);

create table announcements
(
    announcement_id bigint auto_increment
        primary key,
    title           varchar(100)                                          not null,
    content         text                                                  not null,
    status          enum ('ACTIVE', 'INACTIVE') default 'ACTIVE'          null,
    created_by      bigint                                                not null,
    created_at      timestamp                   default CURRENT_TIMESTAMP null,
    updated_at      timestamp                   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint announcements_ibfk_1
        foreign key (created_by) references users (user_id)
);

create index created_by
    on announcements (created_by);

create index idx_announcements_status
    on announcements (status);

create table passengers
(
    passenger_id   bigint auto_increment
        primary key,
    user_id        bigint                              not null,
    name           varchar(50)                         not null,
    id_card_number varchar(18)                         not null,
    id_card_photo  varchar(255)                        null,
    created_at     timestamp default CURRENT_TIMESTAMP null,
    updated_at     timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint unique_id_card
        unique (id_card_number),
    constraint passengers_ibfk_1
        foreign key (user_id) references users (user_id)
);

create table orders
(
    order_id     bigint auto_increment
        primary key,
    user_id      bigint                                                                                    not null,
    train_id     bigint                                                                                    not null,
    schedule_id  bigint                                                                                    not null,
    passenger_id bigint                                                                                    not null,
    order_number varchar(50)                                                                               not null,
    status       enum ('PENDING', 'PAID', 'CANCELLED', 'CONFIRMED', 'COMPLETED') default 'PENDING'         null,
    amount       decimal(10, 2)                                                                            not null,
    created_at   timestamp                                                       default CURRENT_TIMESTAMP null,
    updated_at   timestamp                                                       default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    constraint order_number
        unique (order_number),
    constraint orders_ibfk_1
        foreign key (user_id) references users (user_id),
    constraint orders_ibfk_2
        foreign key (train_id) references trains (train_id),
    constraint orders_ibfk_3
        foreign key (schedule_id) references train_schedules (schedule_id),
    constraint orders_ibfk_4
        foreign key (passenger_id) references passengers (passenger_id)
);

create index idx_orders_status
    on orders (status);

create index idx_orders_train_id
    on orders (train_id);

create index idx_orders_user_id
    on orders (user_id);

create index passenger_id
    on orders (passenger_id);

create index schedule_id
    on orders (schedule_id);

create index idx_passengers_user_id
    on passengers (user_id);

create table travel_guides
(
    guide_id   bigint auto_increment
        primary key,
    title      varchar(100)                                               not null,
    content    text                                                       not null,
    category   enum ('LUGGAGE', 'PET', 'REFUND', 'SYSTEM_GUIDE', 'OTHER') not null,
    created_by bigint                                                     not null,
    created_at timestamp default CURRENT_TIMESTAMP                        null,
    updated_at timestamp default CURRENT_TIMESTAMP                        null on update CURRENT_TIMESTAMP,
    constraint travel_guides_ibfk_1
        foreign key (created_by) references users (user_id)
);

create index created_by
    on travel_guides (created_by);

create index idx_users_username
    on users (username);

-- 插入用户数据
INSERT INTO users (username, password, balance, points, is_admin) VALUES
                                                                      ('admin', '123456', 10000.00, 1000, true),
                                                                      ('zhangsan', '123456', 5000.00, 500, false),
                                                                      ('lisi', '123456', 3000.00, 300, false),
                                                                      ('wangwu', '123456', 2000.00, 200, false),
                                                                      ('zhaoliu', '123456', 1500.00, 150, false);

-- 插入乘客数据
INSERT INTO passengers (user_id, name, id_card_number) VALUES
                                                           (2, '张三', '110101199001011234'),
                                                           (2, '张小明', '110101201501011234'),
                                                           (3, '李四', '310101199203033456'),
                                                           (3, '李小红', '310101201703033456'),
                                                           (4, '王五', '440101199505055678'),
                                                           (5, '赵六', '510101199707077890');

-- 插入城市数据
INSERT INTO cities (city_name, city_code) VALUES
                                              ('北京', 'BJ'),
                                              ('上海', 'SH'),
                                              ('广州', 'GZ'),
                                              ('深圳', 'SZ'),
                                              ('成都', 'CD'),
                                              ('武汉', 'WH'),
                                              ('西安', 'XA'),
                                              ('杭州', 'HZ'),
                                              ('南京', 'NJ'),
                                              ('重庆', 'CQ');

-- 插入火车车次数据
INSERT INTO trains (train_number, departure_city_id, arrival_city_id, departure_time, arrival_time, price, total_seats, remaining_seats) VALUES
                                                                                                                                             ('G101', 1, 2, '08:00:00', '13:00:00', 553.50, 500, 500),  -- 北京-上海
                                                                                                                                             ('G102', 2, 1, '14:00:00', '19:00:00', 553.50, 500, 500),  -- 上海-北京
                                                                                                                                             ('G201', 1, 3, '09:00:00', '15:30:00', 463.00, 500, 500),  -- 北京-广州
                                                                                                                                             ('G202', 3, 1, '16:00:00', '22:30:00', 463.00, 500, 500),  -- 广州-北京
                                                                                                                                             ('D101', 2, 8, '07:30:00', '09:00:00', 73.50, 300, 300),   -- 上海-杭州
                                                                                                                                             ('D102', 8, 2, '10:00:00', '11:30:00', 73.50, 300, 300),   -- 杭州-上海
                                                                                                                                             ('K101', 5, 7, '20:00:00', '08:00:00', 223.50, 400, 400),  -- 成都-西安
                                                                                                                                             ('K102', 7, 5, '21:00:00', '09:00:00', 223.50, 400, 400),  -- 西安-成都
                                                                                                                                             ('G301', 1, 9, '10:00:00', '12:30:00', 219.50, 500, 500),  -- 北京-南京
                                                                                                                                             ('G302', 9, 1, '13:30:00', '16:00:00', 219.50, 500, 500);  -- 南京-北京

-- 插入火车运行日期数据（未来7天）
INSERT INTO train_schedules (train_id, travel_date, remaining_seats, status)
SELECT
    t.train_id,
    DATE_ADD(CURRENT_DATE, INTERVAL n DAY),
    t.total_seats,
    'NORMAL'
FROM trains t
         CROSS JOIN (
    SELECT 0 AS n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3
    UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) AS numbers;

-- 插入示例订单数据
INSERT INTO orders (user_id, train_id, schedule_id, passenger_id, order_number, status, amount) VALUES
                                                                                                    (6, 1, 1, 1, '202403150001', 'COMPLETED', 553.50),
                                                                                                    (6, 2, 8, 1, '202403150002', 'PENDING', 553.50),
                                                                                                    (3, 3, 15, 3, '202403150003', 'CONFIRMED', 463.00),
                                                                                                    (4, 5, 29, 4, '202403150004', 'CANCELLED', 73.50);

-- 插入公告数据
INSERT INTO announcements (title, content, status, created_by) VALUES
                                                                   ('系统维护通知', '系统将于本周日凌晨2:00-4:00进行例行维护，期间暂停服务。', 'ACTIVE', 1),
                                                                   ('五一假期购票通知', '五一假期车票将于4月1日开始发售，请及时关注。', 'ACTIVE', 1),
                                                                   ('关于积分兑换规则调整的通知', '自2024年4月1日起，积分兑换规则将进行调整，详情请见公告内容。', 'ACTIVE', 1);

-- 插入出行帮助文档数据
INSERT INTO travel_guides (title, content, category, created_by) VALUES
                                                                     ('行李携带规定', '乘客可免费携带20公斤以内的行李，超重需额外付费...', 'LUGGAGE', 1),
                                                                     ('宠物携带规定', '除导盲犬外，其他宠物需要托运，具体要求如下...', 'PET', 1),
                                                                     ('退票规则说明', '开车前15天以上退票免费，15天以内收取5%手续费...', 'REFUND', 1),
                                                                     ('如何使用电子客票', '电子客票使用指南：1. 购票成功后...', 'SYSTEM_GUIDE', 1),
                                                                     ('乘车流程指南', '1. 提前到达车站，2. 安检，3. 验票进站...', 'SYSTEM_GUIDE', 1);

-- 插入示例订单锁数据
INSERT INTO order_locks (schedule_id, seat_number, status, expires_at) VALUES
                                                                           (1, 1, 'LOCKED', DATE_ADD(NOW(), INTERVAL 15 MINUTE)),
                                                                           (1, 2, 'RELEASED', DATE_ADD(NOW(), INTERVAL -1 HOUR));