# 创新学分认证系统

这是一个基于Java Swing和MySQL的创新学分认证系统，用于管理学生的创新学分申请、教师审核和管理员管理等功能。

## 系统要求

- JDK 8或更高版本
- MySQL 5.7或更高版本
- MySQL JDBC驱动程序（mysql-connector-java-8.0.xx.jar）

## 数据库配置

1. 安装MySQL数据库
2. 创建数据库和表：
   - 使用MySQL客户端或其他工具连接到MySQL服务器
   - 执行`src/sql/create_tables.sql`脚本创建数据库和表

## 配置说明

1. 修改数据库连接配置：
   - 打开`src/config/DatabaseConfig.java`
   - 修改数据库连接URL、用户名和密码

```java
public static final String URL = "jdbc:mysql://localhost:3306/innovation_credit?useSSL=false&serverTimezone=UTC";
public static final String USERNAME = "your_username";
public static final String PASSWORD = "your_password";
```

## 编译和运行

1. 编译项目：
   ```bash
   javac -d bin -cp lib/mysql-connector-java-8.0.xx.jar src/**/*.java
   ```

2. 运行系统：
   ```bash
   java -cp bin:lib/mysql-connector-java-8.0.xx.jar ui.LoginFrame
   ```

## 系统功能

### 学生功能
- 登录系统
- 查看认证标准
- 申请学分
- 修改个人信息

### 教师功能
- 登录系统
- 审核学分
- 查看学分明细
- 修改个人信息

### 管理员功能
- 教师信息管理
- 学生信息管理
- 学分统计

## 初始账号

系统默认创建以下账号：

- 管理员账号：
  - 用户名：admin
  - 密码：123456

## 注意事项

1. 首次运行前请确保：
   - MySQL服务已启动
   - 数据库和表已创建
   - 数据库连接配置正确

2. 文件上传：
   - 系统会在当前目录下创建`uploads`文件夹存储上传的文件
   - 请确保运行系统的用户对该目录有读写权限

3. 密码安全：
   - 建议首次登录后修改默认密码
   - 密码长度建议不少于6位

## 常见问题

1. 数据库连接失败：
   - 检查MySQL服务是否启动
   - 检查数据库连接配置是否正确
   - 检查MySQL JDBC驱动是否正确配置

2. 文件上传失败：
   - 检查`uploads`目录权限
   - 检查磁盘空间是否充足

