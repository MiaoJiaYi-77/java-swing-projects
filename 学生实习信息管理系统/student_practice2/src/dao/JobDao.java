package dao;

import entity.Job;
import java.util.List;

/**
 * 招聘信息DAO接口
 */
public interface JobDao {
    /**
     * 添加招聘信息
     */
    int add(Job job);
    
    /**
     * 根据ID删除招聘信息
     */
    int deleteById(int id);
    
    /**
     * 更新招聘信息
     */
    int update(Job job);
    
    /**
     * 根据ID查询招聘信息
     */
    Job findById(int id);
    
    /**
     * 根据企业ID查询招聘信息
     */
    List<Job> findByCompanyId(int companyId);
    
    /**
     * 查询所有招聘信息
     */
    List<Job> findAll();
    
    /**
     * 更新招聘状态
     */
    int updateStatus(int id, int status);
} 