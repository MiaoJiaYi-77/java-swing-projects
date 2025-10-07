package entity;

import java.util.Date;

public class Application {
    private Integer id;
    private Integer studentId;
    private Integer internshipId;
    private String status;
    private Date applyDate;
    private Date createdAt;
    private Date updatedAt;
    
    // 附加信息，用于显示
    private String studentName;
    private String position;
    private String companyName;
    
    public Application() {
        this.status = "待处理";
        this.applyDate = new Date();
    }
    
    public Application(Integer studentId, Integer internshipId) {
        this.studentId = studentId;
        this.internshipId = internshipId;
        this.status = "待处理";
        this.applyDate = new Date();
    }
    
    // Getter和Setter方法
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }
    
    public Integer getInternshipId() {
        return internshipId;
    }
    
    public void setInternshipId(Integer internshipId) {
        this.internshipId = internshipId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getApplyDate() {
        return applyDate;
    }
    
    public void setApplyDate(Date applyDate) {
        this.applyDate = applyDate;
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
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
} 