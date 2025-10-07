package example.宿舍信息管理;

import example.管理员登陆.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDatabase {
    public boolean addRoom(Room room) {
        String sql = "INSERT INTO room (dormitory_id, room_number, capacity) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, room.getDormitoryId());
            pstmt.setString(2, room.getRoomNumber());
            pstmt.setInt(3, room.getCapacity());

            if (!isDormitoryIdExist(conn, room.getDormitoryId())) {
                System.out.println("Error: Dormitory ID does not exist.");
                return false;
            }

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isDormitoryIdExist(Connection conn, int dormitoryId) throws SQLException {
        String checkSql = "SELECT id FROM dormitory WHERE id = ?";
        try (PreparedStatement checkPstmt = conn.prepareStatement(checkSql)) {
            checkPstmt.setInt(1, dormitoryId);
            try (ResultSet rs = checkPstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM room WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Room findRoom(String roomNumber) {
        String sql = "SELECT * FROM room WHERE room_number = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setDormitoryId(rs.getInt("dormitory_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setCapacity(rs.getInt("capacity"));
                return room;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateRoom(Room room) {
        String sql = "UPDATE room SET dormitory_id = ?, room_number = ?, capacity = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, room.getDormitoryId());
            pstmt.setString(2, room.getRoomNumber());
            pstmt.setInt(3, room.getCapacity());
            pstmt.setInt(4, room.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM room";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setDormitoryId(rs.getInt("dormitory_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setCapacity(rs.getInt("capacity"));
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }
}
