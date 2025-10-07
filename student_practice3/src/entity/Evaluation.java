package entity;

import java.util.Date;

public class Evaluation {
    private Integer id;
    private Integer studentId;
    private Integer evaluatorId;
    private Double score;
    private String comment;
    private Date createdAt;
    private Date updatedAt;
    
    // 附加信息，用于显示
    private String studentName;
    private String evaluatorName;
    private String evaluatorRole;  // "教师" 或 "企业"
    
    public Evaluation() {}
    
    public Evaluation(Integer studentId, Integer evaluatorId, Double score, String comment) {
        this.studentId = studentId;
        this.evaluatorId = evaluatorId;
        this.score = score;
        this.comment = comment;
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
    
    public Integer getEvaluatorId() {
        return evaluatorId;
    }
    
    public void setEvaluatorId(Integer evaluatorId) {
        this.evaluatorId = evaluatorId;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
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
    
    public String getEvaluatorName() {
        return evaluatorName;
    }
    
    public void setEvaluatorName(String evaluatorName) {
        this.evaluatorName = evaluatorName;
    }
    
    public String getEvaluatorRole() {
        return evaluatorRole;
    }
    
    public void setEvaluatorRole(String evaluatorRole) {
        this.evaluatorRole = evaluatorRole;
    }
} 