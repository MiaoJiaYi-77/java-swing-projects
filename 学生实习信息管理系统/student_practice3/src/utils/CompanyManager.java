package utils;

import entity.Company;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompanyManager {
    
    // 添加企业
    public static boolean addCompany(Company company) {
        String sql = "INSERT INTO companies (user_id, name, address, description) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, company.getUserId());
            pstmt.setString(2, company.getName());
            pstmt.setString(3, company.getAddress());
            pstmt.setString(4, company.getDescription());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新企业信息
    public static boolean updateCompany(Company company) {
        String sql = "UPDATE companies SET name = ?, address = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, company.getName());
            pstmt.setString(2, company.getAddress());
            pstmt.setString(3, company.getDescription());
            pstmt.setInt(4, company.getId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除企业
    public static boolean deleteCompany(int companyId) {
        String sql = "DELETE FROM companies WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, companyId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取所有企业
    public static List<Company> getAllCompanies() {
        List<Company> companies = new ArrayList<>();
        String sql = "SELECT * FROM companies";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                companies.add(createCompanyFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return companies;
    }
    
    // 按ID获取企业
    public static Company getCompanyById(int companyId) {
        String sql = "SELECT * FROM companies WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, companyId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createCompanyFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 搜索企业
    public static List<Company> searchCompanies(String keyword) {
        List<Company> companies = new ArrayList<>();
        String sql = "SELECT * FROM companies WHERE name LIKE ? OR address LIKE ? OR description LIKE ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                companies.add(createCompanyFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return companies;
    }
    
    // 从ResultSet创建Company对象
    private static Company createCompanyFromResultSet(ResultSet rs) throws SQLException {
        Company company = new Company();
        company.setId(rs.getInt("id"));
        company.setUserId(rs.getInt("user_id"));
        company.setName(rs.getString("name"));
        company.setAddress(rs.getString("address"));
        company.setDescription(rs.getString("description"));
        return company;
    }
} 