package view;

import model.Certificate;
import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.*;

public class CertificateDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField creditField;
    private JTextField imagePathField;
    private JButton browseButton;
    private User currentUser;
    private Color primaryColor = new Color(65, 105, 225);
    private Color successColor = new Color(46, 139, 87);
    private Color warningColor = new Color(255, 140, 0);
    private Color dangerColor = new Color(220, 20, 60);

    public CertificateDialog(JFrame parent, User user) {
        super(parent, "申请证书学分", true);
        this.currentUser = user;
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 500);
        setLocationRelativeTo(getParent());

        // 创建内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 创建标签和输入框
        JLabel[] labels = {
            createStyledLabel("证书名称："),
            createStyledLabel("证书描述："),
            createStyledLabel("申请学分："),
            createStyledLabel("证书图片：")
        };

        // 添加表单字段
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(labels[0], gbc);
        gbc.gridx = 1;
        titleField = createStyledTextField();
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(labels[1], gbc);
        gbc.gridx = 1;
        descriptionArea = createStyledTextArea();
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(300, 100));
        formPanel.add(descScrollPane, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(labels[2], gbc);
        gbc.gridx = 1;
        creditField = createStyledTextField();
        formPanel.add(creditField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(labels[3], gbc);
        gbc.gridx = 1;
        JPanel imagePanel = new JPanel(new BorderLayout(5, 0));
        imagePanel.setBackground(Color.WHITE);
        imagePathField = createStyledTextField();
        imagePathField.setEditable(false);
        browseButton = createStyledButton("浏览...", primaryColor);
        imagePanel.add(imagePathField, BorderLayout.CENTER);
        imagePanel.add(browseButton, BorderLayout.EAST);
        formPanel.add(imagePanel, gbc);

        // 添加浏览按钮事件
        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择证书图片");
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                public boolean accept(File f) {
                    return f.isDirectory() || f.getName().toLowerCase().endsWith(".jpg") ||
                           f.getName().toLowerCase().endsWith(".jpeg") ||
                           f.getName().toLowerCase().endsWith(".png");
                }
                public String getDescription() {
                    return "图片文件 (*.jpg, *.jpeg, *.png)";
                }
            });

            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                imagePathField.setText(file.getAbsolutePath());
            }
        });

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        JButton submitButton = createStyledButton("提交", successColor);
        JButton cancelButton = createStyledButton("取消", dangerColor);

        submitButton.addActionListener(e -> submitCertificate());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        // 添加面板到内容面板
        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 设置内容面板
        setContentPane(contentPanel);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        return field;
    }

    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea(4, 20);
        area.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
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

    private void submitCertificate() {
        try {
            // 验证输入
            if (titleField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("证书名称不能为空！");
            }
            if (descriptionArea.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("证书描述不能为空！");
            }
            if (imagePathField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("请选择证书图片！");
            }

            double credit;
            try {
                credit = Double.parseDouble(creditField.getText().trim());
                if (credit <= 0) {
                    throw new IllegalArgumentException("学分必须大于0！");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("请输入有效的学分值！");
            }

            // 创建证书对象
            Certificate cert = new Certificate(
                currentUser.getUserId(),
                titleField.getText().trim(),
                descriptionArea.getText().trim(),
                credit,
                imagePathField.getText()
            );

            // 保存到数据库
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO certificates (user_id, title, description, credit, image_path, status) " +
                         "VALUES (?, ?, ?, ?, ?, ?)")) {
                
                stmt.setString(1, cert.getUserId());
                stmt.setString(2, cert.getTitle());
                stmt.setString(3, cert.getDescription());
                stmt.setDouble(4, cert.getCredit());
                stmt.setString(5, cert.getImagePath());
                stmt.setString(6, cert.getStatus());
                
                stmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "证书申请提交成功！");
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "提交失败：" + e.getMessage());
        }
    }
} 