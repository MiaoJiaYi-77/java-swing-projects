package com.sturoommanagement;

import com.example.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRoomDAO {
    public boolean assignRoomToStudent(int studentId, int roomId) {
        String sql = "INSERT INTO student_room (student_id, room_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setInt(2, roomId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean changeStudentRoom(int studentId, int newRoomId) {
        String sql = "UPDATE student_room SET room_id = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newRoomId);
            pstmt.setInt(2, studentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudentRoom(int studentId) {
        String sql = "DELETE FROM student_room WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<StudentRoom> getAllStudentRooms() {
        List<StudentRoom> studentRooms = new ArrayList<>();
        String sql = "SELECT * FROM student_room";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                StudentRoom studentRoom = new StudentRoom();
                studentRoom.setStudentId(rs.getInt("student_id"));
                studentRoom.setRoomId(rs.getInt("room_id"));
                studentRooms.add(studentRoom);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return studentRooms;
    }
}
