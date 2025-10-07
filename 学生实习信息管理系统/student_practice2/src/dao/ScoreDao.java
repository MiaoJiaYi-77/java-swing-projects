package dao;

import entity.Score;
import java.util.List;

/**
 * 评分DAO接口
 */
public interface ScoreDao {
    /**
     * 添加评分
     */
    int add(Score score);
    
    /**
     * 根据ID删除评分
     */
    int deleteById(int id);
    
    /**
     * 更新评分
     */
    int update(Score score);
    
    /**
     * 根据ID查询评分
     */
    Score findById(int id);
    
    /**
     * 根据学生ID查询评分
     */
    List<Score> findByStudentId(int studentId);
    
    /**
     * 根据教师ID查询评分
     */
    List<Score> findByTeacherId(int teacherId);
    
    /**
     * 查询所有评分
     */
    List<Score> findAll();
} 