package com.edu.moral.dao.impl;

import com.edu.moral.dao.MoralScoreDao;
import com.edu.moral.model.MoralScore;
import com.edu.moral.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MoralScoreDaoImpl implements MoralScoreDao {

    @Override
    public MoralScore findById(int id) throws SQLException {
        String sql = "SELECT * FROM moral_scores WHERE id = ?";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractMoralScoreFromResultSet(rs);
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return null;
    }

    @Override
    public List<MoralScore> findByStudentId(String studentId, int academicYear) throws SQLException {
        String sql = "SELECT * FROM moral_scores WHERE student_id = ? AND academic_year = ?";
        List<MoralScore> scores = new ArrayList<>();
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setInt(2, academicYear);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractMoralScoreFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return scores;
    }

    @Override
    public List<MoralScore> findByClass(String className, int academicYear) throws SQLException {
        String sql = "SELECT ms.* FROM moral_scores ms " +
                    "JOIN users u ON ms.user_id = u.id " +
                    "WHERE u.class_name = ? AND ms.academic_year = ?";
        List<MoralScore> scores = new ArrayList<>();
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, className);
            pstmt.setInt(2, academicYear);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractMoralScoreFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return scores;
    }

    @Override
    public List<MoralScore> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM moral_scores WHERE status = ?";
        List<MoralScore> scores = new ArrayList<>();
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractMoralScoreFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return scores;
    }

    @Override
    public boolean insert(MoralScore score) throws SQLException {
        String sql = "INSERT INTO moral_scores (user_id, student_id, academic_year, base_score, exam_score, " +
                    "bonus_score, deduct_score, total_score, status, materials, approver, comments) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        return DBUtil.executeUpdate(sql,
            score.getUserId(),
            score.getStudentId(),
            score.getAcademicYear(),
            score.getBaseScore(),
            score.getExamScore(),
            score.getBonusScore(),
            score.getDeductScore(),
            score.getTotalScore(),
            score.getStatus(),
            score.getMaterials(),
            score.getApprover(),
            score.getComments()
        ) > 0;
    }

    @Override
    public boolean update(MoralScore score) throws SQLException {
        String sql = "UPDATE moral_scores SET base_score = ?, exam_score = ?, bonus_score = ?, " +
                    "deduct_score = ?, total_score = ?, status = ?, materials = ?, " +
                    "approver = ?, comments = ? WHERE id = ?";
        
        return DBUtil.executeUpdate(sql,
            score.getBaseScore(),
            score.getExamScore(),
            score.getBonusScore(),
            score.getDeductScore(),
            score.getTotalScore(),
            score.getStatus(),
            score.getMaterials(),
            score.getApprover(),
            score.getComments(),
            score.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM moral_scores WHERE id = ?";
        return DBUtil.executeUpdate(sql, id) > 0;
    }

    @Override
    public List<MoralScore> findPendingReviews() throws SQLException {
        return findByStatus("SUBMITTED");
    }

    @Override
    public List<MoralScore> findApprovedScores() throws SQLException {
        return findByStatus("APPROVED");
    }

    @Override
    public double getAverageScoreByClass(String className, int academicYear) throws SQLException {
        String sql = "SELECT AVG(total_score) as avg_score FROM moral_scores ms " +
                    "JOIN users u ON ms.user_id = u.id " +
                    "WHERE u.class_name = ? AND ms.academic_year = ? AND ms.status = 'APPROVED'";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, className);
            pstmt.setInt(2, academicYear);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("avg_score");
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return 0.0;
    }

    @Override
    public List<MoralScore> findByGrade(int grade, int academicYear) throws SQLException {
        String sql = "SELECT ms.* FROM moral_scores ms " +
                    "JOIN users u ON ms.user_id = u.id " +
                    "WHERE u.class_name LIKE ? AND ms.academic_year = ?";
        List<MoralScore> scores = new ArrayList<>();
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, grade + "%");
            pstmt.setInt(2, academicYear);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractMoralScoreFromResultSet(rs));
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return scores;
    }

    @Override
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM moral_scores WHERE status = ?";
        ResultSet rs = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } finally {
            DBUtil.closeResources(rs, pstmt, conn);
        }
        return 0;
    }

    private MoralScore extractMoralScoreFromResultSet(ResultSet rs) throws SQLException {
        MoralScore score = new MoralScore();
        score.setId(rs.getInt("id"));
        score.setUserId(rs.getInt("user_id"));
        score.setStudentId(rs.getString("student_id"));
        score.setAcademicYear(rs.getInt("academic_year"));
        score.setBaseScore(rs.getDouble("base_score"));
        score.setExamScore(rs.getDouble("exam_score"));
        score.setBonusScore(rs.getDouble("bonus_score"));
        score.setDeductScore(rs.getDouble("deduct_score"));
        score.setTotalScore(rs.getDouble("total_score"));
        score.setStatus(rs.getString("status"));
        score.setMaterials(rs.getString("materials"));
        score.setCreateTime(rs.getTimestamp("create_time"));
        score.setUpdateTime(rs.getTimestamp("update_time"));
        score.setApprover(rs.getString("approver"));
        score.setComments(rs.getString("comments"));
        return score;
    }
} 