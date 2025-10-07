package dao;

import entity.Teacher;
import java.util.List;

/**
 * 教师DAO接口
 */
public interface TeacherDao {
    /**
     * 添加教师
     */
    int add(Teacher teacher);
    
    /**
     * 根据ID删除教师
     */
    int deleteById(int id);
    
    /**
     * 更新教师信息
     */
    int update(Teacher teacher);
    
    /**
     * 根据ID查询教师
     */
    Teacher findById(int id);
    
    /**
     * 根据用户ID查询教师
     */
    Teacher findByUserId(int userId);
    
    /**
     * 查询所有教师
     */
    List<Teacher> findAll();
} 