package com.edu.moral.ui.student;

import javax.swing.*;
import java.awt.*;

public class ScoreStandardPanel extends JPanel {
    
    public ScoreStandardPanel() {
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("德育学分评分标准", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建内容面板
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 添加基础分说明
        addSection(contentPanel, gbc, "基础分（0-40分）",
            "1. 遵守校规校纪（0-10分）",
            "2. 课堂表现（0-10分）",
            "3. 出勤情况（0-10分）",
            "4. 卫生习惯（0-10分）"
        );
        
        // 添加考察分说明
        addSection(contentPanel, gbc, "考察分（0-40分）",
            "1. 学习态度（0-10分）",
            "2. 团队协作（0-10分）",
            "3. 社会实践（0-10分）",
            "4. 创新能力（0-10分）"
        );
        
        // 添加加分项说明
        addSection(contentPanel, gbc, "加分项（0-20分）",
            "1. 获得校级表彰（5分/次）",
            "2. 参与志愿服务（2分/次）",
            "3. 担任学生干部（5分/学期）",
            "4. 参与社团活动（2分/次）"
        );
        
        // 添加扣分项说明
        addSection(contentPanel, gbc, "扣分项",
            "1. 违反校规校纪（-5分/次）",
            "2. 旷课（-2分/次）",
            "3. 迟到早退（-1分/次）",
            "4. 不遵守课堂纪律（-2分/次）"
        );
        
        // 添加滚动面板
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加说明文字
        JPanel notePanel = new JPanel();
        notePanel.add(new JLabel("注：总分 = 基础分 + 考察分 + 加分项 - 扣分项"));
        add(notePanel, BorderLayout.SOUTH);
    }
    
    private void addSection(JPanel panel, GridBagConstraints gbc, String title, String... items) {
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        // 添加标题
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(titleLabel, gbc);
        
        // 添加项目
        gbc.gridwidth = 1;
        gbc.insets = new Insets(2, 30, 2, 10);
        for (String item : items) {
            gbc.gridy++;
            panel.add(new JLabel(item), gbc);
        }
        
        // 添加间隔
        gbc.gridy++;
        gbc.insets = new Insets(10, 10, 10, 10);
    }
} 