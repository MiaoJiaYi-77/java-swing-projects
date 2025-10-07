package com.edu.moral.service;

import com.edu.moral.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserService {
    User login(String username, String password) throws SQLException;
    User getUserById(int id) throws SQLException;
    User getUserByStudentId(String studentId) throws SQLException;
    List<User> getAllUsers() throws SQLException;
    List<User> getUsersByRole(String role) throws SQLException;
    List<User> getUsersByClass(String className) throws SQLException;
    boolean addUser(User user) throws SQLException;
    boolean updateUser(User user) throws SQLException;
    boolean deleteUser(int id) throws SQLException;
    boolean changePassword(int userId, String newPassword) throws SQLException;
    boolean verifyPassword(String username, String password) throws SQLException;
    List<User> searchUsers(String keyword) throws SQLException;
} 