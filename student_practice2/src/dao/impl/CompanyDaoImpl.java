package dao.impl;

import dao.CompanyDao;
import entity.Company;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CompanyDao实现类
 */
public class CompanyDaoImpl implements CompanyDao {

    @Override
    public int add(Company company) {
        String sql = "INSERT INTO company (user_id, name, description, address, contact, phone, email, website) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, company.getUserId());
            pstmt.setString(2, company.getName());
            pstmt.setString(3, company.getDescription());
            pstmt.setString(4, company.getAddress());
            pstmt.setString(5, company.getContact());
            pstmt.setString(6, company.getPhone());
            pstmt.setString(7, company.getEmail());
            pstmt.setString(8, company.getWebsite());
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM company WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public int update(Company company) {
        String sql = "UPDATE company SET name = ?, description = ?, address = ?, contact = ?, " +
                    "phone = ?, email = ?, website = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, company.getName());
            pstmt.setString(2, company.getDescription());
            pstmt.setString(3, company.getAddress());
            pstmt.setString(4, company.getContact());
            pstmt.setString(5, company.getPhone());
            pstmt.setString(6, company.getEmail());
            pstmt.setString(7, company.getWebsite());
            pstmt.setInt(8, company.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Company findById(int id) {
        String sql = "SELECT * FROM company WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createCompany(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public Company findByUserId(int userId) {
        String sql = "SELECT * FROM company WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createCompany(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Company> findAll() {
        String sql = "SELECT * FROM company";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Company> companies = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                companies.add(createCompany(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return companies;
    }
    
    /**
     * 从ResultSet创建Company对象
     */
    private Company createCompany(ResultSet rs) throws SQLException {
        Company company = new Company();
        company.setId(rs.getInt("id"));
        company.setUserId(rs.getInt("user_id"));
        company.setName(rs.getString("name"));
        company.setDescription(rs.getString("description"));
        company.setAddress(rs.getString("address"));
        company.setContact(rs.getString("contact"));
        company.setPhone(rs.getString("phone"));
        company.setEmail(rs.getString("email"));
        company.setWebsite(rs.getString("website"));
        return company;
    }
} 