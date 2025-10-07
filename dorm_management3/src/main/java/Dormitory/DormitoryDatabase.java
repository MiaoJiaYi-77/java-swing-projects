package Dormitory;

import log.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DormitoryDatabase {
    public boolean addDormitory(Dormitory dormitory) {
        String sql = "INSERT INTO dormitory (name, location, rooms) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dormitory.getName());
            pstmt.setString(2, dormitory.getLocation());
            pstmt.setInt(3, dormitory.getTotalRooms());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    public boolean updateDormitory(Dormitory dormitory) {
        String sql = "UPDATE dormitory SET location = ?, rooms = ? WHERE name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dormitory.getLocation());
            pstmt.setInt(2, dormitory.getTotalRooms());
            pstmt.setString(3, dormitory.getName());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    public List<Dormitory> getAllDormitories() {
        String sql = "SELECT * FROM dormitory";
        List<Dormitory> dormitories = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Dormitory dormitory = new Dormitory();
                dormitory.setId(rs.getInt("id"));
                dormitory.setName(rs.getString("name"));
                dormitory.setLocation(rs.getString("location"));
                dormitory.setTotalRooms(rs.getInt("rooms"));
                dormitories.add(dormitory);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dormitories;
    }
}

