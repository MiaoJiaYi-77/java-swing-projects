package dao;

import model.CreditStandard;
import util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditStandardDao {
    
    // 获取所有认证标准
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
    
    // 根据类别获取认证标准
    public List<CreditStandard> getStandardsByCategory(String category) {
        List<CreditStandard> standards = new ArrayList<>();
        String sql = "SELECT * FROM credit_standards WHERE category = ? ORDER BY item_name";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                standards.add(extractStandardFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return standards;
    }
    
    // 获取所有类别
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM credit_standards ORDER BY category";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return categories;
    }
    
    // 根据ID获取认证标准
    public CreditStandard getStandardById(int standardId) {
        String sql = "SELECT * FROM credit_standards WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, standardId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractStandardFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 添加认证标准
    public boolean addStandard(CreditStandard standard) {
        String sql = "INSERT INTO credit_standards (category, item_name, max_score, description) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, standard.getCategory());
            pstmt.setString(2, standard.getItemName());
            pstmt.setDouble(3, standard.getMaxScore());
            pstmt.setString(4, standard.getDescription());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新认证标准
    public boolean updateStandard(CreditStandard standard) {
        String sql = "UPDATE credit_standards SET category = ?, item_name = ?, max_score = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, standard.getCategory());
            pstmt.setString(2, standard.getItemName());
            pstmt.setDouble(3, standard.getMaxScore());
            pstmt.setString(4, standard.getDescription());
            pstmt.setInt(5, standard.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除认证标准
    public boolean deleteStandard(int standardId) {
        String sql = "DELETE FROM credit_standards WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, standardId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 从ResultSet中提取认证标准信息
    private CreditStandard extractStandardFromResultSet(ResultSet rs) throws SQLException {
        CreditStandard standard = new CreditStandard();
        standard.setId(rs.getInt("id"));
        standard.setCategory(rs.getString("category"));
        standard.setItemName(rs.getString("item_name"));
        standard.setMaxScore(rs.getDouble("max_score"));
        standard.setDescription(rs.getString("description"));
        return standard;
    }
} 