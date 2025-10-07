create database school;

use school;

create table absent
(
    Sno     varchar(255) not null
        primary key,
    Sname   varchar(255) null,
    Dno     varchar(255) null,
    Atime   date         null,
    Areason varchar(255) null
)
    charset = utf8mb3
    row_format = DYNAMIC;


create table building
(
    bname    varchar(255) null,
    floors   varchar(255) null,
    manager  varchar(255) null,
    capacity varchar(255) null
)
    charset = utf8mb3
    row_format = DYNAMIC;


create table dorm
(
    Dno    varchar(255) not null
        primary key,
    Dpo    varchar(255) null,
    Dphone varchar(255) null,
    Dcap   varchar(255) null
)
    charset = utf8mb3
    row_format = DYNAMIC;



create table dorm_manager
(
    manager_id int auto_increment
        primary key,
    name       varchar(255) not null,
    gender     varchar(10)  not null,
    phone      varchar(20)  not null
);



create table student
(
    Sno   varchar(255) not null
        primary key,
    Sname varchar(255) null,
    Ssex  varchar(255) null,
    Sdept varchar(255) null,
    Dno   varchar(255) null,
    Bbu   varchar(255) null
)
    charset = utf8mb3
    row_format = DYNAMIC;


create table users
(
    username varchar(255) not null
        primary key,
    password varchar(255) not null,
    name     varchar(255) not null
);


