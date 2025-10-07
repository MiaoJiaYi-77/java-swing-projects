package view;

import entity.Resume;
import utils.ResumeManager;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;

public class ResumeView extends JFrame {
    private final Integer studentId;
    private Resume currentResume;
    private JLabel fileNameLabel;
    private JButton uploadButton;
    private JButton downloadButton;
    private JButton deleteButton;
    
    public ResumeView(Integer studentId) {
        this.studentId = studentId;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("简历管理");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        // 文件名标签
        fileNameLabel = new JLabel("未上传简历");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(10, 10, 20, 10);
        mainPanel.add(fileNameLabel, gbc);
        
        // 上传按钮
        uploadButton = new JButton("上传简历");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(uploadButton, gbc);
        
        // 下载按钮
        downloadButton = new JButton("下载简历");
        gbc.gridx = 1;
        gbc.gridy = 1;
        downloadButton.setEnabled(false);
        mainPanel.add(downloadButton, gbc);
        
        // 删除按钮
        deleteButton = new JButton("删除简历");
        gbc.gridx = 2;
        gbc.gridy = 1;
        deleteButton.setEnabled(false);
        mainPanel.add(deleteButton, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 上传按钮事件
        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                try {
                    Resume newResume = ResumeManager.uploadResume(
                        studentId,
                        new FileInputStream(selectedFile),
                        selectedFile.getName()
                    );
                    updateResumeStatus(newResume);
                    JOptionPane.showMessageDialog(this, "简历上传成功！");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "上传失败：" + ex.getMessage());
                }
            }
        });
        
        // 下载按钮事件
        downloadButton.addActionListener(e -> {
            if (currentResume != null) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File(currentResume.getFileName()));
                int result = fileChooser.showSaveDialog(this);
                
                if (result == JFileChooser.APPROVE_OPTION) {
                    try {
                        byte[] content = ResumeManager.getResumeContent(currentResume.getFilePath());
                        Files.write(fileChooser.getSelectedFile().toPath(), content);
                        JOptionPane.showMessageDialog(this, "简历下载成功！");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(this, "下载失败：" + ex.getMessage());
                    }
                }
            }
        });
        
        // 删除按钮事件
        deleteButton.addActionListener(e -> {
            if (currentResume != null) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确定要删除当前简历吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (ResumeManager.deleteResume(currentResume.getFilePath())) {
                        currentResume = null;
                        updateResumeStatus(null);
                        JOptionPane.showMessageDialog(this, "简历删除成功！");
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败！");
                    }
                }
            }
        });
    }
    
    private void updateResumeStatus(Resume resume) {
        currentResume = resume;
        if (resume != null) {
            fileNameLabel.setText("当前简历：" + resume.getFileName());
            downloadButton.setEnabled(true);
            deleteButton.setEnabled(true);
        } else {
            fileNameLabel.setText("未上传简历");
            downloadButton.setEnabled(false);
            deleteButton.setEnabled(false);
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            ResumeView view = new ResumeView(1);
            view.setVisible(true);
        });
    }
} 