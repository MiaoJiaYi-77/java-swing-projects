package entity;

public class User {
    private int id;
    private String username;
    private String password;
    private String realName;
    private String studentId;
    private String department;
    private int role; // 0: 普通用户, 1: 管理员

    public User() {}

    public User(String username, String password, String realName, String studentId, String department, int role) {
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.studentId = studentId;
        this.department = department;
        this.role = role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
    }
} 