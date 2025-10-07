CREATE DATABASE accounts;

USE accounts;

#创建用户信息表
CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(25) NOT NULL,
                                     password VARCHAR(25) NOT NULL
);

#建立账户表
CREATE TABLE IF NOT EXISTS account (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
                                       type VARCHAR(255) NOT NULL,
                                       balance DECIMAL(10, 2) DEFAULT 0.00
);
ALTER TABLE account
    ADD CONSTRAINT chk_balance CHECK (balance >= 0);

#导入数据
INSERT INTO account (name, type, balance)
VALUES
    ('Cash', '现金', 10.00),
    ('微信', '虚拟账户', 100.00),
    ('支付宝', '虚拟账户', 1000.00),
    ('Bank Card', '银行卡', 10000.00);
#建立消费表
CREATE TABLE IF NOT EXISTS expense (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       amount DECIMAL(10, 2) NOT NULL,
                                       account_id INT NOT NULL,
                                       type VARCHAR(255) NOT NULL,
                                       expense_date DATE NOT NULL,
                                       note TEXT,
                                       FOREIGN KEY (account_id) REFERENCES account(id)
);
-- 消费表插入触发器
CREATE TRIGGER trg_expense_insert
    AFTER INSERT ON expense
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance - NEW.amount
    WHERE id = NEW.account_id;
END;

-- 消费表删除触发器
CREATE TRIGGER trg_expense_delete
    AFTER DELETE ON expense
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance + OLD.amount
    WHERE id = OLD.account_id;
END;

-- 消费表更新触发器
CREATE TRIGGER trg_expense_update
    AFTER UPDATE ON expense
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance + OLD.amount - NEW.amount
    WHERE id = NEW.account_id;
END;

#建立收入表
CREATE TABLE IF NOT EXISTS income (
                                      id INT AUTO_INCREMENT PRIMARY KEY,
                                      amount DECIMAL(10, 2) NOT NULL,
                                      account_id INT NOT NULL,
                                      source VARCHAR(255) NOT NULL,
                                      income_date DATE NOT NULL,
                                      note TEXT,
                                      FOREIGN KEY (account_id) REFERENCES account(id)
);
-- 收入表插入触发器
CREATE TRIGGER trg_income_insert
    AFTER INSERT ON income
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance + NEW.amount
    WHERE id = NEW.account_id;
END;

-- 收入表删除触发器
CREATE TRIGGER trg_income_delete
    AFTER DELETE ON income
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance - OLD.amount
    WHERE id = OLD.account_id;
END;

-- 收入表更新触发器
CREATE TRIGGER trg_income_update
    AFTER UPDATE ON income
    FOR EACH ROW
BEGIN
    UPDATE account
    SET balance = balance - OLD.amount + NEW.amount
    WHERE id = NEW.account_id;
END;

-- 创建category表
CREATE TABLE IF NOT EXISTS category (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL
);

-- 创建subcategory表
CREATE TABLE IF NOT EXISTS subcategory (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           category_id INT NOT NULL,
                                           name VARCHAR(255) NOT NULL,
                                           FOREIGN KEY (category_id) REFERENCES category(id)
);
