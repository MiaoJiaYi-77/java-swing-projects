package entity;

import java.util.Date;

public class CreditApplication {
    private String id;              // 申请ID
    private String studentId;       // 学生ID
    private String teacherId;       // 教师ID
    private String type;            // 认证类型
    private String project;         // 认定项目
    private String content;         // 认定内容
    private double appliedCredits;  // 申请学分
    private Double approvedCredits; // 认定学分，使用Double以支持null值
    private String grade;           // 成绩等级
    private String status;          // 审核状态
    private String comment;         // 审核意见
    private String materials;       // 认证材料路径
    private Date applyDate;        // 申请日期
    private Date reviewDate;        // 审核日期

    public CreditApplication() {}

    public CreditApplication(String id, String studentId, String teacherId, String type,
                           String project, String content, double appliedCredits,
                           String materials, Date applyDate) {
        this.id = id;
        this.studentId = studentId;
        this.teacherId = teacherId;
        this.type = type;
        this.project = project;
        this.content = content;
        this.appliedCredits = appliedCredits;
        this.materials = materials;
        this.applyDate = applyDate;
        this.status = "待审核";
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public double getAppliedCredits() {
        return appliedCredits;
    }

    public void setAppliedCredits(double appliedCredits) {
        this.appliedCredits = appliedCredits;
    }

    public Double getApprovedCredits() {
        return approvedCredits;
    }

    public void setApprovedCredits(Double approvedCredits) {
        this.approvedCredits = approvedCredits;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getMaterials() {
        return materials;
    }

    public void setMaterials(String materials) {
        this.materials = materials;
    }

    public Date getApplyDate() {
        return applyDate;
    }

    public void setApplyDate(Date applyDate) {
        this.applyDate = applyDate;
    }

    public Date getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(Date reviewDate) {
        this.reviewDate = reviewDate;
    }
} 