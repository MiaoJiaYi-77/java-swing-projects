package main.java.ui;

import main.java.utils.DatabaseUtil;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.List;

public class SelfScorePanel extends JPanel {
    private List<BonusSelection> bonusSelections = new ArrayList<>();
    private List<DeductionSelection> deductionSelections = new ArrayList<>();
    private JTextField baseScoreField;
    private JTextField examScoreField;
    private final String username;

    public SelfScorePanel(String username) {
        this.username = username;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题
        JLabel titleLabel = new JLabel("德育学分自评", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // 创建主内容面板
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // 基础分和考察分面板
        JPanel basicScorePanel = createScoreInputPanel();
        contentPanel.add(basicScorePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 加分项面板
        JPanel bonusPanel = createBonusPanel();
        contentPanel.add(bonusPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 扣分项面板
        JPanel deductionPanel = createDeductionPanel();
        contentPanel.add(deductionPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 提交按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        JButton submitButton = createStyledButton("提交自评", new Color(92, 184, 92));
        buttonPanel.add(submitButton);

        // 添加到主面板
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // 提交按钮事件处理
        submitButton.addActionListener(e -> handleSubmission());
    }

    private JPanel createScoreInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("基础评分"));

        // 基础分输入
        JPanel baseScorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        baseScorePanel.setBackground(Color.WHITE);
        baseScorePanel.add(new JLabel("基础分（思想政治+学习态度）:"));
        baseScoreField = createStyledTextField();
        baseScorePanel.add(baseScoreField);
        baseScorePanel.add(new JLabel("分"));

        // 考察分输入
        JPanel examScorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        examScorePanel.setBackground(Color.WHITE);
        examScorePanel.add(new JLabel("考察分（出勤+课堂表现）:"));
        examScoreField = createStyledTextField();
        examScorePanel.add(examScoreField);
        examScorePanel.add(new JLabel("分"));

        panel.add(baseScorePanel);
        panel.add(examScorePanel);

        return panel;
    }

    private JPanel createBonusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("加分项"));
        bonusSelections.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT bonus_id, item_name, score_value FROM bonus_items")) {
            while (rs.next()) {
                int bonusId = rs.getInt("bonus_id");
                String itemName = rs.getString("item_name");
                double scoreValue = rs.getDouble("score_value");
                JPanel itemPanel = createBonusItemPanel(itemName, bonusId, scoreValue);
                panel.add(itemPanel);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return panel;
    }

    private JPanel createBonusItemPanel(String itemName, int bonusId, double scoreValue) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        itemPanel.setBackground(Color.WHITE);

        JCheckBox checkbox = createStyledCheckBox(itemName + " (" + scoreValue + "分)");
        JButton uploadBtn = createStyledButton("上传材料(选填)", new Color(51, 122, 183));
        JLabel fileNameLabel = new JLabel("未上传文件");
        fileNameLabel.setForeground(Color.GRAY);
        
        BonusSelection selection = new BonusSelection(bonusId, checkbox, "", scoreValue);
        bonusSelections.add(selection);
        
        uploadBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                String fileName = selectedFile.getName();
                fileNameLabel.setText(fileName);
                fileNameLabel.setForeground(new Color(51, 122, 183));
                selection.setUploadedFile(fileName, selectedFile);
            }
        });

        itemPanel.add(checkbox);
        itemPanel.add(uploadBtn);
        itemPanel.add(fileNameLabel);

        return itemPanel;
    }

    private JPanel createDeductionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createPanelBorder("扣分项"));
        deductionSelections.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT deduction_id, item_name, score_value FROM deduction_items")) {
            while (rs.next()) {
                int deductionId = rs.getInt("deduction_id");
                String itemName = rs.getString("item_name");
                double scoreValue = rs.getDouble("score_value");
                JPanel itemPanel = createDeductionItemPanel(itemName, deductionId, scoreValue);
                panel.add(itemPanel);
                panel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载扣分项失败：" + e.getMessage());
        }
        return panel;
    }

    private JPanel createDeductionItemPanel(String itemName, int deductionId, double scoreValue) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        itemPanel.setBackground(Color.WHITE);

        JCheckBox checkbox = createStyledCheckBox(itemName + " (-" + scoreValue + "分)");
        JButton uploadBtn = createStyledButton("上传材料(选填)", new Color(51, 122, 183));
        JLabel fileNameLabel = new JLabel("未上传文件");
        fileNameLabel.setForeground(Color.GRAY);
        
        DeductionSelection selection = new DeductionSelection(deductionId, checkbox, "", scoreValue);
        deductionSelections.add(selection);
        
        uploadBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                String fileName = selectedFile.getName();
                fileNameLabel.setText(fileName);
                fileNameLabel.setForeground(new Color(51, 122, 183));
                selection.setUploadedFile(fileName, selectedFile);
            }
        });

        itemPanel.add(checkbox);
        itemPanel.add(uploadBtn);
        itemPanel.add(fileNameLabel);

        return itemPanel;
    }

    private void handleSubmission() {
        try {
            int userId = getUserId(username);
            double baseScore = Double.parseDouble(baseScoreField.getText().trim());
            double examScore = Double.parseDouble(examScoreField.getText().trim());
            double bonusScore = 0;
            double deductionScore = 0;
            
            // 统计加分项
            for (BonusSelection sel : bonusSelections) {
                if (sel.isSelected()) {
                    bonusScore += sel.getScoreValue();
                }
            }
            // 统计扣分项
            for (DeductionSelection sel : deductionSelections) {
                if (sel.isSelected()) {
                    deductionScore += sel.getScoreValue();
                }
            }
            double totalScore = baseScore + examScore + bonusScore - deductionScore;

            try (Connection conn = DatabaseUtil.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // 1. 检查是否已有本学年记录
                    String academicYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
                    PreparedStatement checkStmt = conn.prepareStatement(
                        "SELECT record_id FROM score_records WHERE student_id=? AND academic_year=?");
                    checkStmt.setInt(1, userId);
                    checkStmt.setString(2, academicYear);
                    ResultSet rs = checkStmt.executeQuery();
                    
                    int recordId;
                    if (rs.next()) {
                        // 更新现有记录
                        recordId = rs.getInt("record_id");
                        PreparedStatement updateStmt = conn.prepareStatement(
                            "UPDATE score_records SET base_score=?, exam_score=?, bonus_score=?, deduction_score=?, " +
                            "total_score=?, status='submitted', updated_at=NOW() WHERE record_id=?");
                        updateStmt.setDouble(1, baseScore);
                        updateStmt.setDouble(2, examScore);
                        updateStmt.setDouble(3, bonusScore);
                        updateStmt.setDouble(4, deductionScore);
                        updateStmt.setDouble(5, totalScore);
                        updateStmt.setInt(6, recordId);
                        updateStmt.executeUpdate();
                    } else {
                        // 插入新记录
                        PreparedStatement insertStmt = conn.prepareStatement(
                            "INSERT INTO score_records (student_id, academic_year, base_score, exam_score, " +
                            "bonus_score, deduction_score, total_score, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'submitted')",
                            Statement.RETURN_GENERATED_KEYS);
                        insertStmt.setInt(1, userId);
                        insertStmt.setString(2, academicYear);
                        insertStmt.setDouble(3, baseScore);
                        insertStmt.setDouble(4, examScore);
                        insertStmt.setDouble(5, bonusScore);
                        insertStmt.setDouble(6, deductionScore);
                        insertStmt.setDouble(7, totalScore);
                        insertStmt.executeUpdate();
                        
                        rs = insertStmt.getGeneratedKeys();
                        if (!rs.next()) {
                            throw new SQLException("创建成绩记录失败，未获取到记录ID");
                        }
                        recordId = rs.getInt(1);
                    }

                    // 2. 删除旧的加分/扣分申请
                    PreparedStatement delBonus = conn.prepareStatement(
                        "DELETE FROM student_bonus_applications WHERE student_id=?");
                    delBonus.setInt(1, userId);
                    delBonus.executeUpdate();

                    PreparedStatement delDeduct = conn.prepareStatement(
                        "DELETE FROM student_deduction_applications WHERE student_id=?");
                    delDeduct.setInt(1, userId);
                    delDeduct.executeUpdate();

                    // 3. 插入新的加分申请和文件
                    for (BonusSelection sel : bonusSelections) {
                        if (sel.isSelected()) {
                            // 3.1 插入加分申请
                            PreparedStatement insBonus = conn.prepareStatement(
                                "INSERT INTO student_bonus_applications (student_id, bonus_id, proof_description, status, score) " +
                                "VALUES (?, ?, ?, 'pending', ?)", Statement.RETURN_GENERATED_KEYS);
                            insBonus.setInt(1, userId);
                            insBonus.setInt(2, sel.getBonusId());
                            insBonus.setString(3, sel.getUploadedFile());
                            insBonus.setDouble(4, sel.getScoreValue());
                            insBonus.executeUpdate();

                            // 获取申请ID
                            rs = insBonus.getGeneratedKeys();
                            if (rs.next() && sel.getUploadedFileObj() != null) {
                                int applicationId = rs.getInt(1);
                                
                                // 3.2 保存文件
                                String uploadDir = "uploads";
                                File dir = new File(uploadDir);
                                if (!dir.exists()) {
                                    dir.mkdirs();
                                }
                                
                                String fileName = sel.getUploadedFile();
                                String filePath = uploadDir + File.separator + System.currentTimeMillis() + "_" + fileName;
                                File destFile = new File(filePath);
                                java.nio.file.Files.copy(
                                    sel.getUploadedFileObj().toPath(),
                                    destFile.toPath(),
                                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
                                );

                                // 3.3 插入文件记录
                                PreparedStatement insFile = conn.prepareStatement(
                                    "INSERT INTO file_attachments (file_name, file_path, file_type, file_size, uploader_id) " +
                                    "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                                insFile.setString(1, fileName);
                                insFile.setString(2, filePath);
                                insFile.setString(3, getFileExtension(fileName));
                                insFile.setLong(4, sel.getUploadedFileObj().length());
                                insFile.setInt(5, userId);
                                insFile.executeUpdate();

                                // 3.4 关联文件和申请
                                rs = insFile.getGeneratedKeys();
                                if (rs.next()) {
                                    int fileId = rs.getInt(1);
                                    PreparedStatement insLink = conn.prepareStatement(
                                        "INSERT INTO bonus_application_files (application_id, file_id) VALUES (?, ?)");
                                    insLink.setInt(1, applicationId);
                                    insLink.setInt(2, fileId);
                                    insLink.executeUpdate();
                                }
                            }
                        }
                    }

                    // 4. 插入新的扣分申请和文件
                    for (DeductionSelection sel : deductionSelections) {
                        if (sel.isSelected()) {
                            // 4.1 插入扣分申请
                            PreparedStatement insDeduct = conn.prepareStatement(
                                "INSERT INTO student_deduction_applications (student_id, deduction_id, proof_description, status, score) " +
                                "VALUES (?, ?, ?, 'pending', ?)", Statement.RETURN_GENERATED_KEYS);
                            insDeduct.setInt(1, userId);
                            insDeduct.setInt(2, sel.getDeductionId());
                            insDeduct.setString(3, sel.getUploadedFile());
                            insDeduct.setDouble(4, sel.getScoreValue());
                            insDeduct.executeUpdate();

                            // 获取申请ID
                            rs = insDeduct.getGeneratedKeys();
                            if (rs.next() && sel.getUploadedFileObj() != null) {
                                int applicationId = rs.getInt(1);
                                
                                // 4.2 保存文件
                                String uploadDir = "uploads";
                                File dir = new File(uploadDir);
                                if (!dir.exists()) {
                                    dir.mkdirs();
                                }
                                
                                String fileName = sel.getUploadedFile();
                                String filePath = uploadDir + File.separator + System.currentTimeMillis() + "_" + fileName;
                                File destFile = new File(filePath);
                                java.nio.file.Files.copy(
                                    sel.getUploadedFileObj().toPath(),
                                    destFile.toPath(),
                                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
                                );

                                // 4.3 插入文件记录
                                PreparedStatement insFile = conn.prepareStatement(
                                    "INSERT INTO file_attachments (file_name, file_path, file_type, file_size, uploader_id) " +
                                    "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                                insFile.setString(1, fileName);
                                insFile.setString(2, filePath);
                                insFile.setString(3, getFileExtension(fileName));
                                insFile.setLong(4, sel.getUploadedFileObj().length());
                                insFile.setInt(5, userId);
                                insFile.executeUpdate();

                                // 4.4 关联文件和申请
                                rs = insFile.getGeneratedKeys();
                                if (rs.next()) {
                                    int fileId = rs.getInt(1);
                                    PreparedStatement insLink = conn.prepareStatement(
                                        "INSERT INTO deduction_application_files (application_id, file_id) VALUES (?, ?)");
                                    insLink.setInt(1, applicationId);
                                    insLink.setInt(2, fileId);
                                    insLink.executeUpdate();
                                }
                            }
                        }
                    }

                    conn.commit();
                    JOptionPane.showMessageDialog(this, "自评提交成功！");
                } catch (Exception ex) {
                    conn.rollback();
                    throw ex;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "提交失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getUserId(String username) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT user_id FROM users WHERE username = ?")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
            throw new SQLException("User not found");
        }
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }

    private Border createPanelBorder(String title) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(51, 122, 183)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField(15);
        textField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return textField;
    }

    private JCheckBox createStyledCheckBox(String text) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        checkBox.setBackground(Color.WHITE);
        return checkBox;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // 加分项选择结构
    private static class BonusSelection {
        private int bonusId;
        private JCheckBox checkbox;
        private String uploadedFile;
        private File uploadedFileObj;
        private double scoreValue;

        public BonusSelection(int bonusId, JCheckBox checkbox, String uploadedFile, double scoreValue) {
            this.bonusId = bonusId;
            this.checkbox = checkbox;
            this.uploadedFile = uploadedFile;
            this.scoreValue = scoreValue;
        }

        public boolean isSelected() {
            return checkbox.isSelected();
        }

        public String getUploadedFile() {
            return uploadedFile;
        }

        public File getUploadedFileObj() {
            return uploadedFileObj;
        }

        public void setUploadedFile(String uploadedFile, File fileObj) {
            this.uploadedFile = uploadedFile;
            this.uploadedFileObj = fileObj;
        }

        public double getScoreValue() {
            return scoreValue;
        }

        public int getBonusId() {
            return bonusId;
        }
    }

    // 扣分项选择结构
    private static class DeductionSelection {
        private int deductionId;
        private JCheckBox checkbox;
        private String uploadedFile;
        private File uploadedFileObj;
        private double scoreValue;

        public DeductionSelection(int deductionId, JCheckBox checkbox, String uploadedFile, double scoreValue) {
            this.deductionId = deductionId;
            this.checkbox = checkbox;
            this.uploadedFile = uploadedFile;
            this.scoreValue = scoreValue;
        }

        public boolean isSelected() {
            return checkbox.isSelected();
        }

        public String getUploadedFile() {
            return uploadedFile;
        }

        public File getUploadedFileObj() {
            return uploadedFileObj;
        }

        public void setUploadedFile(String uploadedFile, File fileObj) {
            this.uploadedFile = uploadedFile;
            this.uploadedFileObj = fileObj;
        }

        public double getScoreValue() {
            return scoreValue;
        }

        public int getDeductionId() {
            return deductionId;
        }
    }
} 