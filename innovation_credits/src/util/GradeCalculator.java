package util;

import java.util.List;

public class GradeCalculator {
    public static String calculateGrade(List<Double> credits) {
        // 计算总分
        double totalCredits = credits.stream().mapToDouble(Double::doubleValue).sum();
        
        // 获取最高分
        double maxCredit = credits.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        
        // 获取3分及以上的项目数量
        long creditsAboveThree = credits.stream().filter(credit -> credit >= 3).count();
        
        // 根据评分规则判断等级
        if (maxCredit >= 4 || creditsAboveThree >= 2 || totalCredits >= 7) {
            return "优秀";
        } else if (maxCredit >= 3 || totalCredits >= 6) {
            return "良好";
        } else if (totalCredits >= 5) {
            return "中等";
        } else if (totalCredits >= 4) {
            return "及格";
        } else {
            return "不及格";
        }
    }
} 