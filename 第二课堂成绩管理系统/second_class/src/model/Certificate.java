package model;

import java.util.Date;

public class Certificate {
    private int certId;
    private String userId;
    private String title;
    private String description;
    private double credit;
    private String imagePath;
    private String status;
    private Date createTime;

    public Certificate() {}

    public Certificate(String userId, String title, String description, double credit, String imagePath) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.credit = credit;
        this.imagePath = imagePath;
        this.status = "pending";
    }

    // Getters and Setters
    public int getCertId() {
        return certId;
    }

    public void setCertId(int certId) {
        this.certId = certId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        this.credit = credit;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
} 