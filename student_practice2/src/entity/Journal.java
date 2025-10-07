package entity;

import java.util.Date;

/**
 * 日志实体类
 */
public class Journal {
    private Integer id;
    private int studentId; // 学生ID
    private String title; // 标题
    private String content; // 内容
    private Date createTime; // 创建时间
    private String studentName; // 学生姓名（非数据库字段）
    
    public Journal() {
    }
    
    public Journal(int id, int studentId, String title, String content, Date createTime) {
        this.id = id;
        this.studentId = studentId;
        this.title = title;
        this.content = content;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
} 