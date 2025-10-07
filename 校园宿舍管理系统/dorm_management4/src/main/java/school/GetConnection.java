package school;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class GetConnection {
    private Connection con = null;

    public Connection getConnection() {
        String URL = "jdbc:mysql://localhost:3306/school?useSSL=false&serverTimezone=UTC";
        String USER = "root";
        String KEY = "password";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, KEY);
        } catch (ClassNotFoundException e) {
            System.err.println("数据库驱动加载失败：" + e.getMessage());
        } catch (SQLException e) {
            System.err.println("数据库连接失败：" + e.getMessage());
        }

        return con;
    }
}
