# 德育学分评定系统

这是一个使用Java Swing和MySQL开发的德育学分评定系统。

## 系统要求

- JDK 8或更高版本
- MySQL 5.7或更高版本

## 项目设置

1. 创建数据库：
   - 使用MySQL客户端执行`src/db/init.sql`脚本创建数据库和表

2. 配置数据库连接：
   - 编辑`src/db.properties`文件，设置数据库连接信息

3. 添加依赖：
   - 下载MySQL JDBC驱动（mysql-connector-java-8.0.xx.jar）
   - 将驱动jar文件放到`lib`目录下

4. 编译和运行：
   ```bash
   # 编译
   javac -cp "lib/*" -d bin src/**/*.java

   # 运行
   java -cp "bin;lib/*" ui.LoginFrame
   ```

## 默认账号

- 管理员：
  - 用户名：admin
  - 密码：admin123

## 功能说明

### 学生功能
- 查看德育学分评分标准
- 自评打分
- 查看成绩
- 修改个人信息

### 教师功能
- 审核学生评分
- 统计成绩
- 导出成绩

### 管理员功能
- 教师信息管理
- 学生信息管理 