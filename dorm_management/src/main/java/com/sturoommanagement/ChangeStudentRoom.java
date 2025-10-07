package com.sturoommanagement;

public class ChangeStudentRoom {
    public static void main(String[] args) {
        StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
        if (studentRoomDAO.changeStudentRoom(1, 102)) {
            System.out.println("成功调换学生宿舍。");
        } else {
            System.out.println("调换宿舍失败。");
        }
    }
}

