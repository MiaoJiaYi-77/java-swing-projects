create database school_dormitory;

use school_dormitory;


CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(255) NOT NULL,
                                     password VARCHAR(255) NOT NULL
);



CREATE TABLE IF NOT EXISTS dormitory (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         name VARCHAR(255) NOT NULL,
                                         location VARCHAR(255),
                                         rooms INT
);
CREATE TABLE IF NOT EXISTS room (
                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                    dormitory_id INT,
                                    room_number VARCHAR(255) UNIQUE NOT NULL,
                                    capacity INT,
                                    FOREIGN KEY (dormitory_id) REFERENCES dormitory(id)
);


CREATE TABLE IF NOT EXISTS admin (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(255) NOT NULL,
                                     phone VARCHAR(255) NOT NULL,
                                     dormitory_id INT NOT NULL UNIQUE,
                                     FOREIGN KEY (dormitory_id) REFERENCES dormitory(id)
);



CREATE TABLE IF NOT EXISTS student (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
                                       student_id VARCHAR(255) UNIQUE NOT NULL,
                                       gender VARCHAR(50),
                                       age INT,
                                       phone VARCHAR(255)
);



CREATE TABLE IF NOT EXISTS student_room (
                                            student_id INT,
                                            room_id INT,
                                            PRIMARY KEY (student_id, room_id),
                                            FOREIGN KEY (student_id) REFERENCES student(id)
);

CREATE TABLE IF NOT EXISTS student_absence (
                                               id INT AUTO_INCREMENT PRIMARY KEY,
                                               student_id INT,
                                               absence_date DATE,
                                               CONSTRAINT fk_student_id FOREIGN KEY (student_id) REFERENCES student(id)
);
