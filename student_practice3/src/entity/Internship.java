package entity;

import java.util.Date;

/**
 * 实习职位实体类
 */
public class Internship {
    private Integer id;
    private Integer companyId;
    private String position;      // 职位名称
    private String requirements;  // 招聘要求
    private Integer quota;           // 招聘规模
    private Date postDate;       // 发布日期
    private Date deadline;       // 截止日期
    private String status;       // 状态（开放/关闭）
    private Date createdAt;
    private Date updatedAt;
    
    // 附加信息，用于显示
    private String companyName;
    
    public Internship() {}
    
    public Internship(Integer companyId, String position, String requirements, 
                     Integer quota, Date postDate, Date deadline, String status) {
        this.companyId = companyId;
        this.position = position;
        this.requirements = requirements;
        this.quota = quota;
        this.postDate = postDate;
        this.deadline = deadline;
        this.status = status;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getCompanyId() {
        return companyId;
    }
    
    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public String getRequirements() {
        return requirements;
    }
    
    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }
    
    public Integer getQuota() {
        return quota;
    }
    
    public void setQuota(Integer quota) {
        this.quota = quota;
    }
    
    public Date getPostDate() {
        return postDate;
    }
    
    public void setPostDate(Date postDate) {
        this.postDate = postDate;
    }
    
    public Date getDeadline() {
        return deadline;
    }
    
    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
} 