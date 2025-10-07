package model;

import java.util.Date;

public class Organization {
    private int orgId;
    private String orgName;
    private String description;
    private String leaderId;
    private Date createTime;

    public Organization() {}

    public Organization(String orgName, String description, String leaderId) {
        this.orgName = orgName;
        this.description = description;
        this.leaderId = leaderId;
    }

    // Getters and Setters
    public int getOrgId() {
        return orgId;
    }

    public void setOrgId(int orgId) {
        this.orgId = orgId;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(String leaderId) {
        this.leaderId = leaderId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
} 