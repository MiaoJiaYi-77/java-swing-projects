package entity;

/**
 * 用户实体类
 */
public class User {
    private int id;
    private String username;
    private String password;
    private int role; // 1-学生, 2-教师, 3-企业, 4-管理员
    
    public User() {
    }
    
    public User(String username, String password, int role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
    
    public User(int id, String username, String password, int role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }
    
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
    
    public int getRole() {
        return role;
    }
    
    public void setRole(int role) {
        this.role = role;
    }
} 