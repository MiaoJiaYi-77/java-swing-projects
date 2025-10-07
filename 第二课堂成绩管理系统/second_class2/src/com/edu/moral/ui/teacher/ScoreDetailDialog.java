package com.edu.moral.ui.teacher;

import com.edu.moral.model.MoralScore;
import com.edu.moral.util.FileUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class ScoreDetailDialog extends JDialog {
    private MoralScore score;
    
    public ScoreDetailDialog(Frame owner, MoralScore score) {
        super(owner, "德育分详情", true);
        this.score = score;
        initComponents();
        setLocationRelativeTo(owner);
    }
    
    private void initComponents() {
        setSize(600, 500);
        setLayout(new BorderLayout());
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 学生信息
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学号："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(new JLabel(score.getStudent().getStudentId()), gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        formPanel.add(new JLabel("姓名："), gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 0;
        formPanel.add(new JLabel(score.getStudent().getName()), gbc);
        
        // 班级信息
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("班级："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(new JLabel(score.getStudent().getClassName()), gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        formPanel.add(new JLabel("学院："), gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 1;
        formPanel.add(new JLabel(score.getStudent().getCollege()), gbc);
        
        // 分数信息
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("评分类型："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(new JLabel(score.getScoreType()), gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        formPanel.add(new JLabel("分数："), gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 2;
        formPanel.add(new JLabel(String.valueOf(score.getScore())), gbc);
        
        // 提交时间
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("提交时间："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        formPanel.add(new JLabel(score.getSubmitTime()), gbc);
        
        // 描述信息
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("描述："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        
        JTextArea descriptionArea = new JTextArea(score.getDescription(), 5, 30);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        formPanel.add(descScrollPane, gbc);
        
        // 证明材料
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("证明材料："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        
        JPanel materialPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        if (score.getMaterialPath() != null && !score.getMaterialPath().isEmpty()) {
            JButton viewButton = new JButton("查看材料");
            JButton downloadButton = new JButton("下载材料");
            
            viewButton.addActionListener(e -> viewMaterial());
            downloadButton.addActionListener(e -> downloadMaterial());
            
            materialPanel.add(new JLabel(getFileName(score.getMaterialPath())));
            materialPanel.add(viewButton);
            materialPanel.add(downloadButton);
        } else {
            materialPanel.add(new JLabel("无证明材料"));
        }
        
        formPanel.add(materialPanel, gbc);
        
        // 添加到对话框
        add(formPanel, BorderLayout.CENTER);
        
        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private String getFileName(String path) {
        if (path == null) return "";
        return new File(path).getName();
    }
    
    private void viewMaterial() {
        if (score.getMaterialPath() != null && !score.getMaterialPath().isEmpty()) {
            try {
                FileUtil.openFile(score.getMaterialPath());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "无法打开文件: " + e.getMessage(), 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void downloadMaterial() {
        if (score.getMaterialPath() != null && !score.getMaterialPath().isEmpty()) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("保存文件");
            fileChooser.setSelectedFile(new File(getFileName(score.getMaterialPath())));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File destFile = fileChooser.getSelectedFile();
                try {
                    FileUtil.copyFile(score.getMaterialPath(), destFile.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, 
                        "文件已保存到: " + destFile.getAbsolutePath(), 
                        "下载成功", 
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, 
                        "保存文件失败: " + e.getMessage(), 
                        "错误", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
} 