package util;

import model.User;
import java.sql.*;

public class PermissionUtil {
    public static boolean hasPermission(User user, String permissionType) {
        // 管理员拥有所有权限
        if ("admin".equals(user.getRole())) {
            return true;
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT COUNT(*) FROM permissions WHERE user_id = ? AND permission_type = ?")) {
            
            stmt.setString(1, user.getUserId());
            stmt.setString(2, permissionType);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean canManageActivities(User user) {
        return hasPermission(user, "activity_audit");
    }

    public static boolean canManageCertificates(User user) {
        return hasPermission(user, "cert_audit");
    }

    public static boolean canManageOrganizations(User user) {
        return hasPermission(user, "org_manage");
    }

    public static boolean canManageStudents(User user) {
        return hasPermission(user, "student_manage");
    }
} 