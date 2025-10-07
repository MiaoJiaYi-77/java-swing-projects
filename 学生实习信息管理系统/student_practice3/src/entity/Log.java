package entity;

import java.util.Date;

/**
 * 实习日志实体类
 */
public class Log {
    private Integer id;
    private Integer studentId;
    private String content;
    private Date logDate;
    private Date createdAt;
    private Date updatedAt;
    
    // 附加信息，用于显示
    private String studentName;
    
    public Log() {}
    
    public Log(Integer studentId, String content, Date logDate) {
        this.studentId = studentId;
        this.content = content;
        this.logDate = logDate;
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
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Date getLogDate() {
        return logDate;
    }
    
    public void setLogDate(Date logDate) {
        this.logDate = logDate;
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
} 