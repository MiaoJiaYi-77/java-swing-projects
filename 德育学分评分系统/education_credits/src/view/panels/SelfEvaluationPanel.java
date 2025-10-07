package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.nio.file.*;
import utils.DatabaseConnection;

public class SelfEvaluationPanel extends JPanel {
    private int userId;
    private JComboBox<String> academicYearCombo;
    private JComboBox<String> semesterCombo;
    private JPanel baseScorePanel;
    private JPanel bonusPanel;
    private JPanel deductionPanel;
    private Map<Integer, JTextField> baseScoreFields = new HashMap<>();
    private Map<Integer, JCheckBox> bonusCheckBoxes = new HashMap<>();
    private Map<Integer, JButton> bonusFileButtons = new HashMap<>();
    private Map<Integer, String> bonusFiles = new HashMap<>();
    private Map<Integer, JCheckBox> deductionCheckBoxes = new HashMap<>();
    private Map<Integer, JButton> deductionFileButtons = new HashMap<>();
    private Map<Integer, String> deductionFiles = new HashMap<>();
    
    public SelfEvaluationPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 学年选择
        topPanel.add(new JLabel("学年："));
        String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        String[] years = {(currentYear + "-" + (Integer.parseInt(currentYear) + 1))};
        academicYearCombo = new JComboBox<>(years);
        topPanel.add(academicYearCombo);
        
        // 学期选择
        topPanel.add(new JLabel("学期："));
        String[] semesters = {"1", "2"};
        semesterCombo = new JComboBox<>(semesters);
        topPanel.add(semesterCombo);
        
        // 创建主面板（使用滚动面板）
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // 添加基础分面板
        baseScorePanel = new JPanel();
        baseScorePanel.setLayout(new BoxLayout(baseScorePanel, BoxLayout.Y_AXIS));
        baseScorePanel.setBorder(BorderFactory.createTitledBorder("基础分"));
        loadBaseScoreItems();
        mainPanel.add(baseScorePanel);
        
        // 添加加分项面板
        bonusPanel = new JPanel();
        bonusPanel.setLayout(new BoxLayout(bonusPanel, BoxLayout.Y_AXIS));
        bonusPanel.setBorder(BorderFactory.createTitledBorder("加分项"));
        loadBonusItems();
        mainPanel.add(bonusPanel);
        
        // 添加扣分项面板
        deductionPanel = new JPanel();
        deductionPanel.setLayout(new BoxLayout(deductionPanel, BoxLayout.Y_AXIS));
        deductionPanel.setBorder(BorderFactory.createTitledBorder("扣分项"));
        loadDeductionItems();
        mainPanel.add(deductionPanel);
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        // 创建底部面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton calculateButton = new JButton("计算总分");
        JButton submitButton = new JButton("提交自评");
        
        calculateButton.addActionListener(e -> calculateTotalScore());
        submitButton.addActionListener(e -> submitEvaluation());
        
        bottomPanel.add(calculateButton);
        bottomPanel.add(submitButton);
        
        // 添加所有面板
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadBaseScoreItems() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, item_name, min_score, max_score, description FROM credit_standards WHERE score_type = 'base' ORDER BY id";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String itemName = rs.getString("item_name");
                double minScore = rs.getDouble("min_score");
                double maxScore = rs.getDouble("max_score");
                String description = rs.getString("description");
                
                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JTextField scoreField = new JTextField(5);
                baseScoreFields.put(id, scoreField);
                
                itemPanel.add(new JLabel(itemName + "（" + minScore + "-" + maxScore + "分）："));
                itemPanel.add(scoreField);
                JLabel descLabel = new JLabel("说明：" + description);
                descLabel.setForeground(Color.GRAY);
                
                JPanel wrapperPanel = new JPanel();
                wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
                wrapperPanel.add(itemPanel);
                wrapperPanel.add(descLabel);
                
                baseScorePanel.add(wrapperPanel);
                baseScorePanel.add(Box.createVerticalStrut(10));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载基础分项目失败：" + e.getMessage());
        }
    }
    
    private void loadBonusItems() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, item_name, max_score, description FROM credit_standards WHERE score_type = 'bonus' ORDER BY id";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String itemName = rs.getString("item_name");
                double maxScore = rs.getDouble("max_score");
                String description = rs.getString("description");
                
                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JCheckBox checkBox = new JCheckBox(itemName + "（最高" + maxScore + "分）");
                bonusCheckBoxes.put(id, checkBox);
                
                JButton fileButton = new JButton("上传证明");
                bonusFileButtons.put(id, fileButton);
                
                fileButton.addActionListener(e -> selectFile(id, true));
                
                itemPanel.add(checkBox);
                itemPanel.add(fileButton);
                JLabel descLabel = new JLabel("说明：" + description);
                descLabel.setForeground(Color.GRAY);
                
                JPanel wrapperPanel = new JPanel();
                wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
                wrapperPanel.add(itemPanel);
                wrapperPanel.add(descLabel);
                
                bonusPanel.add(wrapperPanel);
                bonusPanel.add(Box.createVerticalStrut(10));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载加分项失败：" + e.getMessage());
        }
    }
    
    private void loadDeductionItems() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, item_name, min_score, description FROM credit_standards WHERE score_type = 'deduction' ORDER BY id";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String itemName = rs.getString("item_name");
                double minScore = rs.getDouble("min_score");
                String description = rs.getString("description");
                
                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JCheckBox checkBox = new JCheckBox(itemName + "（" + minScore + "分）");
                deductionCheckBoxes.put(id, checkBox);
                
                JButton fileButton = new JButton("上传证明");
                deductionFileButtons.put(id, fileButton);
                
                fileButton.addActionListener(e -> selectFile(id, false));
                
                itemPanel.add(checkBox);
                itemPanel.add(fileButton);
                JLabel descLabel = new JLabel("说明：" + description);
                descLabel.setForeground(Color.GRAY);
                
                JPanel wrapperPanel = new JPanel();
                wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
                wrapperPanel.add(itemPanel);
                wrapperPanel.add(descLabel);
                
                deductionPanel.add(wrapperPanel);
                deductionPanel.add(Box.createVerticalStrut(10));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载扣分项失败：" + e.getMessage());
        }
    }
    
    private void selectFile(int standardId, boolean isBonus) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String fileName = file.getName();
            
            // 复制文件到项目的evidence目录
            File destDir = new File("evidence");
            if (!destDir.exists()) {
                destDir.mkdir();
            }
            
            try {
                String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                File destFile = new File(destDir, uniqueFileName);
                Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                if (isBonus) {
                    bonusFiles.put(standardId, uniqueFileName);
                    bonusFileButtons.get(standardId).setText("已上传");
                    bonusFileButtons.get(standardId).setEnabled(false);
                } else {
                    deductionFiles.put(standardId, uniqueFileName);
                    deductionFileButtons.get(standardId).setText("已上传");
                    deductionFileButtons.get(standardId).setEnabled(false);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "文件上传失败：" + e.getMessage());
            }
        }
    }
    
    private void calculateTotalScore() {
        double totalScore = 0;
        StringBuilder details = new StringBuilder();
        details.append("分数明细：\n\n");
        
        // 计算基础分
        details.append("【基础分】\n");
        for (Map.Entry<Integer, JTextField> entry : baseScoreFields.entrySet()) {
            try {
                double score = Double.parseDouble(entry.getValue().getText());
                totalScore += score;
                details.append(getItemName(entry.getKey())).append(": ").append(score).append("分\n");
            } catch (NumberFormatException e) {
                // 忽略空值或非数字输入
            }
        }
        
        // 计算加分项
        details.append("\n【加分项】\n");
        for (Map.Entry<Integer, JCheckBox> entry : bonusCheckBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                double score = getMaxScore(entry.getKey());
                totalScore += score;
                details.append(getItemName(entry.getKey())).append(": +").append(score).append("分\n");
            }
        }
        
        // 计算扣分项
        details.append("\n【扣分项】\n");
        for (Map.Entry<Integer, JCheckBox> entry : deductionCheckBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                double score = getMinScore(entry.getKey());
                totalScore += score;
                details.append(getItemName(entry.getKey())).append(": ").append(score).append("分\n");
            }
        }
        
        details.append("\n总分：").append(totalScore).append("分");
        
        JTextArea textArea = new JTextArea(details.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "计算结果", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void submitEvaluation() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // 获取student_id
                String sql = "SELECT s.id FROM students s WHERE s.user_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                if (!rs.next()) {
                    throw new SQLException("找不到学生信息");
                }
                
                int studentId = rs.getInt("id");
                String academicYear = (String) academicYearCombo.getSelectedItem();
                int semester = Integer.parseInt((String) semesterCombo.getSelectedItem());
                
                // 插入基础分记录
                for (Map.Entry<Integer, JTextField> entry : baseScoreFields.entrySet()) {
                    String scoreText = entry.getValue().getText().trim();
                    if (!scoreText.isEmpty()) {
                        try {
                            double score = Double.parseDouble(scoreText);
                            insertCreditRecord(conn, studentId, entry.getKey(), score, null, academicYear, semester);
                        } catch (NumberFormatException e) {
                            // 忽略非数字输入
                        }
                    }
                }
                
                // 插入加分项记录
                for (Map.Entry<Integer, JCheckBox> entry : bonusCheckBoxes.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        double score = getMaxScore(entry.getKey());
                        String evidenceFile = bonusFiles.get(entry.getKey());
                        insertCreditRecord(conn, studentId, entry.getKey(), score, evidenceFile, academicYear, semester);
                    }
                }
                
                // 插入扣分项记录
                for (Map.Entry<Integer, JCheckBox> entry : deductionCheckBoxes.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        double score = getMinScore(entry.getKey());
                        String evidenceFile = deductionFiles.get(entry.getKey());
                        insertCreditRecord(conn, studentId, entry.getKey(), score, evidenceFile, academicYear, semester);
                    }
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "自评提交成功！");
                
                // 清空表单
                clearForm();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "提交失败：" + e.getMessage());
        }
    }
    
    private void insertCreditRecord(Connection conn, int studentId, int standardId, double score, 
                                  String evidenceFile, String academicYear, int semester) throws SQLException {
        String sql = "INSERT INTO credit_records (student_id, standard_id, score, evidence_file, academic_year, semester) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, studentId);
        pstmt.setInt(2, standardId);
        pstmt.setDouble(3, score);
        pstmt.setString(4, evidenceFile);
        pstmt.setString(5, academicYear);
        pstmt.setInt(6, semester);
        pstmt.executeUpdate();
    }
    
    private String getItemName(int standardId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT item_name FROM credit_standards WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, standardId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("item_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }
    
    private double getMaxScore(int standardId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT max_score FROM credit_standards WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, standardId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("max_score");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private double getMinScore(int standardId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT min_score FROM credit_standards WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, standardId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("min_score");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private void clearForm() {
        // 清空基础分输入
        for (JTextField field : baseScoreFields.values()) {
            field.setText("");
        }
        
        // 清空加分项选择
        for (JCheckBox checkBox : bonusCheckBoxes.values()) {
            checkBox.setSelected(false);
        }
        for (JButton button : bonusFileButtons.values()) {
            button.setText("上传证明");
            button.setEnabled(true);
        }
        bonusFiles.clear();
        
        // 清空扣分项选择
        for (JCheckBox checkBox : deductionCheckBoxes.values()) {
            checkBox.setSelected(false);
        }
        for (JButton button : deductionFileButtons.values()) {
            button.setText("上传证明");
            button.setEnabled(true);
        }
        deductionFiles.clear();
    }
} 