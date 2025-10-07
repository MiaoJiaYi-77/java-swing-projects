package entity;

import java.util.Date;

/**
 * 任务实体类
 */
public class Task {
    private int id;
    private int studentId;
    private int assignerId; // 分配者ID
    private String title;
    private String description;
    private Date createTime;
    private Date deadline;
    private int status; // 0-未完成 1-已完成
    private String studentName; // 非数据库字段，用于显示
    private String assignerName; // 非数据库字段，用于显示
    private int assignerRole; // 非数据库字段，用于显示分配者角色
    
    public Task() {
    }
    
    public Task(int id, int studentId, int assignerId, String title, String description, 
               Date createTime, Date deadline, int status) {
        this.id = id;
        this.studentId = studentId;
        this.assignerId = assignerId;
        this.title = title;
        this.description = description;
        this.createTime = createTime;
        this.deadline = deadline;
        this.status = status;
    }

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

    public int getAssignerId() {
        return assignerId;
    }

    public void setAssignerId(int assignerId) {
        this.assignerId = assignerId;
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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getAssignerName() {
        return assignerName;
    }

    public void setAssignerName(String assignerName) {
        this.assignerName = assignerName;
    }

    public int getAssignerRole() {
        return assignerRole;
    }

    public void setAssignerRole(int assignerRole) {
        this.assignerRole = assignerRole;
    }
} 