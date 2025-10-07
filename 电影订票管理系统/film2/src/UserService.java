import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class UserService extends BaseService<User> {
    
    @Override
    protected String getTableName() {
        return "user";
    }
    
    @Override
    protected User mapResultSetToEntity(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setNickname(rs.getString("nickname"));
        user.setPhone(rs.getString("phone"));
        user.setUserType(User.UserType.valueOf(rs.getString("user_type")));
        user.setCreateTime(rs.getTimestamp("create_time"));
        user.setUpdateTime(rs.getTimestamp("update_time"));
        return user;
    }
    
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
        List<User> users = executeQuery(sql, username, password);
        return users.isEmpty() ? null : users.get(0);
    }
    
    public boolean register(User user) throws SQLException {
        String sql = "INSERT INTO user (username, password, nickname, phone, user_type) VALUES (?, ?, ?, ?, ?)";
        try {
            executeInsert(sql, 
                user.getUsername(), 
                user.getPassword(), 
                user.getNickname(), 
                user.getPhone(), 
                user.getUserType().name());
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE user SET nickname = ?, phone = ? WHERE id = ?";
        try {
            return executeUpdate(sql, user.getNickname(), user.getPhone(), user.getId()) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean updatePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        String sql = "UPDATE user SET password = ? WHERE id = ? AND password = ?";
        try {
            return executeUpdate(sql, newPassword, userId, oldPassword) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean updateUserType(int userId, User.UserType userType) throws SQLException {
        String sql = "UPDATE user SET user_type = ? WHERE id = ?";
        try {
            return executeUpdate(sql, userType.name(), userId) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    // 获取所有用户
    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM user ORDER BY id";
        return executeQuery(sql);
    }
    
    // 根据关键词和用户类型搜索用户
    public List<User> searchUsers(String keyword, User.UserType userType) throws SQLException {
        if (keyword == null || keyword.isEmpty()) {
            if (userType == null) {
                return getAllUsers();
            } else {
                String sql = "SELECT * FROM user WHERE user_type = ? ORDER BY id";
                return executeQuery(sql, userType.name());
            }
        } else {
            if (userType == null) {
                String sql = "SELECT * FROM user WHERE username LIKE ? OR nickname LIKE ? ORDER BY id";
                String likePattern = "%" + keyword + "%";
                return executeQuery(sql, likePattern, likePattern);
            } else {
                String sql = "SELECT * FROM user WHERE (username LIKE ? OR nickname LIKE ?) AND user_type = ? ORDER BY id";
                String likePattern = "%" + keyword + "%";
                return executeQuery(sql, likePattern, likePattern, userType.name());
            }
        }
    }
    
    // 根据ID获取用户
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM user WHERE id = ?";
        List<User> users = executeQuery(sql, userId);
        return users.isEmpty() ? null : users.get(0);
    }
    
    // 删除用户
    public boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM user WHERE id = ?";
        try {
            return executeUpdate(sql, userId) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    // 更新用户信息（包括可能的密码更新）
    public boolean updateUserInfo(User user) throws SQLException {
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            // 不更新密码
            String sql = "UPDATE user SET nickname = ?, phone = ?, user_type = ? WHERE id = ?";
            try {
                return executeUpdate(sql, 
                    user.getNickname(), 
                    user.getPhone(), 
                    user.getUserType().name(), 
                    user.getId()) > 0;
            } catch (SQLException e) {
                return false;
            }
        } else {
            // 更新密码
            String sql = "UPDATE user SET nickname = ?, phone = ?, user_type = ?, password = ? WHERE id = ?";
            try {
                return executeUpdate(sql, 
                    user.getNickname(), 
                    user.getPhone(), 
                    user.getUserType().name(), 
                    user.getPassword(), 
                    user.getId()) > 0;
            } catch (SQLException e) {
                return false;
            }
        }
    }
} 