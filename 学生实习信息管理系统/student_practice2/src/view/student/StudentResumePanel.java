package view.student;

import dao.StudentDao;
import dao.impl.StudentDaoImpl;
import entity.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 学生简历管理面板
 */
public class StudentResumePanel extends JPanel {
    private Student student;
    private StudentDao studentDao = new StudentDaoImpl();
    private JLabel resumeLabel;
    private JButton uploadButton;
    private JButton downloadButton;
    private JButton deleteButton;
    
    public StudentResumePanel(Student student) {
        this.student = student;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("简历管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建简历信息面板
        JPanel resumePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 简历状态
        gbc.gridx = 0;
        gbc.gridy = 0;
        resumePanel.add(new JLabel("简历状态:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        resumeLabel = new JLabel(student.getResumePath() != null ? "已上传" : "未上传");
        resumePanel.add(resumeLabel, gbc);
        
        add(resumePanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 上传按钮
        uploadButton = new JButton("上传简历");
        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadResume();
            }
        });
        buttonPanel.add(uploadButton);
        
        // 下载按钮
        downloadButton = new JButton("下载简历");
        downloadButton.setEnabled(student.getResumePath() != null);
        downloadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downloadResume();
            }
        });
        buttonPanel.add(downloadButton);
        
        // 删除按钮
        deleteButton = new JButton("删除简历");
        deleteButton.setEnabled(student.getResumePath() != null);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteResume();
            }
        });
        buttonPanel.add(deleteButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 上传简历
     */
    private void uploadResume() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            // 创建简历存储目录
            String uploadDir = "uploads/resumes";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成新的文件名
            String fileName = student.getId() + "_" + selectedFile.getName();
            Path targetPath = Paths.get(uploadDir, fileName);
            
            try {
                // 复制文件
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                
                // 更新学生信息
                student.setResumePath(targetPath.toString());
                int updateResult = studentDao.update(student);
                
                if (updateResult > 0) {
                    JOptionPane.showMessageDialog(this, "上传成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    resumeLabel.setText("已上传");
                    downloadButton.setEnabled(true);
                    deleteButton.setEnabled(true);
                } else {
                    JOptionPane.showMessageDialog(this, "上传失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "上传失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 下载简历
     */
    private void downloadResume() {
        if (student.getResumePath() == null) {
            JOptionPane.showMessageDialog(this, "简历不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setSelectedFile(new File(Paths.get(student.getResumePath()).getFileName().toString()));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File targetFile = fileChooser.getSelectedFile();
            
            try {
                Files.copy(Paths.get(student.getResumePath()), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "下载成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "下载失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 删除简历
     */
    private void deleteResume() {
        if (student.getResumePath() == null) {
            JOptionPane.showMessageDialog(this, "简历不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除简历吗？", "确认",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // 删除文件
                Files.deleteIfExists(Paths.get(student.getResumePath()));
                
                // 更新学生信息
                student.setResumePath(null);
                int result = studentDao.update(student);
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    resumeLabel.setText("未上传");
                    downloadButton.setEnabled(false);
                    deleteButton.setEnabled(false);
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 