package dao;

import model.CreditApplication;
import model.User;
import util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditApplicationDao {
    
    // 获取所有学分申请记录
    public List<CreditApplication> getAllApplications() {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT ca.*, " +
                    "s.name as student_name, s.student_id as student_number, s.college as student_college, " +
                    "t.name as teacher_name, " +
                    "cs.category, cs.item_name, cs.max_score " +
                    "FROM credit_applications ca " +
                    "JOIN users s ON ca.student_id = s.id " +
                    "JOIN users t ON ca.teacher_id = t.id " +
                    "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                    "ORDER BY ca.created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                applications.add(extractApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    // 根据状态筛选
    public List<CreditApplication> getApplicationsByStatus(String status) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT ca.*, " +
                    "s.name as student_name, s.student_id as student_number, s.college as student_college, " +
                    "t.name as teacher_name, " +
                    "cs.category, cs.item_name, cs.max_score " +
                    "FROM credit_applications ca " +
                    "JOIN users s ON ca.student_id = s.id " +
                    "JOIN users t ON ca.teacher_id = t.id " +
                    "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                    "WHERE ca.status = ? " +
                    "ORDER BY ca.created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                applications.add(extractApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    // 根据成绩等级筛选
    public List<CreditApplication> getApplicationsByGrade(String grade) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT ca.*, " +
                    "s.name as student_name, s.student_id as student_number, s.college as student_college, " +
                    "t.name as teacher_name, " +
                    "cs.category, cs.item_name, cs.max_score " +
                    "FROM credit_applications ca " +
                    "JOIN users s ON ca.student_id = s.id " +
                    "JOIN users t ON ca.teacher_id = t.id " +
                    "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                    "WHERE ca.approved_score IS NOT NULL " +
                    "AND CASE " +
                    "    WHEN ca.approved_score >= 4 THEN '优秀' " +
                    "    WHEN ca.approved_score >= 3 THEN '良好' " +
                    "    WHEN ca.approved_score >= 2 THEN '中等' " +
                    "    WHEN ca.approved_score >= 1 THEN '及格' " +
                    "    ELSE '不及格' " +
                    "END = ? " +
                    "ORDER BY ca.created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, grade);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                applications.add(extractApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    /**
     * 获取教师名下的学分申请
     * @param teacherId 教师ID
     * @param searchType 搜索类型（学号、姓名、学院）
     * @param searchValue 搜索值
     * @param status 状态筛选
     * @return 申请列表
     */
    public List<CreditApplication> getTeacherApplications(int teacherId, String searchType, 
                                                        String searchValue, String status) {
        List<CreditApplication> applications = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT ca.*, " +
            "s.name as student_name, s.student_id as student_number, s.college as student_college, " +
            "t.name as teacher_name, " +
            "cs.category, cs.item_name, cs.max_score " +
            "FROM credit_applications ca " +
            "JOIN users s ON ca.student_id = s.id " +
            "JOIN users t ON ca.teacher_id = t.id " +
            "JOIN credit_standards cs ON ca.standard_id = cs.id " +
            "WHERE ca.teacher_id = ?"
        );
        
        // 添加搜索条件
        if (searchValue != null && !searchValue.isEmpty()) {
            switch (searchType) {
                case "学号":
                    sql.append(" AND s.student_id LIKE ?");
                    break;
                case "姓名":
                    sql.append(" AND s.name LIKE ?");
                    break;
                case "学院":
                    sql.append(" AND s.college LIKE ?");
                    break;
            }
        }
        
        // 添加状态筛选
        if (status != null && !status.isEmpty()) {
            sql.append(" AND ca.status = ?");
        }
        
        sql.append(" ORDER BY ca.created_at DESC");
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, teacherId);
            
            if (searchValue != null && !searchValue.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchValue + "%");
            }
            
            if (status != null && !status.isEmpty()) {
                pstmt.setString(paramIndex, status);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                applications.add(extractApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    /**
     * 根据详细信息获取申请
     * @param studentNumber 学号
     * @param category 类别
     * @param itemName 项目名称
     * @return 申请信息
     */
    public CreditApplication getApplicationByDetails(String studentNumber, String category, String itemName) {
        String sql = "SELECT ca.*, " +
                    "s.name as student_name, s.student_id as student_number, s.college as student_college, " +
                    "t.name as teacher_name, " +
                    "cs.category, cs.item_name, cs.max_score " +
                    "FROM credit_applications ca " +
                    "JOIN users s ON ca.student_id = s.id " +
                    "JOIN users t ON ca.teacher_id = t.id " +
                    "JOIN credit_standards cs ON ca.standard_id = cs.id " +
                    "WHERE s.student_id = ? AND cs.category = ? AND cs.item_name = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentNumber);
            pstmt.setString(2, category);
            pstmt.setString(3, itemName);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractApplication(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 更新申请信息
     * @param application 申请对象
     * @return 更新是否成功
     */
    public boolean updateApplication(CreditApplication application) {
        String sql = "UPDATE credit_applications " +
                    "SET approved_score = ?, status = ?, feedback = ?, grade = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, application.getApprovedScore());
            pstmt.setString(2, application.getStatus());
            pstmt.setString(3, application.getFeedback());
            pstmt.setString(4, application.getGrade());
            pstmt.setInt(5, application.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 从ResultSet提取学分申请信息
    private CreditApplication extractApplication(ResultSet rs) throws SQLException {
        CreditApplication app = new CreditApplication();
        app.setId(rs.getInt("id"));
        app.setStudentId(rs.getInt("student_id"));
        app.setTeacherId(rs.getInt("teacher_id"));
        app.setStandardId(rs.getInt("standard_id"));
        app.setAppliedScore(rs.getDouble("applied_score"));
        app.setApprovedScore(rs.getDouble("approved_score"));
        app.setContent(rs.getString("content"));
        app.setMaterialsPath(rs.getString("materials_path"));
        app.setStatus(rs.getString("status"));
        app.setFeedback(rs.getString("feedback"));
        app.setCreatedAt(rs.getTimestamp("created_at"));
        app.setUpdatedAt(rs.getTimestamp("updated_at"));
        app.setGrade(rs.getString("grade"));
        
        // 额外信息
        app.setStudentName(rs.getString("student_name"));
        app.setStudentNumber(rs.getString("student_number"));
        app.setStudentCollege(rs.getString("student_college"));
        app.setTeacherName(rs.getString("teacher_name"));
        app.setCategory(rs.getString("category"));
        app.setItemName(rs.getString("item_name"));
        app.setMaxScore(rs.getDouble("max_score"));
        
        return app;
    }
    
    // 创建学分申请
    public boolean createApplication(CreditApplication application) {
        String sql = "INSERT INTO credit_applications (student_id, teacher_id, standard_id, " +
                    "applied_score, content, materials_path, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 'pending')";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, application.getStudentId());
            pstmt.setInt(2, application.getTeacherId());
            pstmt.setInt(3, application.getStandardId());
            pstmt.setDouble(4, application.getAppliedScore());
            pstmt.setString(5, application.getContent());
            pstmt.setString(6, application.getMaterialsPath());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        application.setId(rs.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    // 获取学生的导师
    public User getStudentTeacher(int studentId) {
        String sql = "SELECT u.* FROM users u " +
                    "JOIN student_teacher st ON u.id = st.teacher_id " +
                    "WHERE st.student_id = ? AND u.role = 'teacher'";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User teacher = new User();
                teacher.setId(rs.getInt("id"));
                teacher.setUsername(rs.getString("username"));
                teacher.setName(rs.getString("name"));
                teacher.setCollege(rs.getString("college"));
                teacher.setStudentId(rs.getString("student_id"));
                return teacher;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
} 