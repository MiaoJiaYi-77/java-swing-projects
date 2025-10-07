package dao;

import entity.Discussion;
import java.util.List;

/**
 * 讨论区DAO接口
 */
public interface DiscussionDao {
    /**
     * 添加讨论
     */
    int add(Discussion discussion);
    
    /**
     * 根据ID删除讨论
     */
    int deleteById(int id);
    
    /**
     * 更新讨论
     */
    int update(Discussion discussion);
    
    /**
     * 根据ID查询讨论
     */
    Discussion findById(int id);
    
    /**
     * 根据父ID查询回复
     */
    List<Discussion> findByParentId(int parentId);
    
    /**
     * 根据发布者ID查询讨论
     */
    List<Discussion> findByPublisherId(int publisherId);
    
    /**
     * 查询所有讨论（不包含回复）
     */
    List<Discussion> findAll();
} 