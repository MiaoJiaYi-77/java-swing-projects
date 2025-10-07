package dao;

import entity.Company;
import java.util.List;

/**
 * 企业DAO接口
 */
public interface CompanyDao {
    /**
     * 添加企业
     */
    int add(Company company);
    
    /**
     * 根据ID删除企业
     */
    int deleteById(int id);
    
    /**
     * 更新企业信息
     */
    int update(Company company);
    
    /**
     * 根据ID查询企业
     */
    Company findById(int id);
    
    /**
     * 根据用户ID查询企业
     */
    Company findByUserId(int userId);
    
    /**
     * 查询所有企业
     */
    List<Company> findAll();
} 