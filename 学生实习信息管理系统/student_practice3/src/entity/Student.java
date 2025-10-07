package entity;

/**
 * 学生实体类
 */
public class Student {
    private Integer id;
    private Integer userId;
    private String name;
    private String department;  // 院系
    private String major;      // 专业
    private String className;  // 班级
    private Integer teacherId; // 教师id
    private String teacherName; // 教师姓名
    private float score;      // 学生成绩
    private String skills;     // 擅长技能
    private String resume;     // 简历路径

    public Student() {
    }

    public Student(Integer userId, String name, String department, String major, 
                  String className, Integer teacherId, float score, String skills) {
        this.userId = userId;
        this.name = name;
        this.department = department;
        this.major = major;
        this.className = className;
        this.teacherId = teacherId;
        this.score = score;
        this.skills = skills;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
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

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public float getScore() {
        return score;
    }

    public void setScore(float score) {
        this.score = score;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }
} 