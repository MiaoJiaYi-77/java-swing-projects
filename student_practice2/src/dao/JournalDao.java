package dao;

import entity.Journal;
import java.util.List;

/**
 * 日志DAO接口
 */
public interface JournalDao {
    /**
     * 添加日志
     */
    int add(Journal journal);
    
    /**
     * 根据ID删除日志
     */
    int deleteById(int id);
    
    /**
     * 更新日志
     */
    int update(Journal journal);
    
    /**
     * 根据ID查询日志
     */
    Journal findById(int id);
    
    /**
     * 根据学生ID查询日志
     */
    List<Journal> findByStudentId(int studentId);
    
    /**
     * 查询所有日志
     */
    List<Journal> findAll();
} 