# 第二课堂成绩管理系统

## 项目说明
这是一个基于Java Swing和MySQL的第二课堂成绩管理系统，主要功能包括：
- 活动管理
- 学生组织管理
- 成绩单管理
- 学生信息管理
- 院专业管理
- 权限管理
- 数据统计

## 运行环境要求
- JDK 1.8+
- MySQL 5.7+

## 数据库配置
1. 创建名为`second_classroom`的数据库
2. 导入`sql/init.sql`文件

## 运行方法
1. 确保MySQL服务已启动
2. 运行`src/main/Main.java`文件中的main方法

## 项目结构
```
src/
├── main/           # 主程序入口
├── ui/             # 界面相关类
├── dao/            # 数据访问层
├── model/          # 数据模型
├── service/        # 业务逻辑层
├── util/           # 工具类
└── config/         # 配置文件
``` 