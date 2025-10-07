package dao;

import entity.Application;
import java.util.List;

/**
 * 应聘记录DAO接口
 */
public interface ApplicationDao {
    /**
     * 添加应聘记录
     */
    int add(Application application);
    
    /**
     * 根据ID删除应聘记录
     */
    int deleteById(int id);
    
    /**
     * 更新应聘记录
     */
    int update(Application application);
    
    /**
     * 根据ID查询应聘记录
     */
    Application findById(int id);
    
    /**
     * 根据学生ID查询应聘记录
     */
    List<Application> findByStudentId(int studentId);
    
    /**
     * 根据岗位ID查询应聘记录
     */
    List<Application> findByJobId(int jobId);
    
    /**
     * 根据企业ID查询应聘记录
     */
    List<Application> findByCompanyId(int companyId);
    
    /**
     * 根据学生ID和岗位ID查询应聘记录
     */
    Application findByStudentAndJob(int studentId, int jobId);
    
    /**
     * 查询所有应聘记录
     */
    List<Application> findAll();
    
    /**
     * 更新应聘状态
     */
    int updateStatus(int id, int status, String feedback);
    
    /**
     * 更新评分
     */
    int updateScore(int id, double score, String comment);
} 