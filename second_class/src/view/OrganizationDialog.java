package view;

import model.Organization;
import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class OrganizationDialog extends JDialog {
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JComboBox<String> leaderCombo;
    
    private Organization organization;
    private boolean isEdit;

    public OrganizationDialog(JFrame parent, Organization organization) {
        super(parent, organization == null ? "添加组织" : "编辑组织", true);
        this.organization = organization;
        this.isEdit = organization != null;
        
        initializeUI();
        if (isEdit) {
            loadOrganizationData();
        }
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加表单字段
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("组织名称："), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("组织描述："), gbc);
        gbc.gridx = 1;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("负责人："), gbc);
        gbc.gridx = 1;
        leaderCombo = new JComboBox<>();
        loadUsers();
        formPanel.add(leaderCombo, gbc);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveOrganization());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 添加面板到对话框
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT user_id, name FROM users WHERE role IN ('student', 'teacher')")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                leaderCombo.addItem(rs.getString("user_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载用户列表失败：" + e.getMessage());
        }
    }

    private void loadOrganizationData() {
        nameField.setText(organization.getOrgName());
        descriptionArea.setText(organization.getDescription());
        
        // 设置负责人
        for (int i = 0; i < leaderCombo.getItemCount(); i++) {
            String item = leaderCombo.getItemAt(i);
            if (item.startsWith(organization.getLeaderId() + " - ")) {
                leaderCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveOrganization() {
        try {
            // 验证输入
            if (nameField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("组织名称不能为空！");
            }

            String selectedLeader = (String) leaderCombo.getSelectedItem();
            String leaderId = selectedLeader.split(" - ")[0];

            // 保存到数据库
            try (Connection conn = DatabaseUtil.getConnection()) {
                if (isEdit) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE organizations SET org_name = ?, description = ?, leader_id = ? " +
                            "WHERE org_id = ?")) {
                        
                        stmt.setString(1, nameField.getText());
                        stmt.setString(2, descriptionArea.getText());
                        stmt.setString(3, leaderId);
                        stmt.setInt(4, organization.getOrgId());
                        
                        stmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO organizations (org_name, description, leader_id) " +
                            "VALUES (?, ?, ?)")) {
                        
                        stmt.setString(1, nameField.getText());
                        stmt.setString(2, descriptionArea.getText());
                        stmt.setString(3, leaderId);
                        
                        stmt.executeUpdate();
                    }
                }
                
                JOptionPane.showMessageDialog(this, "组织保存成功！");
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
        }
    }
} 