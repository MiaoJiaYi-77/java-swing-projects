package main.java.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class ScoreStandardPanel extends JPanel {
    
    public ScoreStandardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("德育学分评分标准", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // 创建内容面板（使用滚动面板）
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // 添加评分项目
        addScoreCategory(contentPanel, "基础分", new String[][]{
            {"思想政治", "20.0", "思想政治表现评分"},
            {"学习态度", "20.0", "学习态度评分"}
        });

        addScoreCategory(contentPanel, "考察分", new String[][]{
            {"出勤情况", "10.0", "课程出勤情况"},
            {"课堂表现", "10.0", "课堂参与度和表现"}
        });

        addScoreCategory(contentPanel, "加分项", new String[][]{
            {"学科竞赛", "5.0", "参加各类学科竞赛获奖"},
            {"社会实践", "5.0", "参加社会实践活动"},
            {"志愿服务", "5.0", "参加志愿服务活动"}
        });

        addScoreCategory(contentPanel, "扣分项", new String[][]{
            {"违纪处分", "-10.0", "受到校纪校规处分"},
            {"考试作弊", "-20.0", "考试作弊行为"},
            {"旷课", "-5.0", "无故旷课"}
        });

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void addScoreCategory(JPanel parent, String categoryName, String[][] items) {
        // 创建类别面板
        JPanel categoryPanel = new JPanel(new BorderLayout());
        categoryPanel.setBackground(Color.WHITE);
        categoryPanel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(0, 0, 15, 0),
            BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)),
                new EmptyBorder(15, 15, 15, 15)
            )
        ));

        // 创建类别标题
        JLabel categoryLabel = new JLabel(categoryName);
        categoryLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        categoryLabel.setForeground(new Color(51, 122, 183));
        categoryLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // 创建项目面板
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);

        // 添加各个评分项目
        for (String[] item : items) {
            JPanel itemPanel = new JPanel(new BorderLayout());
            itemPanel.setBackground(Color.WHITE);
            itemPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

            // 项目名称和分值
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            
            JLabel nameLabel = new JLabel(item[0]);
            nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            
            JLabel scoreLabel = new JLabel(item[1] + "分");
            scoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            scoreLabel.setForeground(new Color(92, 184, 92));

            headerPanel.add(nameLabel, BorderLayout.WEST);
            headerPanel.add(scoreLabel, BorderLayout.EAST);

            // 说明文字
            JLabel descLabel = new JLabel(item[2]);
            descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            descLabel.setForeground(new Color(153, 153, 153));

            itemPanel.add(headerPanel, BorderLayout.NORTH);
            itemPanel.add(descLabel, BorderLayout.CENTER);

            itemsPanel.add(itemPanel);
        }

        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryPanel.add(itemsPanel, BorderLayout.CENTER);

        parent.add(categoryPanel);
        parent.add(Box.createRigidArea(new Dimension(0, 10)));
    }
} 