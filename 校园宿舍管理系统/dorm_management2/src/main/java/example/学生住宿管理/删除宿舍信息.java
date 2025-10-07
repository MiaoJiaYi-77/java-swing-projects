package example.学生住宿管理;

public class 删除宿舍信息 {
    public static void main(String[] args) {
        StudentRoomDatabase studentRoomDatabase = new StudentRoomDatabase();
        if (studentRoomDatabase.deleteStudentRoom(1)) {
            System.out.println("删除学生住宿信息成功。");
        } else {
            System.out.println("删除学生住宿信息失败。");
        }
    }
}

