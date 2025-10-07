package view;

import model.Activity;
import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ActivityDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField locationField;
    private JTextField creditField;
    private JComboBox<String> statusCombo;
    private JComboBox<String> organizationCombo;
    
    private Activity activity;
    private User currentUser;
    private boolean isEdit;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private String defaultStatus = "approved";

    public ActivityDialog(JFrame parent, User user, Activity activity) {
        this(parent, user, activity, null);
    }

    public ActivityDialog(JFrame parent, User user, Activity activity, String defaultStatus) {
        super(parent, activity == null ? "添加活动" : "编辑活动", true);
        this.currentUser = user;
        this.activity = activity;
        this.isEdit = activity != null;
        if (defaultStatus != null) {
            this.defaultStatus = defaultStatus;
        }
        initializeUI();
        if (isEdit) {
            loadActivityData();
        }
    }

    // 新增构造方法，支持锁定组织
    public ActivityDialog(JFrame parent, User user, Activity activity, String defaultStatus, Integer lockOrgId, String lockOrgName, boolean lockOrganization) {
        super(parent, activity == null ? "添加活动" : "编辑活动", true);
        this.currentUser = user;
        this.activity = activity;
        this.isEdit = activity != null;
        if (defaultStatus != null) {
            this.defaultStatus = defaultStatus;
        }
        initializeUI();
        if (lockOrganization && lockOrgId != null && lockOrgName != null) {
            organizationCombo.removeAllItems();
            organizationCombo.addItem(lockOrgId + " - " + lockOrgName);
            organizationCombo.setSelectedIndex(0);
            organizationCombo.setEnabled(false);
        }
        if (isEdit) {
            loadActivityData();
        }
    }

    private void initializeUI() {
        setSize(400, 500);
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
        formPanel.add(new JLabel("活动标题："), gbc);
        gbc.gridx = 1;
        titleField = new JTextField(20);
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("活动描述："), gbc);
        gbc.gridx = 1;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("开始时间："), gbc);
        gbc.gridx = 1;
        startTimeField = new JTextField(20);
        startTimeField.setToolTipText("格式：yyyy-MM-dd HH:mm");
        formPanel.add(startTimeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("结束时间："), gbc);
        gbc.gridx = 1;
        endTimeField = new JTextField(20);
        endTimeField.setToolTipText("格式：yyyy-MM-dd HH:mm");
        formPanel.add(endTimeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("地点："), gbc);
        gbc.gridx = 1;
        locationField = new JTextField(20);
        formPanel.add(locationField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("学分："), gbc);
        gbc.gridx = 1;
        creditField = new JTextField(20);
        formPanel.add(creditField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(new JLabel("状态："), gbc);
        gbc.gridx = 1;
        statusCombo = new JComboBox<>(new String[]{"pending", "approved", "rejected", "completed"});
        formPanel.add(statusCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        formPanel.add(new JLabel("组织："), gbc);
        gbc.gridx = 1;
        organizationCombo = new JComboBox<>();
        loadOrganizations();
        formPanel.add(organizationCombo, gbc);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> saveActivity());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 添加面板到对话框
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        if (!isEdit) {
            statusCombo.setSelectedItem(defaultStatus);
        }
    }

    private void loadOrganizations() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT org_id, org_name FROM organizations")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                organizationCombo.addItem(rs.getInt("org_id") + " - " + rs.getString("org_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载组织列表失败：" + e.getMessage());
        }
    }

    private void loadActivityData() {
        titleField.setText(activity.getTitle());
        descriptionArea.setText(activity.getDescription());
        startTimeField.setText(dateFormat.format(activity.getStartTime()));
        endTimeField.setText(dateFormat.format(activity.getEndTime()));
        locationField.setText(activity.getLocation());
        creditField.setText(String.valueOf(activity.getCredit()));
        statusCombo.setSelectedItem(activity.getStatus());
        
        // 设置组织
        for (int i = 0; i < organizationCombo.getItemCount(); i++) {
            String item = organizationCombo.getItemAt(i);
            if (item.startsWith(activity.getOrgId() + " - ")) {
                organizationCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveActivity() {
        try {
            // 验证输入
            if (titleField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("活动标题不能为空！");
            }

            Date startTime = dateFormat.parse(startTimeField.getText());
            Date endTime = dateFormat.parse(endTimeField.getText());
            double credit = Double.parseDouble(creditField.getText());

            if (startTime.after(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间！");
            }

            String selectedOrg = (String) organizationCombo.getSelectedItem();
            int orgId = Integer.parseInt(selectedOrg.split(" - ")[0]);

            // 保存到数据库
            try (Connection conn = DatabaseUtil.getConnection()) {
                if (isEdit) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE activities SET title = ?, description = ?, start_time = ?, " +
                            "end_time = ?, location = ?, credit = ?, status = ?, org_id = ? " +
                            "WHERE activity_id = ?")) {
                        
                        stmt.setString(1, titleField.getText());
                        stmt.setString(2, descriptionArea.getText());
                        stmt.setTimestamp(3, new Timestamp(startTime.getTime()));
                        stmt.setTimestamp(4, new Timestamp(endTime.getTime()));
                        stmt.setString(5, locationField.getText());
                        stmt.setDouble(6, credit);
                        stmt.setString(7, (String) statusCombo.getSelectedItem());
                        stmt.setInt(8, orgId);
                        stmt.setInt(9, activity.getActivityId());
                        
                        stmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO activities (title, description, start_time, end_time, " +
                            "location, credit, status, org_id, creator_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                        
                        stmt.setString(1, titleField.getText());
                        stmt.setString(2, descriptionArea.getText());
                        stmt.setTimestamp(3, new Timestamp(startTime.getTime()));
                        stmt.setTimestamp(4, new Timestamp(endTime.getTime()));
                        stmt.setString(5, locationField.getText());
                        stmt.setDouble(6, credit);
                        stmt.setString(7, (String) statusCombo.getSelectedItem());
                        stmt.setInt(8, orgId);
                        stmt.setString(9, currentUser.getUserId());
                        
                        stmt.executeUpdate();
                    }
                }
                
                JOptionPane.showMessageDialog(this, "活动保存成功！");
                dispose();
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "时间格式错误，请使用 yyyy-MM-dd HH:mm 格式！");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "学分必须是数字！");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage());
        }
    }
} 