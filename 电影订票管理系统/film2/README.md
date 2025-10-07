# 电影订票管理系统

基于Java Swing + MySQL的电影订票管理系统，支持普通用户、VIP会员和系统管理员三种角色。

## 环境要求

- JDK 1.8+
- MySQL 5.7+

## 主要功能

### 普通用户功能
- 个人信息管理
- 评论信息管理
- 影票查询
- 购买影票

### VIP会员功能
- 包含所有普通用户功能
- 影片价格优惠
- 提前观影管理

### 系统管理员功能
- 客户信息管理
- 电影院管理员管理
- 影票价格管理
- 影片信息管理
- 影厅管理
- 账单管理

## 项目结构
```
src/
├── Main.java              # 主启动类
├── User.java              # 用户实体类
├── Movie.java             # 电影实体类
├── DatabaseUtil.java      # 数据库工具类
├── UserService.java       # 用户服务类
├── LoginFrame.java        # 登录界面
├── RegisterFrame.java     # 注册界面
├── MainFrame.java         # 主界面
└── database.properties    # 数据库配置文件
sql/
└── init.sql               # 数据库初始化脚本
```

## 安装说明

1. 创建MySQL数据库，执行`sql/init.sql`初始化数据库
2. 配置`src/database.properties`中的数据库连接信息
3. 编译并运行`src/Main.java`启动应用

## 编译运行

```
# 编译
javac -encoding UTF-8 src/*.java

# 运行
java -cp src Main
``` 