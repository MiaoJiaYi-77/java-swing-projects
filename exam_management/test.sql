#建立test数据库
create database test;

#使用test数据库
use test;

#建立用户信息表
create table users
(
    id       int auto_increment
        primary key,
    username varchar(50)           not null,
    password varchar(50)           not null,
    role     enum ('学生', '教师') not null,
    constraint username
        unique (username)
);

#建立存储题目的表
create table questions
(
    id             int auto_increment
        primary key,
    question_text  text        not null,
    correct_answer varchar(50) null,
    option_a       varchar(50) not null,
    option_b       varchar(50) not null,
    option_c       varchar(50) not null,
    option_d       varchar(50) not null
);

#建立存储结果的表
create table results
(
    id      int auto_increment
        primary key,
    user_id int null,
    score   int null,
    constraint results_ibfk_1
        foreign key (user_id) references users (id)
);

create index user_id
    on results (user_id);



#导入问题
INSERT INTO questions (question_text, correct_answer, option_a, option_b, option_c, option_d) VALUES
                                                                                                  ('1 + 1 = ?', '2', '1', '2', '3', '4'),
                                                                                                  ('2 + 2 = ?', '4', '3', '4', '5', '6'),
                                                                                                  ('3 + 1 = ?', '4', '3', '4', '5', '6'),
                                                                                                  ('4 + 2 = ?', '6', '5', '6', '7', '8'),
                                                                                                  ('5 + 3 = ?', '8', '7', '8', '9', '10'),
                                                                                                  ('6 + 2 = ?', '8', '7', '8', '9', '10'),
                                                                                                  ('7 + 3 = ?', '10', '9', '10', '11', '12'),
                                                                                                  ('8 + 2 = ?', '10', '9', '10', '11', '12'),
                                                                                                  ('9 + 4 = ?', '13', '12', '13', '14', '15'),
                                                                                                  ('10 + 5 = ?', '15', '14', '15', '16', '17'),
                                                                                                  ('11 + 3 = ?', '14', '13', '14', '15', '16'),
                                                                                                  ('12 + 6 = ?', '18', '17', '18', '19', '20'),
                                                                                                  ('13 + 2 = ?', '15', '14', '15', '16', '17'),
                                                                                                  ('14 + 4 = ?', '18', '17', '18', '19', '20'),
                                                                                                  ('15 + 5 = ?', '20', '19', '20', '21', '22'),
                                                                                                  ('16 + 3 = ?', '19', '18', '19', '20', '21'),
                                                                                                  ('17 + 1 = ?', '18', '17', '18', '19', '20'),
                                                                                                  ('18 + 7 = ?', '25', '24', '25', '26', '27'),
                                                                                                  ('19 + 3 = ?', '22', '21', '22', '23', '24'),
                                                                                                  ('20 + 4 = ?', '24', '23', '24', '25', '26');
