package accommodation;

public class Change {
    public static void main(String[] args) {
        AccommodationDatabase studentAccommodationDatabase = new AccommodationDatabase();
        if (studentAccommodationDatabase.changeStudentRoom(1, 102)) {
            System.out.println("调换学生宿舍成功。");
        } else {
            System.out.println("调换宿舍失败。");
        }
    }
}

