package util;

import config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseUtil {
    static {
        try {
            // 在类加载时注册驱动
            Class.forName(DatabaseConfig.DRIVER);
        } catch (ClassNotFoundException e) {
            System.out.println("数据库驱动加载失败：" + e.getMessage());
        }
    }

    // 获取新的数据库连接
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );
        } catch (SQLException e) {
            System.out.println("数据库连接失败：" + e.getMessage());
            return null;
        }
    }

    // 关闭数据库连接
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("数据库连接关闭失败：" + e.getMessage());
            }
        }
    }
} 