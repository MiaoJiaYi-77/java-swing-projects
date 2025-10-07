package accommodation;

public class Delete {
    public static void main(String[] args) {
        AccommodationDatabase studentAccommodationDatabase = new AccommodationDatabase();
        if (studentAccommodationDatabase.deleteStudentRoom(1)) {
            System.out.println("删除学生住宿信息成功。");
        } else {
            System.out.println("删除学生住宿信息失败。");
        }
    }
}

