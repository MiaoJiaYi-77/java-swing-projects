package com.sturoommanagement;

public class DeleteStudentRoom {
    public static void main(String[] args) {
        StudentRoomDAO studentRoomDAO = new StudentRoomDAO();
        if (studentRoomDAO.deleteStudentRoom(1)) {
            System.out.println("成功删除学生住宿信息。");
        } else {
            System.out.println("删除学生住宿信息失败。");
        }
    }
}

