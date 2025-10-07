package com.edu.moral.model;

import java.util.Date;

public class MoralScore {
    private int id;
    private int userId;
    private String studentId;
    private int academicYear;
    private double baseScore; // 基础分
    private double examScore; // 考察分
    private double bonusScore; // 加分项
    private double deductScore; // 扣分项
    private double totalScore; // 总分
    private String status; // 状态：DRAFT（草稿）, SUBMITTED（已提交）, APPROVED（已审核）
    private String materials; // 证明材料路径，JSON格式存储
    private Date createTime;
    private Date updateTime;
    private String approver; // 审核人
    private String comments; // 审核意见

    public MoralScore() {}

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    public double getBaseScore() {
        return baseScore;
    }

    public void setBaseScore(double baseScore) {
        this.baseScore = baseScore;
    }

    public double getExamScore() {
        return examScore;
    }

    public void setExamScore(double examScore) {
        this.examScore = examScore;
    }

    public double getBonusScore() {
        return bonusScore;
    }

    public void setBonusScore(double bonusScore) {
        this.bonusScore = bonusScore;
    }

    public double getDeductScore() {
        return deductScore;
    }

    public void setDeductScore(double deductScore) {
        this.deductScore = deductScore;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMaterials() {
        return materials;
    }

    public void setMaterials(String materials) {
        this.materials = materials;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    // 计算总分
    public void calculateTotalScore() {
        this.totalScore = this.baseScore + this.examScore + this.bonusScore - this.deductScore;
    }
} 