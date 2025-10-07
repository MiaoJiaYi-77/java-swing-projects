package dao.impl;

import dao.CreditStandardDao;
import entity.CreditStandard;
import util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditStandardDaoImpl implements CreditStandardDao {
    @Override
    public boolean addStandard(CreditStandard standard) {
        String sql = "INSERT INTO credit_standards (id, type, name, description, max_credits) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, standard.getId());
            pstmt.setString(2, standard.getType());
            pstmt.setString(3, standard.getName());
            pstmt.setString(4, standard.getDescription());
            pstmt.setDouble(5, standard.getMaxCredits());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateStandard(CreditStandard standard) {
        String sql = "UPDATE credit_standards SET type = ?, name = ?, description = ?, max_credits = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, standard.getType());
            pstmt.setString(2, standard.getName());
            pstmt.setString(3, standard.getDescription());
            pstmt.setDouble(4, standard.getMaxCredits());
            pstmt.setString(5, standard.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteStandard(String standardId) {
        String sql = "DELETE FROM credit_standards WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, standardId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public CreditStandard getStandardById(String standardId) {
        String sql = "SELECT * FROM credit_standards WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, standardId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractStandardFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<CreditStandard> getStandardsByType(String type) {
        List<CreditStandard> standards = new ArrayList<>();
        String sql = "SELECT * FROM credit_standards WHERE type = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, type);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    standards.add(extractStandardFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return standards;
    }

    @Override
    public List<CreditStandard> getAllStandards() {
        List<CreditStandard> standards = new ArrayList<>();
        String sql = "SELECT * FROM credit_standards";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                standards.add(extractStandardFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return standards;
    }

    private CreditStandard extractStandardFromResultSet(ResultSet rs) throws SQLException {
        CreditStandard standard = new CreditStandard();
        standard.setId(rs.getString("id"));
        standard.setType(rs.getString("type"));
        standard.setName(rs.getString("name"));
        standard.setDescription(rs.getString("description"));
        standard.setMaxCredits(rs.getDouble("max_credits"));
        standard.setCreatedAt(rs.getTimestamp("created_at"));
        return standard;
    }
} 