package com.edu.moral.service;

import com.edu.moral.model.MoralScore;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface MoralScoreService {
    // 学生相关方法
    MoralScore submitSelfEvaluation(MoralScore score) throws SQLException;
    List<MoralScore> getStudentScores(String studentId, int academicYear) throws SQLException;
    MoralScore getLatestScore(String studentId) throws SQLException;
    
    // 教师相关方法
    List<MoralScore> getPendingReviews() throws SQLException;
    boolean approveScore(int scoreId, String approver, String comments) throws SQLException;
    boolean rejectScore(int scoreId, String approver, String comments) throws SQLException;
    List<MoralScore> getScoresByClass(String className, int academicYear) throws SQLException;
    Map<String, Double> getClassStatistics(String className, int academicYear) throws SQLException;
    
    // 统计相关方法
    Map<String, Double> getGradeStatistics(int grade, int academicYear) throws SQLException;
    List<Map<String, Object>> getScoreRanking(String className, int academicYear) throws SQLException;
    Map<String, Integer> getScoreDistribution(String className, int academicYear) throws SQLException;
    
    // 通用方法
    MoralScore getScoreById(int id) throws SQLException;
    boolean deleteScore(int id) throws SQLException;
    List<MoralScore> searchScores(Map<String, Object> criteria) throws SQLException;
} 