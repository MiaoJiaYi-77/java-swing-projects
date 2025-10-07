package view;

import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.sql.*;
import java.io.*;

public class DataStatisticsPanel extends JPanel {
    private User currentUser;
    private JComboBox<String> importTypeCombo;
    private JTextArea importPreviewArea;
    private JDialog importDialog;
    private File selectedFile;
    private Color primaryColor = new Color(65, 105, 225);
    private Color successColor = new Color(46, 139, 87);
    private Color warningColor = new Color(255, 140, 0);
    private Color dangerColor = new Color(220, 20, 60);

    public DataStatisticsPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
    }

    private void initializeUI() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建说明面板
        JPanel instructionPanel = new JPanel(new BorderLayout());
        instructionPanel.setBackground(new Color(255, 255, 240));
        instructionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("数据批量导入");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JTextArea instructionArea = new JTextArea();
        instructionArea.setText("本功能用于批量导入以下数据：\n\n" + 
                              "1. 学生信息\n" + 
                              "2. 教师信息\n" + 
                              "3. 学生组织信息\n\n" + 
                              "支持CSV格式文件，请按照规定格式准备数据文件。\n" + 
                              "点击下方按钮开始操作。");
        instructionArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        instructionArea.setEditable(false);
        instructionArea.setBackground(new Color(255, 255, 240));
        instructionArea.setLineWrap(true);
        instructionArea.setWrapStyleWord(true);

        instructionPanel.add(titleLabel, BorderLayout.NORTH);
        instructionPanel.add(instructionArea, BorderLayout.CENTER);

        // 创建按钮
        JButton importButton = createStyledButton("开始导入", primaryColor);
        importButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        importButton.setPreferredSize(new Dimension(200, 40));
        importButton.addActionListener(e -> showImportDialog());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(importButton);

        // 组装主面板
        mainPanel.add(instructionPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加到当前面板
        add(mainPanel, BorderLayout.CENTER);
    }

    private void showImportDialog() {
        importDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "批量数据导入", true);
        importDialog.setLayout(new BorderLayout());
        importDialog.setSize(800, 600);
        importDialog.setLocationRelativeTo(this);

        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建导入类型选择
        JLabel typeLabel = new JLabel("导入类型：");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        importTypeCombo = new JComboBox<>(new String[]{"学生信息", "教师信息", "学生组织信息"});
        importTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        // 创建文件选择按钮
        JButton selectFileButton = createStyledButton("选择文件", primaryColor);
        selectFileButton.addActionListener(e -> selectImportFile());

        topPanel.add(typeLabel);
        topPanel.add(importTypeCombo);
        topPanel.add(selectFileButton);

        // 创建预览区域
        importPreviewArea = new JTextArea();
        importPreviewArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        importPreviewArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(importPreviewArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "数据预览",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("微软雅黑", Font.BOLD, 12)
        ));

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton importButton = createStyledButton("导入", successColor);
        JButton cancelButton = createStyledButton("取消", dangerColor);
        
        importButton.addActionListener(e -> performImport());
        cancelButton.addActionListener(e -> importDialog.dispose());

        buttonPanel.add(importButton);
        buttonPanel.add(cancelButton);

        // 添加说明文本
        JTextArea instructionArea = new JTextArea();
        instructionArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        instructionArea.setEditable(false);
        instructionArea.setBackground(new Color(255, 255, 240));
        instructionArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        instructionArea.setLineWrap(true);
        instructionArea.setWrapStyleWord(true);
        updateImportInstructions();

        importTypeCombo.addActionListener(e -> updateImportInstructions());

        // 组装对话框
        importDialog.add(topPanel, BorderLayout.NORTH);
        importDialog.add(scrollPane, BorderLayout.CENTER);
        importDialog.add(instructionArea, BorderLayout.EAST);
        importDialog.add(buttonPanel, BorderLayout.SOUTH);

        importDialog.setVisible(true);
    }

    private void updateImportInstructions() {
        String instructions = "CSV文件格式要求：\n\n";
        String selectedType = (String) importTypeCombo.getSelectedItem();
        
        if ("学生信息".equals(selectedType)) {
            instructions += "每行包含以下字段（按顺序）：\n" +
                          "1. 学号\n" +
                          "2. 姓名\n" +
                          "3. 密码\n" +
                          "4. 学院\n" +
                          "5. 专业\n" +
                          "6. 班级\n\n" +
                          "示例：\n" +
                          "2021001,张三,123456,计算机学院,软件工程,软件2101";
        } else if ("教师信息".equals(selectedType)) {
            instructions += "每行包含以下字段（按顺序）：\n" +
                          "1. 工号\n" +
                          "2. 姓名\n" +
                          "3. 密码\n\n" +
                          "示例：\n" +
                          "T2021001,李老师,123456";
        } else if ("学生组织信息".equals(selectedType)) {
            instructions += "每行包含以下字段（按顺序）：\n" +
                          "1. 组织名称\n" +
                          "2. 组织描述\n" +
                          "3. 负责人学号\n\n" +
                          "示例：\n" +
                          "学生会,负责学生事务管理,2021001";
        }
        
        instructions += "\n\n注意事项：\n" +
                       "1. 文件必须是CSV格式\n" +
                       "2. 编码必须是UTF-8\n" +
                       "3. 字段之间用英文逗号分隔\n" +
                       "4. 不要包含表头行";
        
        if (importDialog != null) {
            for (Component comp : importDialog.getComponents()) {
                if (comp instanceof JTextArea && comp != importPreviewArea) {
                    ((JTextArea) comp).setText(instructions);
                    break;
                }
            }
        }
    }

    private void selectImportFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择CSV文件");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV文件 (*.csv)", "csv"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            previewFile();
        }
    }

    private void previewFile() {
        if (selectedFile == null) return;
        
        StringBuilder preview = new StringBuilder();
        preview.append("文件名：").append(selectedFile.getName()).append("\n\n");
        preview.append("数据预览（前5行）：\n\n");
        
        try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            String line;
            int lineCount = 0;
            while ((line = reader.readLine()) != null && lineCount < 5) {
                preview.append(line).append("\n");
                lineCount++;
            }
        } catch (IOException e) {
            preview.append("无法读取文件：").append(e.getMessage());
        }
        
        importPreviewArea.setText(preview.toString());
    }

    private void performImport() {
        if (selectedFile == null) {
            showError("请先选择要导入的文件！");
            return;
        }

        String type = (String) importTypeCombo.getSelectedItem();
        try {
            int count = 0;
            if ("学生信息".equals(type)) {
                count = importStudents();
            } else if ("教师信息".equals(type)) {
                // 移除 importTeachers() 方法，因为不再支持教师角色
            } else if ("学生组织信息".equals(type)) {
                count = importOrganizations();
            }
            
            JOptionPane.showMessageDialog(importDialog,
                String.format("成功导入 %d 条%s！", count, type),
                "导入成功",
                JOptionPane.INFORMATION_MESSAGE);
            
            importDialog.dispose();
        } catch (Exception e) {
            showError("导入失败：" + e.getMessage());
        }
    }

    private int importStudents() throws Exception {
        int count = 0;
        try (Connection conn = DatabaseUtil.getConnection();
             BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length < 6) continue;
                
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (user_id, name, password, role, college, major, class_name) " +
                        "VALUES (?, ?, ?, 'student', ?, ?, ?)")) {
                    stmt.setString(1, data[0].trim());
                    stmt.setString(2, data[1].trim());
                    stmt.setString(3, data[2].trim());
                    stmt.setString(4, data[3].trim());
                    stmt.setString(5, data[4].trim());
                    stmt.setString(6, data[5].trim());
                    
                    stmt.executeUpdate();
                    count++;
                }
            }
        }
        return count;
    }

    private int importOrganizations() throws Exception {
        int count = 0;
        try (Connection conn = DatabaseUtil.getConnection();
             BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length < 3) continue;
                
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO organizations (org_name, description, leader_id) " +
                        "VALUES (?, ?, ?)")) {
                    stmt.setString(1, data[0].trim());
                    stmt.setString(2, data[1].trim());
                    stmt.setString(3, data[2].trim());
                    
                    stmt.executeUpdate();
                    count++;
                }
            }
        }
        return count;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "错误",
                JOptionPane.ERROR_MESSAGE);
    }
} 