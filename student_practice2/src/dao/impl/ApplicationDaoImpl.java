package dao.impl;

import dao.ApplicationDao;
import entity.Application;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ApplicationDao实现类
 */
public class ApplicationDaoImpl implements ApplicationDao {

    @Override
    public int add(Application application) {
        String sql = "INSERT INTO application (student_id, job_id, apply_date, status) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, application.getStudentId());
            pstmt.setInt(2, application.getJobId());
            pstmt.setTimestamp(3, new Timestamp(application.getApplyDate().getTime()));
            pstmt.setInt(4, application.getStatus());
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
        String sql = "DELETE FROM application WHERE id = ?";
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
    public int update(Application application) {
        String sql = "UPDATE application SET status = ?, feedback = ?, score = ?, comment = ?, score_time = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, application.getStatus());
            pstmt.setString(2, application.getFeedback());
            pstmt.setObject(3, application.getScore());
            pstmt.setString(4, application.getComment());
            pstmt.setTimestamp(5, application.getScoreTime() != null ? new Timestamp(application.getScoreTime().getTime()) : null);
            pstmt.setInt(6, application.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Application findById(int id) {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE a.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createApplication(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Application> findByStudentId(int studentId) {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE a.student_id = ? " +
                    "ORDER BY a.apply_date DESC";
        return findByCondition(sql, studentId);
    }

    @Override
    public List<Application> findByJobId(int jobId) {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE a.job_id = ? " +
                    "ORDER BY a.apply_date DESC";
        return findByCondition(sql, jobId);
    }

    @Override
    public List<Application> findByCompanyId(int companyId) {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE j.company_id = ? " +
                    "ORDER BY a.apply_date DESC";
        return findByCondition(sql, companyId);
    }

    @Override
    public int updateStatus(int id, int status, String feedback) {
        String sql = "UPDATE application SET status = ?, feedback = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setString(2, feedback);
            pstmt.setInt(3, id);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public int updateScore(int id, double score, String comment) {
        String sql = "UPDATE application SET score = ?, comment = ?, score_time = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, score);
            pstmt.setString(2, comment);
            pstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(4, id);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Application findByStudentAndJob(int studentId, int jobId) {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE a.student_id = ? AND a.job_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, jobId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createApplication(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Application> findAll() {
        String sql = "SELECT a.*, s.name as student_name, j.title as job_title, c.name as company_name " +
                    "FROM application a " +
                    "LEFT JOIN student s ON a.student_id = s.id " +
                    "LEFT JOIN job j ON a.job_id = j.id " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "ORDER BY a.apply_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Application> applications = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                applications.add(createApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return applications;
    }
    
    /**
     * 根据条件查询申请列表
     */
    private List<Application> findByCondition(String sql, int param) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Application> applications = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, param);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                applications.add(createApplication(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return applications;
    }
    
    /**
     * 从ResultSet创建Application对象
     */
    private Application createApplication(ResultSet rs) throws SQLException {
        Application application = new Application();
        application.setId(rs.getInt("id"));
        application.setStudentId(rs.getInt("student_id"));
        application.setJobId(rs.getInt("job_id"));
        application.setApplyDate(rs.getTimestamp("apply_date"));
        application.setStatus(rs.getInt("status"));
        application.setFeedback(rs.getString("feedback"));
        application.setScore(rs.getObject("score") != null ? rs.getDouble("score") : null);
        application.setComment(rs.getString("comment"));
        application.setScoreTime(rs.getTimestamp("score_time"));
        application.setStudentName(rs.getString("student_name"));
        application.setJobTitle(rs.getString("job_title"));
        application.setCompanyName(rs.getString("company_name"));
        return application;
    }
} 