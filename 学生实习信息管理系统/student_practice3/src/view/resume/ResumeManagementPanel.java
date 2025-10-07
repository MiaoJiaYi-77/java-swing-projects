package view.resume;

import entity.Student;
import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 简历管理面板
 */
public class ResumeManagementPanel extends JPanel {
    private User currentUser;
    private Student student;
    
    private JTextField nameField;
    private JTextField departmentField;
    private JTextField majorField;
    private JTextField classField;
    private JTextField teacherField;
    private JTextArea skillsArea;
    private JLabel resumePathLabel;
    private JButton uploadButton;
    private JButton saveButton;
    
    private JComboBox<String> teacherComboBox;
    private java.util.Map<String, Integer> teacherNameIdMap;
    
    public ResumeManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadStudentData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建标题
        JLabel titleLabel = new JLabel("简历管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 院系
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("院系:"), gbc);
        
        gbc.gridx = 1;
        departmentField = new JTextField(20);
        formPanel.add(departmentField, gbc);
        
        // 专业
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("专业:"), gbc);
        
        gbc.gridx = 1;
        majorField = new JTextField(20);
        formPanel.add(majorField, gbc);
        
        // 班级
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("班级:"), gbc);
        
        gbc.gridx = 1;
        classField = new JTextField(20);
        formPanel.add(classField, gbc);
        
        // 负责教师
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("负责教师:"), gbc);
        
        gbc.gridx = 1;
        teacherComboBox = new JComboBox<>();
        teacherNameIdMap = new java.util.HashMap<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT id, username FROM users WHERE role=2");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String display = rs.getString("username") + "(ID:" + rs.getInt("id") + ")";
                teacherComboBox.addItem(display);
                teacherNameIdMap.put(display, rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (student != null && student.getTeacherId() != null) {
            for (String key : teacherNameIdMap.keySet()) {
                if (teacherNameIdMap.get(key).equals(student.getTeacherId())) {
                    teacherComboBox.setSelectedItem(key);
                    break;
                }
            }
        }
        formPanel.add(teacherComboBox, gbc);
        
        // 擅长技能
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("擅长技能:"), gbc);
        
        gbc.gridx = 1;
        skillsArea = new JTextArea(5, 20);
        JScrollPane scrollPane = new JScrollPane(skillsArea);
        formPanel.add(scrollPane, gbc);
        
        // 简历文件
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(new JLabel("简历文件:"), gbc);
        
        gbc.gridx = 1;
        resumePathLabel = new JLabel("未上传");
        formPanel.add(resumePathLabel, gbc);
        
        // 上传按钮
        gbc.gridx = 0;
        gbc.gridy = 7;
        uploadButton = new JButton("上传简历");
        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadResume();
            }
        });
        formPanel.add(uploadButton, gbc);
        
        // 保存按钮
        gbc.gridx = 1;
        saveButton = new JButton("保存信息");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStudentInfo();
            }
        });
        formPanel.add(saveButton, gbc);
        
        add(formPanel, BorderLayout.CENTER);
    }
    
    private void loadStudentData() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM students WHERE user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                student = new Student();
                student.setId(rs.getInt("id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
                student.setDepartment(rs.getString("department"));
                student.setMajor(rs.getString("major"));
                student.setClassName(rs.getString("class_name"));
                student.setTeacherId(rs.getInt("teacher"));
                student.setSkills(rs.getString("skills"));
                student.setResume(rs.getString("resume"));
                
                // 填充表单
                nameField.setText(student.getName());
                departmentField.setText(student.getDepartment());
                majorField.setText(student.getMajor());
                classField.setText(student.getClassName());
                if (student.getTeacherId() != null) {
                    for (String key : teacherNameIdMap.keySet()) {
                        if (teacherNameIdMap.get(key).equals(student.getTeacherId())) {
                            teacherComboBox.setSelectedItem(key);
                            break;
                        }
                    }
                }
                skillsArea.setText(student.getSkills());
                
                if (student.getResume() != null && !student.getResume().isEmpty()) {
                    resumePathLabel.setText(student.getResume());
                }
            }
            
            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void uploadResume() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择简历文件");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF文件 (*.pdf)", "pdf"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Word文件 (*.doc, *.docx)", "doc", "docx"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                // 创建上传目录
                String uploadDir = "uploads/resumes/";
                Path dirPath = Paths.get(uploadDir);
                if (!Files.exists(dirPath)) {
                    Files.createDirectories(dirPath);
                }
                
                // 生成唯一文件名
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = Paths.get(uploadDir + fileName);
                
                // 复制文件
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                
                // 更新标签
                resumePathLabel.setText(targetPath.toString());
                
                JOptionPane.showMessageDialog(this, "简历上传成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "简历上传失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void saveStudentInfo() {
        try {
            Connection conn = DBUtil.getConnection();
            
            // 如果学生记录不存在，则插入新记录
            if (student == null) {
                String insertSql = "INSERT INTO students (user_id, name, department, major, class_name, teacher, skills, resume) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(insertSql);
                pstmt.setInt(1, currentUser.getId());
                pstmt.setString(2, nameField.getText());
                pstmt.setString(3, departmentField.getText());
                pstmt.setString(4, majorField.getText());
                pstmt.setString(5, classField.getText());
                int teacherId = teacherNameIdMap.get((String) teacherComboBox.getSelectedItem());
                pstmt.setInt(6, teacherId);
                pstmt.setString(7, skillsArea.getText());
                pstmt.setString(8, resumePathLabel.getText().equals("未上传") ? null : resumePathLabel.getText());
                pstmt.executeUpdate();
                pstmt.close();
            } else {
                // 更新现有记录
                String updateSql = "UPDATE students SET name = ?, department = ?, major = ?, class_name = ?, teacher = ?, skills = ?, resume = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(updateSql);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, departmentField.getText());
                pstmt.setString(3, majorField.getText());
                pstmt.setString(4, classField.getText());
                int teacherId = teacherNameIdMap.get((String) teacherComboBox.getSelectedItem());
                pstmt.setInt(5, teacherId);
                pstmt.setString(6, skillsArea.getText());
                pstmt.setString(7, resumePathLabel.getText().equals("未上传") ? null : resumePathLabel.getText());
                pstmt.setInt(8, student.getId());
                pstmt.executeUpdate();
                pstmt.close();
            }
            
            DBUtil.closeConnection(conn);
            JOptionPane.showMessageDialog(this, "学生信息保存成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            
            // 重新加载学生数据
            loadStudentData();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存学生信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 