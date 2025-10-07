package example.学生住宿管理;

public class 调换宿舍 {
    public static void main(String[] args) {
        StudentRoomDatabase studentRoomDatabase = new StudentRoomDatabase();
        if (studentRoomDatabase.changeStudentRoom(1, 102)) {
            System.out.println("调换学生宿舍成功。");
        } else {
            System.out.println("调换宿舍失败。");
        }
    }
}

