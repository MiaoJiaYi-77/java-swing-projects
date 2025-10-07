package dao;

import entity.Student;
import java.util.List;

/**
 * 学生DAO接口
 */
public interface StudentDao {
    /**
     * 添加学生
     */
    int add(Student student);
    
    /**
     * 根据ID删除学生
     */
    int deleteById(int id);
    
    /**
     * 更新学生
     */
    int update(Student student);
    
    /**
     * 根据ID查询学生
     */
    Student findById(int id);
    
    /**
     * 根据用户ID查询学生
     */
    Student findByUserId(int userId);
    
    /**
     * 根据教师ID查询学生
     */
    List<Student> findByTeacherId(int teacherId);
    
    /**
     * 查询所有学生
     */
    List<Student> findAll();
    
    /**
     * 更新学生简历路径
     */
    int updateResumePath(int id, String resumePath);
} 