package entity;

/**
 * 教师实体类
 */
public class Teacher {
    private Integer id;
    private int userId;
    private String name;
    private String department;
    private String title;
    
    public Teacher() {
    }
    
    public Teacher(int id, int userId, String name, String department) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.department = department;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
} 