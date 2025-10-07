#创建宿舍管理数据库
create database dorm_management;


#使用宿舍管理数据库
use dorm_management;

#创建用户信息表
CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL,
                                     password VARCHAR(50) NOT NULL
);



#创建宿舍楼信息表
CREATE TABLE IF NOT EXISTS dormitory (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         name VARCHAR(255) NOT NULL,
                                         location VARCHAR(255),
                                         total_rooms INT,
                                         available_rooms INT
);


#创建宿舍信息表
CREATE TABLE IF NOT EXISTS room (
                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                    dormitory_id INT,
                                    room_number VARCHAR(255) UNIQUE NOT NULL,
                                    capacity INT,
                                    occupied INT,
                                    FOREIGN KEY (dormitory_id) REFERENCES dormitory(id)
);

#管理员信息表
CREATE TABLE IF NOT EXISTS admin (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(255) NOT NULL,
                                     contact VARCHAR(255) NOT NULL,
                                     dormitory_id INT NOT NULL UNIQUE,
                                     FOREIGN KEY (dormitory_id) REFERENCES dormitory(id)
);


#创建学生信息表
CREATE TABLE IF NOT EXISTS student (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
                                       student_id VARCHAR(255) UNIQUE NOT NULL,
                                       gender VARCHAR(50),
                                       age INT,
                                       contact VARCHAR(255)
);


#创建学生住宿信息表
CREATE TABLE IF NOT EXISTS student_room (
                                            student_id INT,
                                            room_id INT,
                                            PRIMARY KEY (student_id, room_id),
                                            FOREIGN KEY (student_id) REFERENCES student(id)
);
#创建学生缺勤信息表
CREATE TABLE IF NOT EXISTS absence_records (
                                               id INT AUTO_INCREMENT PRIMARY KEY,
                                               student_id INT,
                                               absence_date DATE,
                                               CONSTRAINT fk_student_id FOREIGN KEY (student_id) REFERENCES student(id)
);
