create database bills;
use bills;
-- auto-generated definition
create table account
(
    id      int auto_increment
        primary key,
    name    varchar(255)                not null,
    type    varchar(255)                not null,
    balance decimal(10, 2) default 0.00 null,
    constraint chk_balance
        check (`balance` >= 0)
);

-- auto-generated definition
create table category
(
    id   int auto_increment
        primary key,
    name varchar(255) not null
);

-- auto-generated definition
create table expense
(
    id           int auto_increment
        primary key,
    amount       decimal(10, 2) not null,
    account_id   int            not null,
    category     varchar(100)   not null,
    expense_date date           not null,
    note         text           null,
    constraint expense_ibfk_1
        foreign key (account_id) references account (id)
);
create definer = root@localhost trigger trg_add_expense
    after insert
    on expense
    for each row
BEGIN
    UPDATE account
    SET balance = balance - NEW.amount
    WHERE id = NEW.account_id;
END;

create definer = root@localhost trigger trg_delete_expense
    after delete
    on expense
    for each row
BEGIN
    UPDATE account
    SET balance = balance + OLD.amount
    WHERE id = OLD.account_id;
END;
create definer = root@localhost trigger trg_update_expense
    after update
    on expense
    for each row
BEGIN
    UPDATE account
    SET balance = balance + OLD.amount - NEW.amount
    WHERE id = NEW.account_id;
END;
-- auto-generated definition
create table income
(
    id          int auto_increment
        primary key,
    amount      decimal(10, 2) not null,
    account_id  int            not null,
    source      varchar(255)   not null,
    income_date date           not null,
    note        text           null,
    constraint income_ibfk_1
        foreign key (account_id) references account (id)
);

create index account_id
    on income (account_id);
create definer = root@localhost trigger trg_add_income
    after insert
    on income
    for each row
BEGIN
    UPDATE account
    SET balance = balance + NEW.amount
    WHERE id = NEW.account_id;
END;

create definer = root@localhost trigger trg_delete_income
    after delete
    on income
    for each row
BEGIN
    UPDATE account
    SET balance = balance - OLD.amount
    WHERE id = OLD.account_id;
END;

create definer = root@localhost trigger trg_update_income
    after update
    on income
    for each row
BEGIN
    UPDATE account
    SET balance = balance - OLD.amount + NEW.amount
    WHERE id = NEW.account_id;
END;
-- auto-generated definition
create table subcategory
(
    id          int auto_increment
        primary key,
    category_id int          not null,
    name        varchar(255) not null,
    constraint subcategory_ibfk_1
        foreign key (category_id) references category (id)
);

create index category_id
    on subcategory (category_id);

-- auto-generated definition
create table users
(
    id       int auto_increment
        primary key,
    username varchar(255) not null,
    password varchar(255) not null
);






