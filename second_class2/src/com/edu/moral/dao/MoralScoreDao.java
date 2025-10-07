package com.edu.moral.dao;

import com.edu.moral.model.MoralScore;
import java.sql.SQLException;
import java.util.List;

public interface MoralScoreDao {
    MoralScore findById(int id) throws SQLException;
    List<MoralScore> findByStudentId(String studentId, int academicYear) throws SQLException;
    List<MoralScore> findByClass(String className, int academicYear) throws SQLException;
    List<MoralScore> findByStatus(String status) throws SQLException;
    boolean insert(MoralScore score) throws SQLException;
    boolean update(MoralScore score) throws SQLException;
    boolean delete(int id) throws SQLException;
    List<MoralScore> findPendingReviews() throws SQLException;
    List<MoralScore> findApprovedScores() throws SQLException;
    double getAverageScoreByClass(String className, int academicYear) throws SQLException;
    List<MoralScore> findByGrade(int grade, int academicYear) throws SQLException;
    int countByStatus(String status) throws SQLException;
} 