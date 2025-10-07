package dao;

import entity.Task;
import java.util.List;

/**
 * 任务DAO接口
 */
public interface TaskDao {
    /**
     * 添加任务
     */
    int add(Task task);
    
    /**
     * 根据ID删除任务
     */
    int deleteById(int id);
    
    /**
     * 更新任务
     */
    int update(Task task);
    
    /**
     * 根据ID查询任务
     */
    Task findById(int id);
    
    /**
     * 根据学生ID查询任务
     */
    List<Task> findByStudentId(int studentId);
    
    /**
     * 根据分配者ID查询任务
     */
    List<Task> findByAssignerId(int assignerId);
    
    /**
     * 查询所有任务
     */
    List<Task> findAll();
} 