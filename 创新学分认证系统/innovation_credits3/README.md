# 创新学分认证系统

## 项目设置

1. 下载MySQL Connector/J
   - 访问 [MySQL Connector/J 下载页面](https://dev.mysql.com/downloads/connector/j/)
   - 下载最新版本的 Platform Independent 版本
   - 解压下载的文件，找到 `mysql-connector-j-x.x.xx.jar` 文件
   - 将该JAR文件复制到项目的 `lib` 目录下

2. 配置数据库
   - 确保MySQL服务已启动
   - 运行 `src/database/init.sql` 脚本创建数据库和表
   - 在 `DatabaseConnection.java` 中配置正确的数据库连接信息

3. 配置项目依赖
   - 在IDE中将 `lib` 目录下的 `mysql-connector-j-x.x.xx.jar` 添加为项目依赖

4. 默认管理员账号
   - 用户名：admin
   - 密码：admin123

## 目录结构
```
innovation_credits3/
├── lib/                    # 项目依赖
├── src/                    # 源代码
│   ├── database/          # 数据库相关
│   ├── model/             # 数据模型
│   ├── utils/             # 工具类
│   └── view/              # 界面类
└── README.md              # 项目说明
``` 