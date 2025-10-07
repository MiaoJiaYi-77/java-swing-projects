package com.edu.moral.ui.student;

import com.edu.moral.model.MoralScore;
import com.edu.moral.model.User;
import com.edu.moral.service.MoralScoreService;
import com.edu.moral.service.impl.MoralScoreServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Calendar;

public class SelfEvaluationPanel extends JPanel {
    private User currentUser;
    private MoralScoreService moralScoreService;
    
    private JTextField baseScoreField;
    private JTextField examScoreField;
    private JTextField bonusScoreField;
    private JTextField deductScoreField;
    private JTextArea materialsArea;
    private JLabel totalScoreLabel;
    
    public SelfEvaluationPanel(User user) {
        this.currentUser = user;
        this.moralScoreService = new MoralScoreServiceImpl();
        initComponents();
        loadLatestScore();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 标题
        JLabel titleLabel = new JLabel("德育学分自评表");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 5, 20, 5);
        formPanel.add(titleLabel, gbc);
        
        // 基础分
        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(new JLabel("基础分（0-40分）："), gbc);
        
        baseScoreField = new JTextField(10);
        gbc.gridx = 1;
        formPanel.add(baseScoreField, gbc);
        
        // 考察分
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("考察分（0-40分）："), gbc);
        
        examScoreField = new JTextField(10);
        gbc.gridx = 1;
        formPanel.add(examScoreField, gbc);
        
        // 加分项
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("加分项（0-20分）："), gbc);
        
        bonusScoreField = new JTextField(10);
        gbc.gridx = 1;
        formPanel.add(bonusScoreField, gbc);
        
        // 扣分项
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("扣分项："), gbc);
        
        deductScoreField = new JTextField(10);
        gbc.gridx = 1;
        formPanel.add(deductScoreField, gbc);
        
        // 证明材料
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("证明材料说明："), gbc);
        
        materialsArea = new JTextArea(5, 30);
        materialsArea.setLineWrap(true);
        materialsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(materialsArea);
        gbc.gridx = 1;
        formPanel.add(scrollPane, gbc);
        
        // 总分
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("总分："), gbc);
        
        totalScoreLabel = new JLabel("0.0");
        totalScoreLabel.setFont(new Font("宋体", Font.BOLD, 16));
        gbc.gridx = 1;
        formPanel.add(totalScoreLabel, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton calculateButton = new JButton("计算总分");
        JButton submitButton = new JButton("提交自评");
        JButton clearButton = new JButton("清空重填");
        
        buttonPanel.add(calculateButton);
        buttonPanel.add(submitButton);
        buttonPanel.add(clearButton);
        
        // 添加到主面板
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听器
        calculateButton.addActionListener(e -> calculateTotalScore());
        submitButton.addActionListener(e -> submitEvaluation());
        clearButton.addActionListener(e -> clearForm());
        
        // 添加输入验证
        addInputValidation();
    }
    
    private void addInputValidation() {
        // 为分数输入框添加验证
        baseScoreField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                try {
                    double score = Double.parseDouble(((JTextField) input).getText());
                    return score >= 0 && score <= 40;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        });
        
        examScoreField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                try {
                    double score = Double.parseDouble(((JTextField) input).getText());
                    return score >= 0 && score <= 40;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        });
        
        bonusScoreField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                try {
                    double score = Double.parseDouble(((JTextField) input).getText());
                    return score >= 0 && score <= 20;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        });
        
        deductScoreField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                try {
                    double score = Double.parseDouble(((JTextField) input).getText());
                    return score >= 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        });
    }
    
    private void calculateTotalScore() {
        try {
            double baseScore = Double.parseDouble(baseScoreField.getText());
            double examScore = Double.parseDouble(examScoreField.getText());
            double bonusScore = Double.parseDouble(bonusScoreField.getText());
            double deductScore = Double.parseDouble(deductScoreField.getText());
            
            double totalScore = baseScore + examScore + bonusScore - deductScore;
            totalScoreLabel.setText(String.format("%.1f", totalScore));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的分数！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void submitEvaluation() {
        try {
            // 验证输入
            if (!validateInput()) {
                return;
            }
            
            // 创建成绩对象
            MoralScore score = new MoralScore();
            score.setUserId(currentUser.getId());
            score.setStudentId(currentUser.getStudentId());
            score.setAcademicYear(Calendar.getInstance().get(Calendar.YEAR));
            score.setBaseScore(Double.parseDouble(baseScoreField.getText()));
            score.setExamScore(Double.parseDouble(examScoreField.getText()));
            score.setBonusScore(Double.parseDouble(bonusScoreField.getText()));
            score.setDeductScore(Double.parseDouble(deductScoreField.getText()));
            score.setMaterials(materialsArea.getText());
            
            // 提交自评
            MoralScore submittedScore = moralScoreService.submitSelfEvaluation(score);
            if (submittedScore != null) {
                JOptionPane.showMessageDialog(this, "自评提交成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "自评提交失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据库错误：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private boolean validateInput() {
        if (baseScoreField.getText().isEmpty() || examScoreField.getText().isEmpty() ||
            bonusScoreField.getText().isEmpty() || deductScoreField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有分数项！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            double baseScore = Double.parseDouble(baseScoreField.getText());
            double examScore = Double.parseDouble(examScoreField.getText());
            double bonusScore = Double.parseDouble(bonusScoreField.getText());
            double deductScore = Double.parseDouble(deductScoreField.getText());
            
            if (baseScore < 0 || baseScore > 40 ||
                examScore < 0 || examScore > 40 ||
                bonusScore < 0 || bonusScore > 20 ||
                deductScore < 0) {
                JOptionPane.showMessageDialog(this, "请输入有效的分数范围！", "错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        baseScoreField.setText("");
        examScoreField.setText("");
        bonusScoreField.setText("");
        deductScoreField.setText("");
        materialsArea.setText("");
        totalScoreLabel.setText("0.0");
    }
    
    private void loadLatestScore() {
        try {
            MoralScore latestScore = moralScoreService.getLatestScore(currentUser.getStudentId());
            if (latestScore != null) {
                int choice = JOptionPane.showConfirmDialog(
                    this,
                    "是否加载最近一次的自评分数？",
                    "加载历史记录",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (choice == JOptionPane.YES_OPTION) {
                    baseScoreField.setText(String.valueOf(latestScore.getBaseScore()));
                    examScoreField.setText(String.valueOf(latestScore.getExamScore()));
                    bonusScoreField.setText(String.valueOf(latestScore.getBonusScore()));
                    deductScoreField.setText(String.valueOf(latestScore.getDeductScore()));
                    materialsArea.setText(latestScore.getMaterials());
                    totalScoreLabel.setText(String.valueOf(latestScore.getTotalScore()));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
} 