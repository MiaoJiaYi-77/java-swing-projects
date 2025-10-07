package entity;

/**
 * 学生实体类
 */
public class Student {
    private int id;
    private int userId;
    private String name;
    private String department;
    private String major;
    private String className;
    private String teacherName;
    private String skills;
    private String resumePath;
    
    public Student() {
    }
    
    public Student(int id, int userId, String name, String department, String major, String className, 
                  String teacherName, String skills, String resumePath) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.department = department;
        this.major = major;
        this.className = className;
        this.teacherName = teacherName;
        this.skills = skills;
        this.resumePath = resumePath;
    }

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

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }
} 