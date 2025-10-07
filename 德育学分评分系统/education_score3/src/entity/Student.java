package entity;

public class Student extends User {
    private String studentId;
    private String className;
    private double baseScore;      // 基础分
    private double examScore;      // 考察分
    private double bonusScore;     // 加分
    private double deductScore;    // 扣分
    private double totalScore;     // 总分
    private int classRank;         // 班级排名
    private int gradeRank;         // 年级排名

    public Student() {
        super();
    }

    public Student(int id, String username, String password, String name, 
                  String studentId, String className) {
        super(id, username, password, name, 1);  // role = 1 表示学生
        this.studentId = studentId;
        this.className = className;
    }

    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public double getBaseScore() {
        return baseScore;
    }

    public void setBaseScore(double baseScore) {
        this.baseScore = baseScore;
    }

    public double getExamScore() {
        return examScore;
    }

    public void setExamScore(double examScore) {
        this.examScore = examScore;
    }

    public double getBonusScore() {
        return bonusScore;
    }

    public void setBonusScore(double bonusScore) {
        this.bonusScore = bonusScore;
    }

    public double getDeductScore() {
        return deductScore;
    }

    public void setDeductScore(double deductScore) {
        this.deductScore = deductScore;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public int getClassRank() {
        return classRank;
    }

    public void setClassRank(int classRank) {
        this.classRank = classRank;
    }

    public int getGradeRank() {
        return gradeRank;
    }

    public void setGradeRank(int gradeRank) {
        this.gradeRank = gradeRank;
    }
} 