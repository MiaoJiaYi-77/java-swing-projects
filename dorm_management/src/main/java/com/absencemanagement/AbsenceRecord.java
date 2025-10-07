package com.absencemanagement;
public class AbsenceRecord {
    private int id;
    private int studentId;
    private String absenceDate;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getAbsenceDate() {
        return absenceDate;
    }

    public void setAbsenceDate(String absenceDate) {
        this.absenceDate = absenceDate;
    }
    @Override
    public String toString() {
        return "ID: " + id + "\n" +
                "学生ID: " + studentId + "\n" +
                "缺勤日期: " + absenceDate;
    }


}

