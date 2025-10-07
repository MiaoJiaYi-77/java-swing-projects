package util;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportGenerator {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void generateReport(int evaluationId, String outputPath) throws Exception {
        try (Connection conn = DatabaseUtil.getConnection();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                 new FileOutputStream(outputPath), "UTF-8"))) {

            // 获取测评基本信息
            String basicInfoSql = "SELECT e.*, q.title, q.description, u.real_name " +
                                "FROM evaluations e " +
                                "JOIN questionnaires q ON e.questionnaire_id = q.questionnaire_id " +
                                "JOIN users u ON e.user_id = u.user_id " +
                                "WHERE e.evaluation_id = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(basicInfoSql)) {
                pstmt.setInt(1, evaluationId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    // 写入标题
                    writer.println("===============================");
                    writer.println("       心理健康测评报告        ");
                    writer.println("===============================");
                    writer.println();

                    // 写入基本信息
                    writer.println("【测评信息】");
                    writer.println("姓名：" + rs.getString("real_name"));
                    writer.println("测评问卷：" + rs.getString("title"));
                    writer.println("完成时间：" + dateFormat.format(rs.getTimestamp("completed_at")));
                    writer.println("用时：" + String.format("%.1f分钟", rs.getInt("completion_time") / 60.0));
                    writer.println("总分：" + rs.getInt("total_score"));
                    writer.println();

                    // 写入评估结果
                    writer.println("【评估结果】");
                    writer.println(rs.getString("evaluation_result"));
                    writer.println();

                    // 获取并写入详细答题信息
                    String detailSql = "SELECT q.question_text, o.option_text, o.score " +
                                     "FROM evaluation_answers ea " +
                                     "JOIN questions q ON ea.question_id = q.question_id " +
                                     "JOIN options o ON ea.selected_option_id = o.option_id " +
                                     "WHERE ea.evaluation_id = ? " +
                                     "ORDER BY q.question_order";

                    writer.println("【详细答题记录】");
                    writer.println("----------------------------------------");
                    
                    try (PreparedStatement detailStmt = conn.prepareStatement(detailSql)) {
                        detailStmt.setInt(1, evaluationId);
                        ResultSet detailRs = detailStmt.executeQuery();

                        while (detailRs.next()) {
                            writer.println("问题：" + detailRs.getString("question_text"));
                            writer.println("选择：" + detailRs.getString("option_text"));
                            writer.println("得分：" + detailRs.getInt("score"));
                            writer.println("----------------------------------------");
                        }
                    }

                    // 写入注意事项
                    writer.println();
                    writer.println("【注意事项】");
                    writer.println("1. 本报告仅供参考，不作为临床诊断依据。");
                    writer.println("2. 如有心理健康问题，建议及时咨询专业心理咨询师。");
                    writer.println("3. 测评结果保密，请妥善保管本报告。");
                    writer.println();

                    // 写入报告生成时间
                    writer.println("报告生成时间：" + dateFormat.format(new Date()));
                }
            }
        }
    }
} 