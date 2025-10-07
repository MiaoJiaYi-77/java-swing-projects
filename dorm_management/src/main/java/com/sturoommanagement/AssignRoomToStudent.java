package com.sturoommanagement;

public class AssignRoomToStudent {
    public static void main(String[] args) {
        StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
        if (studentRoomDAO.assignRoomToStudent(1, 101)) {
            System.out.println("成功为学生分配宿舍。");
        } else {
            System.out.println("分配宿舍失败。");
        }
    }
}

