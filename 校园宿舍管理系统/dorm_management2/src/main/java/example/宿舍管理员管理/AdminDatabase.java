package example.宿舍管理员管理;

import example.管理员登陆.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDatabase {

    //添加信息
    public boolean addAdmin(Admin admin) {
        String sql = "INSERT INTO admin (name, contact, dormitory_id) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, admin.getName());
            pstmt.setString(2, admin.getContact());
            pstmt.setInt(3, admin.getDormitoryId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 删除管理员信息
    public boolean deleteAdmin(String name) {
        String sql = "DELETE FROM admin WHERE name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //查找信息
    public Admin findAdmin(String name) {
        String sql = "SELECT * FROM admin WHERE name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setName(rs.getString("name"));
                admin.setContact(rs.getString("contact"));
                admin.setDormitoryId(rs.getInt("dormitory_id"));
                return admin;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 更新管理员信息
    public boolean updateAdmin(Admin admin) {
        String sql = "UPDATE admin SET name = ?, contact = ?, dormitory_id = ? WHERE name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, admin.getName());
            pstmt.setString(2, admin.getContact());
            pstmt.setInt(3, admin.getDormitoryId());
            pstmt.setString(4, admin.getName()); // 假设管理员名称是唯一的
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
