package model;

import java.sql.Timestamp;

public class CreditApplication {
    private int id;
    private int studentId;
    private int teacherId;
    private int standardId;
    private double appliedScore;
    private Double approvedScore;
    private String content;
    private String materialsPath;
    private String status;
    private String feedback;
    private String grade;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // 额外信息（用于显示）
    private String studentName;
    private String studentNumber;
    private String studentCollege;
    private String teacherName;
    private String category;
    private String itemName;
    private double maxScore;
    
    // Getters and setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getStudentId() {
        return studentId;
    }
    
    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    
    public int getTeacherId() {
        return teacherId;
    }
    
    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }
    
    public int getStandardId() {
        return standardId;
    }
    
    public void setStandardId(int standardId) {
        this.standardId = standardId;
    }
    
    public double getAppliedScore() {
        return appliedScore;
    }
    
    public void setAppliedScore(double appliedScore) {
        this.appliedScore = appliedScore;
    }
    
    public Double getApprovedScore() {
        return approvedScore;
    }
    
    public void setApprovedScore(Double approvedScore) {
        this.approvedScore = approvedScore;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getMaterialsPath() {
        return materialsPath;
    }
    
    public void setMaterialsPath(String materialsPath) {
        this.materialsPath = materialsPath;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStudentNumber() {
        return studentNumber;
    }
    
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }
    
    public String getStudentCollege() {
        return studentCollege;
    }
    
    public void setStudentCollege(String studentCollege) {
        this.studentCollege = studentCollege;
    }
    
    public String getTeacherName() {
        return teacherName;
    }
    
    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public double getMaxScore() {
        return maxScore;
    }
    
    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }
} 