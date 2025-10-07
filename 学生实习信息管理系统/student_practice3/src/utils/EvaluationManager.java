package utils;

import entity.Evaluation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluationManager {
    
    // 添加评价
    public static boolean addEvaluation(Evaluation evaluation) {
        String sql = "INSERT INTO evaluations (student_id, evaluator_id, score, comment) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluation.getStudentId());
            pstmt.setInt(2, evaluation.getEvaluatorId());
            pstmt.setDouble(3, evaluation.getScore());
            pstmt.setString(4, evaluation.getComment());
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                // 更新学生表中的成绩（计算平均分）
                updateStudentScore(evaluation.getStudentId());
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新评价
    public static boolean updateEvaluation(Evaluation evaluation) {
        String sql = "UPDATE evaluations SET score = ?, comment = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, evaluation.getScore());
            pstmt.setString(2, evaluation.getComment());
            pstmt.setInt(3, evaluation.getId());
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                // 更新学生表中的成绩
                updateStudentScore(evaluation.getStudentId());
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除评价
    public static boolean deleteEvaluation(int evaluationId, int studentId) {
        String sql = "DELETE FROM evaluations WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluationId);
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                // 更新学生表中的成绩
                updateStudentScore(studentId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取学生的所有评价
    public static List<Evaluation> getStudentEvaluations(int studentId) {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT e.*, u.username as evaluator_name, u.role as evaluator_role, s.name as student_name " +
                    "FROM evaluations e " +
                    "JOIN users u ON e.evaluator_id = u.id " +
                    "JOIN students s ON e.student_id = s.id " +
                    "WHERE e.student_id = ? " +
                    "ORDER BY e.created_at DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Evaluation evaluation = new Evaluation();
                evaluation.setId(rs.getInt("id"));
                evaluation.setStudentId(rs.getInt("student_id"));
                evaluation.setEvaluatorId(rs.getInt("evaluator_id"));
                evaluation.setScore(rs.getDouble("score"));
                evaluation.setComment(rs.getString("comment"));
                evaluation.setCreatedAt(rs.getTimestamp("created_at"));
                evaluation.setUpdatedAt(rs.getTimestamp("updated_at"));
                evaluation.setStudentName(rs.getString("student_name"));
                evaluation.setEvaluatorName(rs.getString("evaluator_name"));
                evaluation.setEvaluatorRole(rs.getInt("evaluator_role") == 2 ? "教师" : "企业");
                
                evaluations.add(evaluation);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return evaluations;
    }
    
    // 获取评价者的所有评价
    public static List<Evaluation> getEvaluatorEvaluations(int evaluatorId) {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT e.*, u.username as evaluator_name, u.role as evaluator_role, s.name as student_name " +
                    "FROM evaluations e " +
                    "JOIN users u ON e.evaluator_id = u.id " +
                    "JOIN students s ON e.student_id = s.id " +
                    "WHERE e.evaluator_id = ? " +
                    "ORDER BY e.created_at DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluatorId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Evaluation evaluation = new Evaluation();
                evaluation.setId(rs.getInt("id"));
                evaluation.setStudentId(rs.getInt("student_id"));
                evaluation.setEvaluatorId(rs.getInt("evaluator_id"));
                evaluation.setScore(rs.getDouble("score"));
                evaluation.setComment(rs.getString("comment"));
                evaluation.setCreatedAt(rs.getTimestamp("created_at"));
                evaluation.setUpdatedAt(rs.getTimestamp("updated_at"));
                evaluation.setStudentName(rs.getString("student_name"));
                evaluation.setEvaluatorName(rs.getString("evaluator_name"));
                evaluation.setEvaluatorRole(rs.getInt("evaluator_role") == 2 ? "教师" : "企业");
                
                evaluations.add(evaluation);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return evaluations;
    }
    
    // 更新学生表中的成绩（计算平均分）
    private static void updateStudentScore(int studentId) {
        String sql = "UPDATE students SET score = (" +
                    "SELECT AVG(score) FROM evaluations WHERE student_id = ?" +
                    ") WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, studentId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // 获取单个评价详情
    public static Evaluation getEvaluationById(int evaluationId) {
        String sql = "SELECT e.*, u.username as evaluator_name, u.role as evaluator_role, s.name as student_name " +
                    "FROM evaluations e " +
                    "JOIN users u ON e.evaluator_id = u.id " +
                    "JOIN students s ON e.student_id = s.id " +
                    "WHERE e.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluationId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Evaluation evaluation = new Evaluation();
                evaluation.setId(rs.getInt("id"));
                evaluation.setStudentId(rs.getInt("student_id"));
                evaluation.setEvaluatorId(rs.getInt("evaluator_id"));
                evaluation.setScore(rs.getDouble("score"));
                evaluation.setComment(rs.getString("comment"));
                evaluation.setCreatedAt(rs.getTimestamp("created_at"));
                evaluation.setUpdatedAt(rs.getTimestamp("updated_at"));
                evaluation.setStudentName(rs.getString("student_name"));
                evaluation.setEvaluatorName(rs.getString("evaluator_name"));
                evaluation.setEvaluatorRole(rs.getInt("evaluator_role") == 2 ? "教师" : "企业");
                
                return evaluation;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
} 