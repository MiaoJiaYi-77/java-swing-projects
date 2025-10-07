package utils;

import entity.Internship;
import entity.Application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InternshipManager {
    
    // 发布实习职位
    public static boolean publishInternship(Internship internship) {
        String sql = "INSERT INTO internships (company_id, position, requirements, quota, post_date, deadline, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, internship.getCompanyId());
            pstmt.setString(2, internship.getPosition());
            pstmt.setString(3, internship.getRequirements());
            pstmt.setInt(4, internship.getQuota());
            pstmt.setDate(5, new java.sql.Date(internship.getPostDate().getTime()));
            pstmt.setDate(6, new java.sql.Date(internship.getDeadline().getTime()));
            pstmt.setString(7, internship.getStatus());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取所有开放的实习职位
    public static List<Internship> getAllOpenInternships() {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                     "JOIN companies c ON i.company_id = c.id " +
                     "WHERE i.status = '开放' AND i.deadline >= CURDATE() " +
                     "ORDER BY i.post_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Internship internship = new Internship();
                internship.setId(rs.getInt("id"));
                internship.setCompanyId(rs.getInt("company_id"));
                internship.setPosition(rs.getString("position"));
                internship.setRequirements(rs.getString("requirements"));
                internship.setQuota(rs.getInt("quota"));
                internship.setPostDate(rs.getDate("post_date"));
                internship.setDeadline(rs.getDate("deadline"));
                internship.setStatus(rs.getString("status"));
                internship.setCompanyName(rs.getString("company_name"));
                
                internships.add(internship);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return internships;
    }
    
    // 获取企业发布的实习职位
    public static List<Internship> getCompanyInternships(int companyId) {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                     "JOIN companies c ON i.company_id = c.id " +
                     "WHERE i.company_id = ? " +
                     "ORDER BY i.post_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, companyId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Internship internship = new Internship();
                internship.setId(rs.getInt("id"));
                internship.setCompanyId(rs.getInt("company_id"));
                internship.setPosition(rs.getString("position"));
                internship.setRequirements(rs.getString("requirements"));
                internship.setQuota(rs.getInt("quota"));
                internship.setPostDate(rs.getDate("post_date"));
                internship.setDeadline(rs.getDate("deadline"));
                internship.setStatus(rs.getString("status"));
                internship.setCompanyName(rs.getString("company_name"));
                
                internships.add(internship);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return internships;
    }
    
    // 获取实习职位详情
    public static Internship getInternshipById(int internshipId) {
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                     "JOIN companies c ON i.company_id = c.id " +
                     "WHERE i.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, internshipId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Internship internship = new Internship();
                internship.setId(rs.getInt("id"));
                internship.setCompanyId(rs.getInt("company_id"));
                internship.setPosition(rs.getString("position"));
                internship.setRequirements(rs.getString("requirements"));
                internship.setQuota(rs.getInt("quota"));
                internship.setPostDate(rs.getDate("post_date"));
                internship.setDeadline(rs.getDate("deadline"));
                internship.setStatus(rs.getString("status"));
                internship.setCompanyName(rs.getString("company_name"));
                
                return internship;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 更新实习职位状态
    public static boolean updateInternshipStatus(int internshipId, String status) {
        String sql = "UPDATE internships SET status = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, internshipId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 学生申请实习职位
    public static boolean applyForInternship(int studentId, int internshipId) {
        // 检查是否已经申请过
        if (hasApplied(studentId, internshipId)) {
            return false;
        }
        
        String sql = "INSERT INTO applications (student_id, internship_id, status, apply_date) " +
                     "VALUES (?, ?, '待处理', CURDATE())";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, internshipId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 检查学生是否已申请该职位
    private static boolean hasApplied(int studentId, int internshipId) {
        String sql = "SELECT COUNT(*) FROM applications WHERE student_id = ? AND internship_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, internshipId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    // 获取学生的申请列表
    public static List<Application> getStudentApplications(int studentId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.*, i.position, c.name as company_name FROM applications a " +
                     "JOIN internships i ON a.internship_id = i.id " +
                     "JOIN companies c ON i.company_id = c.id " +
                     "WHERE a.student_id = ? " +
                     "ORDER BY a.apply_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Application application = new Application();
                application.setId(rs.getInt("id"));
                application.setStudentId(rs.getInt("student_id"));
                application.setInternshipId(rs.getInt("internship_id"));
                application.setStatus(rs.getString("status"));
                application.setApplyDate(rs.getDate("apply_date"));
                application.setPosition(rs.getString("position"));
                application.setCompanyName(rs.getString("company_name"));
                
                applications.add(application);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    // 获取企业收到的申请列表
    public static List<Application> getCompanyApplications(int companyId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.*, s.name as student_name, i.position FROM applications a " +
                     "JOIN students s ON a.student_id = s.id " +
                     "JOIN internships i ON a.internship_id = i.id " +
                     "WHERE i.company_id = ? " +
                     "ORDER BY a.apply_date DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, companyId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Application application = new Application();
                application.setId(rs.getInt("id"));
                application.setStudentId(rs.getInt("student_id"));
                application.setInternshipId(rs.getInt("internship_id"));
                application.setStatus(rs.getString("status"));
                application.setApplyDate(rs.getDate("apply_date"));
                application.setStudentName(rs.getString("student_name"));
                application.setPosition(rs.getString("position"));
                
                applications.add(application);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    // 处理申请（通过/拒绝）
    public static boolean processApplication(int applicationId, String status) {
        String sql = "UPDATE applications SET status = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, applicationId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 添加实习职位
    public static boolean addInternship(Internship internship) {
        String sql = "INSERT INTO internships (company_id, position, requirements, quota, post_date, deadline, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, internship.getCompanyId());
            pstmt.setString(2, internship.getPosition());
            pstmt.setString(3, internship.getRequirements());
            pstmt.setInt(4, internship.getQuota());
            pstmt.setDate(5, new java.sql.Date(internship.getPostDate().getTime()));
            if (internship.getDeadline() != null) {
                pstmt.setDate(6, new java.sql.Date(internship.getDeadline().getTime()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }
            pstmt.setString(7, internship.getStatus());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新实习职位
    public static boolean updateInternship(Internship internship) {
        String sql = "UPDATE internships SET position = ?, requirements = ?, quota = ?, " +
                    "deadline = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, internship.getPosition());
            pstmt.setString(2, internship.getRequirements());
            pstmt.setInt(3, internship.getQuota());
            if (internship.getDeadline() != null) {
                pstmt.setDate(4, new java.sql.Date(internship.getDeadline().getTime()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            pstmt.setString(5, internship.getStatus());
            pstmt.setInt(6, internship.getId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除实习职位
    public static boolean deleteInternship(int internshipId) {
        String sql = "DELETE FROM internships WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, internshipId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取所有实习职位
    public static List<Internship> getAllInternships() {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                    "JOIN companies c ON i.company_id = c.id";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                internships.add(createInternshipFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return internships;
    }
    
    // 搜索实习职位
    public static List<Internship> searchInternships(String keyword) {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                    "JOIN companies c ON i.company_id = c.id " +
                    "WHERE i.position LIKE ? OR i.requirements LIKE ? OR c.name LIKE ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                internships.add(createInternshipFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return internships;
    }
    
    // 按状态获取实习职位
    public static List<Internship> getInternshipsByStatus(String status) {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT i.*, c.name as company_name FROM internships i " +
                    "JOIN companies c ON i.company_id = c.id WHERE i.status = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                internships.add(createInternshipFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return internships;
    }
    
    // 获取所有企业名称
    public static String[] getAllCompanyNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM companies ORDER BY name";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return names.toArray(new String[0]);
    }
    
    // 根据企业名称获取ID
    public static int getCompanyIdByName(String name) {
        String sql = "SELECT id FROM companies WHERE name = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("id");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    // 从ResultSet创建Internship对象
    private static Internship createInternshipFromResultSet(ResultSet rs) throws SQLException {
        Internship internship = new Internship();
        internship.setId(rs.getInt("id"));
        internship.setCompanyId(rs.getInt("company_id"));
        internship.setPosition(rs.getString("position"));
        internship.setRequirements(rs.getString("requirements"));
        internship.setQuota(rs.getInt("quota"));
        internship.setPostDate(rs.getDate("post_date"));
        internship.setDeadline(rs.getDate("deadline"));
        internship.setStatus(rs.getString("status"));
        internship.setCompanyName(rs.getString("company_name"));
        return internship;
    }
} 