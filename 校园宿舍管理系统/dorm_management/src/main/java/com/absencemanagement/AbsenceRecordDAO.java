package com.absencemanagement;

import com.example.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AbsenceRecordDAO {

    // 添加缺勤记录
    public boolean addAbsenceRecord(int studentId, String absenceDate) {
        String sql = "INSERT INTO absence_records (student_id, absence_date) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, absenceDate);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 删除缺勤记录
    public boolean deleteAbsenceRecord(int id) {
        String sql = "DELETE FROM absence_records WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 更新缺勤记录
    public boolean updateAbsenceRecord(int id, int studentId, String absenceDate) {
        String sql = "UPDATE absence_records SET student_id = ?, absence_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, absenceDate);
            pstmt.setInt(3, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 查看缺勤记录
    public AbsenceRecord findAbsenceRecord(int id) {
        String sql = "SELECT * FROM absence_records WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                AbsenceRecord record = new AbsenceRecord();
                record.setId(rs.getInt("id"));
                record.setStudentId(rs.getInt("student_id"));
                record.setAbsenceDate(rs.getString("absence_date"));
                return record;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

