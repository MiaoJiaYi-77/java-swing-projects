package accommodation;

public class Assignment {
    public static void main(String[] args) {
        AccommodationDatabase studentAccommodationDatabase = new AccommodationDatabase();
        if (studentAccommodationDatabase.assignRoomToStudent(1, 101)) {
            System.out.println("分配宿舍成功。");
        } else {
            System.out.println("分配宿舍失败。");
        }
    }
}

