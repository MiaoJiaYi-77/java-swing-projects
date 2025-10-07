package example.学生住宿管理;

public class 分配宿舍 {
    public static void main(String[] args) {
        StudentRoomDatabase studentRoomDatabase = new StudentRoomDatabase();
        if (studentRoomDatabase.assignRoomToStudent(1, 101)) {
            System.out.println("分配宿舍成功。");
        } else {
            System.out.println("分配宿舍失败。");
        }
    }
}

