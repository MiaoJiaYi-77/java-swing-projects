package dao.impl;

import dao.JobDao;
import entity.Job;
import utils.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JobDao实现类
 */
public class JobDaoImpl implements JobDao {

    @Override
    public int add(Job job) {
        String sql = "INSERT INTO job (company_id, title, description, requirements, count, location, salary, deadline, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, job.getCompanyId());
            pstmt.setString(2, job.getTitle());
            pstmt.setString(3, job.getDescription());
            pstmt.setString(4, job.getRequirements());
            pstmt.setInt(5, job.getCount());
            pstmt.setString(6, job.getLocation());
            pstmt.setString(7, job.getSalary());
            pstmt.setTimestamp(8, job.getDeadline() != null ? new Timestamp(job.getDeadline().getTime()) : null);
            pstmt.setInt(9, job.getStatus());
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
        String sql = "DELETE FROM job WHERE id = ?";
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
    public int update(Job job) {
        String sql = "UPDATE job SET title = ?, description = ?, requirements = ?, count = ?, location = ?, " +
                    "salary = ?, deadline = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, job.getTitle());
            pstmt.setString(2, job.getDescription());
            pstmt.setString(3, job.getRequirements());
            pstmt.setInt(4, job.getCount());
            pstmt.setString(5, job.getLocation());
            pstmt.setString(6, job.getSalary());
            pstmt.setTimestamp(7, job.getDeadline() != null ? new Timestamp(job.getDeadline().getTime()) : null);
            pstmt.setInt(8, job.getStatus());
            pstmt.setInt(9, job.getId());
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }

    @Override
    public Job findById(int id) {
        String sql = "SELECT j.*, c.name as company_name FROM job j " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE j.id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return createJob(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    @Override
    public List<Job> findByCompanyId(int companyId) {
        String sql = "SELECT j.*, c.name as company_name FROM job j " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "WHERE j.company_id = ? " +
                    "ORDER BY j.publish_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Job> jobs = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, companyId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                jobs.add(createJob(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return jobs;
    }

    @Override
    public List<Job> findAll() {
        String sql = "SELECT j.*, c.name as company_name FROM job j " +
                    "LEFT JOIN company c ON j.company_id = c.id " +
                    "ORDER BY j.publish_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Job> jobs = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                jobs.add(createJob(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return jobs;
    }

    @Override
    public int updateStatus(int id, int status) {
        String sql = "UPDATE job SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return 0;
    }
    
    /**
     * 从ResultSet创建Job对象
     */
    private Job createJob(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setId(rs.getInt("id"));
        job.setCompanyId(rs.getInt("company_id"));
        job.setTitle(rs.getString("title"));
        job.setDescription(rs.getString("description"));
        job.setRequirements(rs.getString("requirements"));
        job.setCount(rs.getInt("count"));
        job.setLocation(rs.getString("location"));
        job.setSalary(rs.getString("salary"));
        job.setPublishDate(rs.getTimestamp("publish_date"));
        job.setDeadline(rs.getTimestamp("deadline"));
        job.setStatus(rs.getInt("status"));
        job.setCompanyName(rs.getString("company_name"));
        return job;
    }
} 