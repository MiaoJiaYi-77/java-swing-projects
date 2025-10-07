package com.edu.moral.dao;

import com.edu.moral.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDao {
    User findById(int id) throws SQLException;
    User findByUsername(String username) throws SQLException;
    User findByStudentId(String studentId) throws SQLException;
    List<User> findAll() throws SQLException;
    List<User> findByRole(String role) throws SQLException;
    List<User> findByClass(String className) throws SQLException;
    boolean insert(User user) throws SQLException;
    boolean update(User user) throws SQLException;
    boolean delete(int id) throws SQLException;
    List<User> search(String keyword) throws SQLException;
} 