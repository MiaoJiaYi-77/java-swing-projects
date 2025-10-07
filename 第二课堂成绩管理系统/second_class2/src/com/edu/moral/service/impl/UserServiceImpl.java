package com.edu.moral.service.impl;

import com.edu.moral.dao.UserDao;
import com.edu.moral.dao.impl.UserDaoImpl;
import com.edu.moral.model.User;
import com.edu.moral.service.UserService;
import com.edu.moral.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;

public class UserServiceImpl implements UserService {
    private UserDao userDao;
    
    public UserServiceImpl() {
        userDao = new UserDaoImpl();
    }
    
    @Override
    public User login(String username, String password) throws SQLException {
        User user = userDao.findByUsername(username);
        if (user != null && PasswordUtil.verifyPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }
    
    @Override
    public User getUserById(int id) throws SQLException {
        return userDao.findById(id);
    }
    
    @Override
    public User getUserByStudentId(String studentId) throws SQLException {
        return userDao.findByStudentId(studentId);
    }
    
    @Override
    public List<User> getAllUsers() throws SQLException {
        return userDao.findAll();
    }
    
    @Override
    public List<User> getUsersByRole(String role) throws SQLException {
        return userDao.findByRole(role);
    }
    
    @Override
    public List<User> getUsersByClass(String className) throws SQLException {
        return userDao.findByClass(className);
    }
    
    @Override
    public boolean addUser(User user) throws SQLException {
        // 对密码进行加密
        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());
        user.setPassword(hashedPassword);
        return userDao.insert(user);
    }
    
    @Override
    public boolean updateUser(User user) throws SQLException {
        // 如果密码字段不为空，则认为需要更新密码
        User existingUser = userDao.findById(user.getId());
        if (existingUser != null) {
            // 保留原密码
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                user.setPassword(existingUser.getPassword());
            } else {
                // 对新密码进行加密
                user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
            }
            return userDao.update(user);
        }
        return false;
    }
    
    @Override
    public boolean deleteUser(int id) throws SQLException {
        return userDao.delete(id);
    }
    
    @Override
    public boolean changePassword(int userId, String newPassword) throws SQLException {
        User user = userDao.findById(userId);
        if (user != null) {
            user.setPassword(PasswordUtil.hashPassword(newPassword));
            return userDao.update(user);
        }
        return false;
    }
    
    @Override
    public boolean verifyPassword(String username, String password) throws SQLException {
        User user = userDao.findByUsername(username);
        if (user != null) {
            return PasswordUtil.verifyPassword(password, user.getPassword());
        }
        return false;
    }
    
    @Override
    public List<User> searchUsers(String keyword) throws SQLException {
        return userDao.search(keyword);
    }
} 