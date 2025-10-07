package view.questionnaire;

import util.DatabaseUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionnaireViewerFrame extends JFrame {
    private int questionnaireId;
    private JPanel contentPanel;

    public QuestionnaireViewerFrame(int questionnaireId) {
        this.questionnaireId = questionnaireId;
        setTitle("查看问卷");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadQuestionnaire();
    }

    private void loadQuestionnaire() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // 加载问卷基本信息
            String questionnaireSql = "SELECT * FROM questionnaires WHERE questionnaire_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(questionnaireSql)) {
                pstmt.setInt(1, questionnaireId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    // 添加问卷标题
                    JLabel titleLabel = new JLabel(rs.getString("title"));
                    titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
                    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    contentPanel.add(titleLabel);
                    contentPanel.add(Box.createVerticalStrut(10));

                    // 添加问卷描述
                    JTextArea descArea = new JTextArea(rs.getString("description"));
                    descArea.setEditable(false);
                    descArea.setLineWrap(true);
                    descArea.setWrapStyleWord(true);
                    descArea.setBackground(null);
                    descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
                    contentPanel.add(descArea);
                    contentPanel.add(Box.createVerticalStrut(20));

                    // 添加问卷信息
                    JPanel infoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
                    infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    infoPanel.add(new JLabel("预计用时："));
                    infoPanel.add(new JLabel(rs.getInt("estimated_time") + " 分钟"));
                    infoPanel.add(new JLabel("问卷类别："));
                    infoPanel.add(new JLabel(rs.getString("category")));
                    infoPanel.add(new JLabel("问卷状态："));
                    String status = rs.getString("status");
                    String displayStatus = 
                        "draft".equals(status) ? "草稿" :
                        "published".equals(status) ? "已发布" : "已归档";
                    infoPanel.add(new JLabel(displayStatus));
                    contentPanel.add(infoPanel);
                    contentPanel.add(Box.createVerticalStrut(20));
                }
            }

            // 加载问题列表
            String questionSql = "SELECT * FROM questions WHERE questionnaire_id = ? ORDER BY question_order";
            try (PreparedStatement pstmt = conn.prepareStatement(questionSql)) {
                pstmt.setInt(1, questionnaireId);
                ResultSet rs = pstmt.executeQuery();
                
                int questionNumber = 1;
                while (rs.next()) {
                    int questionId = rs.getInt("question_id");
                    
                    // 创建问题面板
                    JPanel questionPanel = new JPanel();
                    questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
                    questionPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
                        BorderFactory.createEmptyBorder(10, 0, 10, 0)
                    ));
                    questionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                    // 添加问题标题
                    JLabel questionLabel = new JLabel(questionNumber + ". " + rs.getString("question_text"));
                    questionLabel.setFont(new Font("宋体", Font.BOLD, 14));
                    questionPanel.add(questionLabel);
                    questionPanel.add(Box.createVerticalStrut(10));

                    // 加载选项列表
                    List<OptionInfo> options = loadOptions(questionId);
                    for (OptionInfo option : options) {
                        JPanel optionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                        optionPanel.add(new JLabel(option.text + " (" + option.score + "分)"));
                        questionPanel.add(optionPanel);
                    }

                    contentPanel.add(questionPanel);
                    contentPanel.add(Box.createVerticalStrut(10));
                    questionNumber++;
                }
            }

            contentPanel.revalidate();
            contentPanel.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问卷失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<OptionInfo> loadOptions(int questionId) throws SQLException {
        List<OptionInfo> options = new ArrayList<>();
        String sql = "SELECT * FROM options WHERE question_id = ? ORDER BY option_order";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                options.add(new OptionInfo(
                    rs.getString("option_text"),
                    rs.getInt("score")
                ));
            }
        }
        
        return options;
    }

    private static class OptionInfo {
        String text;
        int score;

        OptionInfo(String text, int score) {
            this.text = text;
            this.score = score;
        }
    }
} 