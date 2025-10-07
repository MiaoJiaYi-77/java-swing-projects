package com.edu.moral.service.impl;

import com.edu.moral.dao.MoralScoreDao;
import com.edu.moral.dao.impl.MoralScoreDaoImpl;
import com.edu.moral.model.MoralScore;
import com.edu.moral.service.MoralScoreService;
import java.sql.SQLException;
import java.util.*;

public class MoralScoreServiceImpl implements MoralScoreService {
    private MoralScoreDao moralScoreDao;

    public MoralScoreServiceImpl() {
        this.moralScoreDao = new MoralScoreDaoImpl();
    }

    @Override
    public MoralScore submitSelfEvaluation(MoralScore score) throws SQLException {
        // 设置初始状态
        score.setStatus("SUBMITTED");
        score.setCreateTime(new Date());
        score.setUpdateTime(new Date());
        score.calculateTotalScore();

        // 保存评分
        if (moralScoreDao.insert(score)) {
            return score;
        }
        return null;
    }

    @Override
    public List<MoralScore> getStudentScores(String studentId, int academicYear) throws SQLException {
        return moralScoreDao.findByStudentId(studentId, academicYear);
    }

    @Override
    public MoralScore getLatestScore(String studentId) throws SQLException {
        List<MoralScore> scores = moralScoreDao.findByStudentId(studentId, Calendar.getInstance().get(Calendar.YEAR));
        if (!scores.isEmpty()) {
            // 按创建时间降序排序
            scores.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
            return scores.get(0);
        }
        return null;
    }

    @Override
    public List<MoralScore> getPendingReviews() throws SQLException {
        return moralScoreDao.findPendingReviews();
    }

    @Override
    public boolean approveScore(int scoreId, String approver, String comments) throws SQLException {
        MoralScore score = moralScoreDao.findById(scoreId);
        if (score != null) {
            score.setStatus("APPROVED");
            score.setApprover(approver);
            score.setComments(comments);
            score.setUpdateTime(new Date());
            return moralScoreDao.update(score);
        }
        return false;
    }

    @Override
    public boolean rejectScore(int scoreId, String approver, String comments) throws SQLException {
        MoralScore score = moralScoreDao.findById(scoreId);
        if (score != null) {
            score.setStatus("REJECTED");
            score.setApprover(approver);
            score.setComments(comments);
            score.setUpdateTime(new Date());
            return moralScoreDao.update(score);
        }
        return false;
    }

    @Override
    public List<MoralScore> getScoresByClass(String className, int academicYear) throws SQLException {
        return moralScoreDao.findByClass(className, academicYear);
    }

    @Override
    public Map<String, Double> getClassStatistics(String className, int academicYear) throws SQLException {
        List<MoralScore> scores = getScoresByClass(className, academicYear);
        Map<String, Double> stats = new HashMap<>();
        
        if (!scores.isEmpty()) {
            DoubleSummaryStatistics summary = scores.stream()
                .mapToDouble(MoralScore::getTotalScore)
                .summaryStatistics();
                
            stats.put("average", summary.getAverage());
            stats.put("highest", summary.getMax());
            stats.put("lowest", summary.getMin());
            stats.put("count", (double) summary.getCount());
        }
        
        return stats;
    }

    @Override
    public Map<String, Double> getGradeStatistics(int grade, int academicYear) throws SQLException {
        List<MoralScore> scores = moralScoreDao.findByGrade(grade, academicYear);
        Map<String, Double> stats = new HashMap<>();
        
        if (!scores.isEmpty()) {
            DoubleSummaryStatistics summary = scores.stream()
                .mapToDouble(MoralScore::getTotalScore)
                .summaryStatistics();
                
            stats.put("average", summary.getAverage());
            stats.put("highest", summary.getMax());
            stats.put("lowest", summary.getMin());
            stats.put("count", (double) summary.getCount());
        }
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getScoreRanking(String className, int academicYear) throws SQLException {
        List<MoralScore> scores = getScoresByClass(className, academicYear);
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        // 按总分降序排序
        scores.sort((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()));
        
        for (int i = 0; i < scores.size(); i++) {
            MoralScore score = scores.get(i);
            Map<String, Object> rankInfo = new HashMap<>();
            rankInfo.put("rank", i + 1);
            rankInfo.put("studentId", score.getStudentId());
            rankInfo.put("totalScore", score.getTotalScore());
            rankInfo.put("scoreId", score.getId());
            ranking.add(rankInfo);
        }
        
        return ranking;
    }

    @Override
    public Map<String, Integer> getScoreDistribution(String className, int academicYear) throws SQLException {
        List<MoralScore> scores = getScoresByClass(className, academicYear);
        Map<String, Integer> distribution = new HashMap<>();
        
        // 初始化分数段
        distribution.put("90-100", 0);
        distribution.put("80-89", 0);
        distribution.put("70-79", 0);
        distribution.put("60-69", 0);
        distribution.put("0-59", 0);
        
        // 统计分数分布
        for (MoralScore score : scores) {
            double totalScore = score.getTotalScore();
            if (totalScore >= 90) {
                distribution.put("90-100", distribution.get("90-100") + 1);
            } else if (totalScore >= 80) {
                distribution.put("80-89", distribution.get("80-89") + 1);
            } else if (totalScore >= 70) {
                distribution.put("70-79", distribution.get("70-79") + 1);
            } else if (totalScore >= 60) {
                distribution.put("60-69", distribution.get("60-69") + 1);
            } else {
                distribution.put("0-59", distribution.get("0-59") + 1);
            }
        }
        
        return distribution;
    }

    @Override
    public MoralScore getScoreById(int id) throws SQLException {
        return moralScoreDao.findById(id);
    }

    @Override
    public boolean deleteScore(int id) throws SQLException {
        return moralScoreDao.delete(id);
    }

    @Override
    public List<MoralScore> searchScores(Map<String, Object> criteria) throws SQLException {
        // TODO: 实现根据多个条件搜索成绩的功能
        return new ArrayList<>();
    }
} 