package com.buildInfomanagement;

import com.example.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DormitoryDAO {
    public boolean addDormitory(Dormitory dormitory) {
        String sql = "INSERT INTO dormitory (name, location, total_rooms, available_rooms) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dormitory.getName());
            pstmt.setString(2, dormitory.getLocation());
            pstmt.setInt(3, dormitory.getTotalRooms());
            pstmt.setInt(4, dormitory.getAvailableRooms());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDormitory(String name) {
        String sql = "DELETE FROM dormitory WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Dormitory findDormitory(String name) {
        String sql = "SELECT * FROM dormitory WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Dormitory dormitory = new Dormitory();
                dormitory.setId(rs.getInt("id"));
                dormitory.setName(rs.getString("name"));
                dormitory.setLocation(rs.getString("location"));
                dormitory.setTotalRooms(rs.getInt("total_rooms"));
                dormitory.setAvailableRooms(rs.getInt("available_rooms"));
                return dormitory;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateDormitory(Dormitory dormitory) {
        String sql = "UPDATE dormitory SET location = ?, total_rooms = ?, available_rooms = ? WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dormitory.getLocation());
            pstmt.setInt(2, dormitory.getTotalRooms());
            pstmt.setInt(3, dormitory.getAvailableRooms());
            pstmt.setString(4, dormitory.getName());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Dormitory> getAllDormitories() {
        String sql = "SELECT * FROM dormitory";
        List<Dormitory> dormitories = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Dormitory dormitory = new Dormitory();
                dormitory.setId(rs.getInt("id"));
                dormitory.setName(rs.getString("name"));
                dormitory.setLocation(rs.getString("location"));
                dormitory.setTotalRooms(rs.getInt("total_rooms"));
                dormitory.setAvailableRooms(rs.getInt("available_rooms"));
                dormitories.add(dormitory);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dormitories;
    }
}

