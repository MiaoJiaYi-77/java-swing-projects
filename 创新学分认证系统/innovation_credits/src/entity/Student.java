package entity;

public class Student extends User {
    private String studentId;      // 学号
    private String college;        // 学院
    private String grade;          // 年级
    private String teacherId;      // 导师ID

    public Student() {
        super();
    }

    public Student(String id, String username, String password, String name,
                  String studentId, String college, String grade, String teacherId) {
        super(id, username, password, "student", name);
        this.studentId = studentId;
        this.college = college;
        this.grade = grade;
        this.teacherId = teacherId;
    }

    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }
} 