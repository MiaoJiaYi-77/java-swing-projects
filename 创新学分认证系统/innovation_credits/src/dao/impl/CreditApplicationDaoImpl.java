package dao.impl;

import dao.CreditApplicationDao;
import entity.CreditApplication;
import util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditApplicationDaoImpl implements CreditApplicationDao {
    @Override
    public boolean addApplication(CreditApplication application) {
        String sql = "INSERT INTO credit_applications (id, student_id, teacher_id, type, project, " +
                    "content, applied_credits, materials, apply_date, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, application.getId());
            pstmt.setString(2, application.getStudentId());
            pstmt.setString(3, application.getTeacherId());
            pstmt.setString(4, application.getType());
            pstmt.setString(5, application.getProject());
            pstmt.setString(6, application.getContent());
            pstmt.setDouble(7, application.getAppliedCredits());
            pstmt.setString(8, application.getMaterials());
            pstmt.setTimestamp(9, new Timestamp(application.getApplyDate().getTime()));
            pstmt.setString(10, application.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateApplication(CreditApplication application) {
        String sql = "UPDATE credit_applications SET student_id = ?, teacher_id = ?, type = ?, " +
                    "project = ?, content = ?, applied_credits = ?, approved_credits = ?, " +
                    "grade = ?, status = ?, comment = ?, materials = ?, apply_date = ?, " +
                    "review_date = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, application.getStudentId());
            pstmt.setString(2, application.getTeacherId());
            pstmt.setString(3, application.getType());
            pstmt.setString(4, application.getProject());
            pstmt.setString(5, application.getContent());
            pstmt.setDouble(6, application.getAppliedCredits());
            
            // 处理 approved_credits 可能为 null 的情况
            if (application.getApprovedCredits() != null) {
                pstmt.setDouble(7, application.getApprovedCredits());
            } else {
                pstmt.setNull(7, Types.DOUBLE);
            }
            
            pstmt.setString(8, application.getGrade());
            pstmt.setString(9, application.getStatus());
            pstmt.setString(10, application.getComment());
            pstmt.setString(11, application.getMaterials());
            pstmt.setTimestamp(12, new Timestamp(application.getApplyDate().getTime()));
            
            // 处理 review_date 可能为 null 的情况
            if (application.getReviewDate() != null) {
                pstmt.setTimestamp(13, new Timestamp(application.getReviewDate().getTime()));
            } else {
                pstmt.setNull(13, Types.TIMESTAMP);
            }
            
            pstmt.setString(14, application.getId());
            
            // 打印 SQL 语句和参数，用于调试
            System.out.println("Executing SQL: " + sql);
            System.out.println("Application ID: " + application.getId());
            System.out.println("Status: " + application.getStatus());
            System.out.println("Approved Credits: " + application.getApprovedCredits());
            System.out.println("Review Date: " + application.getReviewDate());
            
            int result = pstmt.executeUpdate();
            System.out.println("Update result: " + result);
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteApplication(String applicationId) {
        String sql = "DELETE FROM credit_applications WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, applicationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public CreditApplication getApplicationById(String applicationId) {
        String sql = "SELECT * FROM credit_applications WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, applicationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractApplicationFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<CreditApplication> getApplicationsByStudentId(String studentId) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getApplicationsByTeacherId(String teacherId) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE teacher_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, teacherId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getApplicationsByStatus(String status) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE status = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getApplicationsByGrade(String grade) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE grade = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, grade);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getAllApplications() {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                applications.add(extractApplicationFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public boolean reviewApplication(String applicationId, double approvedCredits, 
                                   String grade, String status, String comment) {
        String sql = "UPDATE credit_applications SET approved_credits = ?, grade = ?, " +
                    "status = ?, comment = ?, review_date = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, approvedCredits);
            pstmt.setString(2, grade);
            pstmt.setString(3, status);
            pstmt.setString(4, comment);
            pstmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            pstmt.setString(6, applicationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<CreditApplication> getApplicationsByStudent(String studentId) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE student_id = ? ORDER BY apply_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getApplicationsByTeacherIdAndStatus(String teacherId, String status) {
        List<CreditApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM credit_applications WHERE teacher_id = ? AND status = ? ORDER BY apply_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, teacherId);
            pstmt.setString(2, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(extractApplicationFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applications;
    }

    @Override
    public List<CreditApplication> getApplicationsByConditions(String teacherId, String status,
                                                            String grade, String college,
                                                            String studentName, String studentId) {
        List<CreditApplication> applications = new ArrayList<>();
        
        try {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT a.*, u.name as student_name, s.student_id as student_code, s.grade, s.college ")
               .append("FROM credit_applications a ")
               .append("JOIN students s ON a.student_id = s.id ")
               .append("JOIN users u ON s.id = u.id ")
               .append("WHERE 1=1 ");

            List<Object> params = new ArrayList<>();
            
            if (teacherId != null && !teacherId.isEmpty()) {
                sql.append("AND a.teacher_id = ? ");
                params.add(teacherId);
            }
            
            if (status != null && !status.isEmpty() && !"全部".equals(status)) {
                sql.append("AND a.status = ? ");
                params.add(status);
            }
            
            if (grade != null && !grade.isEmpty()) {
                sql.append("AND s.grade LIKE ? ");
                params.add("%" + grade + "%");
            }
            
            if (college != null && !college.isEmpty()) {
                sql.append("AND s.college LIKE ? ");
                params.add("%" + college + "%");
            }
            
            if (studentName != null && !studentName.isEmpty()) {
                sql.append("AND u.name LIKE ? ");
                params.add("%" + studentName + "%");
            }
            
            if (studentId != null && !studentId.isEmpty()) {
                sql.append("AND s.student_id LIKE ? ");
                params.add("%" + studentId + "%");
            }
            
            sql.append("ORDER BY a.apply_date DESC");
            
            System.out.println("执行SQL查询: " + sql.toString());
            
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                
                // 设置参数
                for (int i = 0; i < params.size(); i++) {
                    pstmt.setObject(i + 1, params.get(i));
                }
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        CreditApplication app = new CreditApplication();
                        app.setId(rs.getString("id"));
                        app.setStudentId(rs.getString("student_id"));
                        app.setTeacherId(rs.getString("teacher_id"));
                        app.setType(rs.getString("type"));
                        app.setProject(rs.getString("project"));
                        app.setContent(rs.getString("content"));
                        app.setAppliedCredits(rs.getDouble("applied_credits"));
                        
                        // 处理可能为null的字段
                        try {
                            Double approvedCredits = rs.getDouble("approved_credits");
                            if (!rs.wasNull()) {
                                app.setApprovedCredits(approvedCredits);
                            }
                        } catch (SQLException e) {
                            app.setApprovedCredits(null);
                        }
                        
                        app.setGrade(rs.getString("grade"));
                        app.setStatus(rs.getString("status"));
                        app.setComment(rs.getString("comment"));
                        app.setMaterials(rs.getString("materials"));
                        app.setApplyDate(rs.getTimestamp("apply_date"));
                        
                        Timestamp reviewDate = rs.getTimestamp("review_date");
                        if (reviewDate != null) {
                            app.setReviewDate(reviewDate);
                        }
                        
                        applications.add(app);
                    }
                }
            }
            
        } catch (SQLException e) {
            System.out.println("SQL查询出错: " + e.getMessage());
            e.printStackTrace();
        }
        
        return applications;
    }

    private CreditApplication extractApplicationFromResultSet(ResultSet rs) throws SQLException {
        CreditApplication application = new CreditApplication();
        application.setId(rs.getString("id"));
        application.setStudentId(rs.getString("student_id"));
        application.setTeacherId(rs.getString("teacher_id"));
        application.setType(rs.getString("type"));
        application.setProject(rs.getString("project"));
        application.setContent(rs.getString("content"));
        application.setAppliedCredits(rs.getDouble("applied_credits"));
        application.setApprovedCredits(rs.getDouble("approved_credits"));
        application.setGrade(rs.getString("grade"));
        application.setStatus(rs.getString("status"));
        application.setComment(rs.getString("comment"));
        application.setMaterials(rs.getString("materials"));
        application.setApplyDate(rs.getTimestamp("apply_date"));
        Timestamp reviewDate = rs.getTimestamp("review_date");
        if (reviewDate != null) {
            application.setReviewDate(reviewDate);
        }
        return application;
    }
} 