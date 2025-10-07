package entity;

public class Teacher extends User {
    private String teacherId;    // 教师工号
    private String college;      // 所属学院
    private String title;        // 职称

    public Teacher() {
        super();
    }

    public Teacher(String id, String username, String password, String name,
                  String teacherId, String college, String title) {
        super(id, username, password, "teacher", name);
        this.teacherId = teacherId;
        this.college = college;
        this.title = title;
    }

    // Getters and Setters
    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
} 