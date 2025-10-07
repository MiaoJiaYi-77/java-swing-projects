package entity;

import java.util.Date;

public class Resume {
    private Integer id;
    private Integer studentId;
    private String filePath;
    private String fileName;
    private String fileType;
    private Date uploadTime;
    private Date updateTime;
    
    // 构造函数
    public Resume() {}
    
    public Resume(Integer studentId, String filePath, String fileName, String fileType) {
        this.studentId = studentId;
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileType = fileType;
        this.uploadTime = new Date();
        this.updateTime = new Date();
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
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    public Date getUploadTime() {
        return uploadTime;
    }
    
    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
} 