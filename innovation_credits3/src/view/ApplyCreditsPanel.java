package view;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import utils.DatabaseConnection;

public class ApplyCreditsPanel extends JPanel {
    private int studentId;
    private JComboBox<String> teacherComboBox;
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> itemComboBox;
    private JTextArea contentArea;
    private JTextField creditsField;
    private JLabel totalCreditsLabel;
    private JLabel selectedFileLabel;
    private File selectedFile;
    private Map<String, Integer> teacherMap;
    private Map<String, Map<String, Double>> standardsMap;
    private double maxCredits;

    public ApplyCreditsPanel(int studentId) {
        this.studentId = studentId;
        this.teacherMap = new HashMap<>();
        this.standardsMap = new HashMap<>();
        
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("申请创新学分", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建表单面板
        createFormPanel(mainPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 加载教师和认证标准数据
        loadTeacherData();
        loadStandardData();
    }

    private void createFormPanel(JPanel mainPanel) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 创建表单组件
        teacherComboBox = new JComboBox<>();
        categoryComboBox = new JComboBox<>();
        itemComboBox = new JComboBox<>();
        contentArea = new JTextArea(5, 30);
        creditsField = new JTextField(10);
        totalCreditsLabel = new JLabel("申请学分：0.0");
        selectedFileLabel = new JLabel("未选择文件");

        // 设置组件样式
        teacherComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        categoryComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        itemComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        creditsField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        totalCreditsLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        selectedFileLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 添加监听器
        categoryComboBox.addActionListener(e -> updateItemComboBox());
        itemComboBox.addActionListener(e -> updateMaxCredits());
        creditsField.addActionListener(e -> updateTotalCredits());

        // 添加表单字段
        int row = 0;
        addFormField(formPanel, "选择教师:", teacherComboBox, gbc, row++);
        addFormField(formPanel, "认证类型:", categoryComboBox, gbc, row++);
        addFormField(formPanel, "认定项目:", itemComboBox, gbc, row++);
        
        // 认定内容
        JLabel contentLabel = new JLabel("认定内容:");
        contentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        gbc.gridy = row++;
        gbc.gridx = 0;
        formPanel.add(contentLabel, gbc);

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        gbc.gridx = 1;
        formPanel.add(contentScroll, gbc);

        // 申请学分
        addFormField(formPanel, "申请学分:", creditsField, gbc, row++);
        
        // 上传材料
        JButton uploadButton = new JButton("上传材料");
        uploadButton.setBackground(new Color(51, 122, 183));
        uploadButton.setForeground(Color.BLACK);
        uploadButton.setFocusPainted(false);
        uploadButton.addActionListener(this::uploadFile);
        
        JPanel uploadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        uploadPanel.setBackground(Color.WHITE);
        uploadPanel.add(uploadButton);
        uploadPanel.add(selectedFileLabel);
        
        gbc.gridy = row++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formPanel.add(uploadPanel, gbc);

        // 总学分显示
        gbc.gridy = row++;
        formPanel.add(totalCreditsLabel, gbc);

        // 提交按钮
        JButton submitButton = new JButton("提交申请");
        submitButton.setBackground(new Color(51, 122, 183));
        submitButton.setForeground(Color.BLACK);
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(this::submitApplication);
        
        gbc.gridy = row++;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitButton, gbc);

        mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void loadTeacherData() {
        teacherComboBox.removeAllItems();
        teacherComboBox.addItem("--请选择--");

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, name FROM users WHERE role = 'teacher' ORDER BY name";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("id");
                teacherMap.put(name, id);
                teacherComboBox.addItem(name);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载教师数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStandardData() {
        categoryComboBox.removeAllItems();
        categoryComboBox.addItem("--请选择--");

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT category, item_name, max_credits FROM credit_standards ORDER BY category, item_name";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String category = rs.getString("category");
                String itemName = rs.getString("item_name");
                double maxCredits = rs.getDouble("max_credits");

                if (!standardsMap.containsKey(category)) {
                    standardsMap.put(category, new HashMap<>());
                    categoryComboBox.addItem(category);
                }
                standardsMap.get(category).put(itemName, maxCredits);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载认证标准失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateItemComboBox() {
        itemComboBox.removeAllItems();
        itemComboBox.addItem("--请选择--");

        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        if (selectedCategory != null && !selectedCategory.equals("--请选择--")) {
            Map<String, Double> items = standardsMap.get(selectedCategory);
            if (items != null) {
                for (String item : items.keySet()) {
                    itemComboBox.addItem(item);
                }
            }
        }
    }

    private void updateMaxCredits() {
        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        String selectedItem = (String) itemComboBox.getSelectedItem();
        
        if (selectedCategory != null && !selectedCategory.equals("--请选择--") &&
            selectedItem != null && !selectedItem.equals("--请选择--")) {
            maxCredits = standardsMap.get(selectedCategory).get(selectedItem);
            creditsField.setToolTipText("最高可获得 " + maxCredits + " 学分");
        }
    }

    private void updateTotalCredits() {
        try {
            double credits = Double.parseDouble(creditsField.getText());
            if (credits > maxCredits) {
                JOptionPane.showMessageDialog(this,
                    "申请学分不能超过最高可获得学分：" + maxCredits,
                    "警告",
                    JOptionPane.WARNING_MESSAGE);
                creditsField.setText(String.valueOf(maxCredits));
                credits = maxCredits;
            }
            totalCreditsLabel.setText("申请学分：" + credits);
        } catch (NumberFormatException e) {
            creditsField.setText("");
            totalCreditsLabel.setText("申请学分：0.0");
        }
    }

    private void uploadFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择认证材料");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "文档文件 (*.pdf, *.doc, *.docx)", "pdf", "doc", "docx"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            selectedFileLabel.setText(selectedFile.getName());
        }
    }

    private void submitApplication(ActionEvent e) {
        // 验证输入
        String selectedTeacher = (String) teacherComboBox.getSelectedItem();
        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        String selectedItem = (String) itemComboBox.getSelectedItem();
        String content = contentArea.getText().trim();
        String creditsText = creditsField.getText().trim();

        if (selectedTeacher == null || selectedTeacher.equals("--请选择--") ||
            selectedCategory == null || selectedCategory.equals("--请选择--") ||
            selectedItem == null || selectedItem.equals("--请选择--") ||
            content.isEmpty() || creditsText.isEmpty() || selectedFile == null) {
            JOptionPane.showMessageDialog(this,
                "请填写所有必填项并上传认证材料！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double credits = Double.parseDouble(creditsText);
            if (credits <= 0 || credits > maxCredits) {
                JOptionPane.showMessageDialog(this,
                    "申请学分必须大于0且不能超过" + maxCredits,
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 保存文件
            String uploadDir = "uploads/materials";
            new File(uploadDir).mkdirs();
            
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            String fileName = timestamp + "_" + selectedFile.getName();
            Path targetPath = Paths.get(uploadDir, fileName);
            
            Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 保存申请记录
            try (Connection conn = DatabaseConnection.getConnection()) {
                // 获取standard_id
                String standardSql = "SELECT id FROM credit_standards WHERE category = ? AND item_name = ?";
                PreparedStatement standardStmt = conn.prepareStatement(standardSql);
                standardStmt.setString(1, selectedCategory);
                standardStmt.setString(2, selectedItem);
                ResultSet standardRs = standardStmt.executeQuery();
                
                if (!standardRs.next()) {
                    throw new Exception("未找到对应的认证标准");
                }
                int standardId = standardRs.getInt("id");

                // 插入申请记录
                String sql = "INSERT INTO credit_applications (student_id, teacher_id, standard_id, " +
                           "applied_credits, content, materials_path) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, studentId);
                pstmt.setInt(2, teacherMap.get(selectedTeacher));
                pstmt.setInt(3, standardId);
                pstmt.setDouble(4, credits);
                pstmt.setString(5, content);
                pstmt.setString(6, targetPath.toString());

                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this,
                        "申请提交成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                    resetForm();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "申请提交失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        teacherComboBox.setSelectedIndex(0);
        categoryComboBox.setSelectedIndex(0);
        itemComboBox.removeAllItems();
        itemComboBox.addItem("--请选择--");
        contentArea.setText("");
        creditsField.setText("");
        selectedFile = null;
        selectedFileLabel.setText("未选择文件");
        totalCreditsLabel.setText("申请学分：0.0");
    }
} 