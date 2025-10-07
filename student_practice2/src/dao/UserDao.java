package dao;

import entity.User;
import java.util.List;

/**
 * 用户DAO接口
 */
public interface UserDao {
    /**
     * 添加用户
     */
    int add(User user);
    
    /**
     * 根据ID删除用户
     */
    int deleteById(int id);
    
    /**
     * 更新用户
     */
    int update(User user);
    
    /**
     * 根据ID查询用户
     */
    User findById(int id);
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);
    
    /**
     * 查询所有用户
     */
    List<User> findAll();
    
    /**
     * 根据角色查询用户
     */
    List<User> findByRole(int role);
    
    /**
     * 验证用户登录
     */
    User login(String username, String password);
} 