package com.edu.moral.dao.impl;

import com.edu.moral.dao.UserDao;
import com.edu.moral.model.User;
import com.edu.moral.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
    
    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return null;
    }

    @Override
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return null;
    }

    @Override
    public User findByStudentId(String studentId) throws SQLException {
        String sql = "SELECT * FROM users WHERE student_id = ?";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return null;
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY id";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        List<User> users = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return users;
    }

    @Override
    public List<User> findByRole(String role) throws SQLException {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        List<User> users = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return users;
    }

    @Override
    public List<User> findByClass(String className) throws SQLException {
        String sql = "SELECT * FROM users WHERE class_name = ? ORDER BY id";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        List<User> users = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, className);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return users;
    }

    @Override
    public boolean insert(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, name, role, student_id, email, phone, department, class_name) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        return DBUtil.executeUpdate(sql,
            user.getUsername(),
            user.getPassword(),
            user.getName(),
            user.getRole(),
            user.getStudentId(),
            user.getEmail(),
            user.getPhone(),
            user.getDepartment(),
            user.getClassName()
        ) > 0;
    }

    @Override
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, password = ?, name = ?, role = ?, " +
                    "student_id = ?, email = ?, phone = ?, department = ?, class_name = ? " +
                    "WHERE id = ?";
        
        return DBUtil.executeUpdate(sql,
            user.getUsername(),
            user.getPassword(),
            user.getName(),
            user.getRole(),
            user.getStudentId(),
            user.getEmail(),
            user.getPhone(),
            user.getDepartment(),
            user.getClassName(),
            user.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        return DBUtil.executeUpdate(sql, id) > 0;
    }

    @Override
    public boolean updatePassword(int id, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        return DBUtil.executeUpdate(sql, newPassword, id) > 0;
    }

    @Override
    public List<User> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM users WHERE username LIKE ? OR name LIKE ? OR student_id LIKE ? OR email LIKE ? " +
                    "OR department LIKE ? OR class_name LIKE ? ORDER BY id";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        List<User> users = new ArrayList<>();
        
        String searchPattern = "%" + keyword + "%";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            pstmt.setString(5, searchPattern);
            pstmt.setString(6, searchPattern);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return users;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setName(rs.getString("name"));
        user.setRole(rs.getString("role"));
        user.setStudentId(rs.getString("student_id"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setDepartment(rs.getString("department"));
        user.setClassName(rs.getString("class_name"));
        user.setCreateTime(rs.getTimestamp("create_time"));
        user.setUpdateTime(rs.getTimestamp("update_time"));
        return user;
    }
} 