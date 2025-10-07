package view;

import model.CreditApplication;
import model.User;
import service.CreditApplicationService;
import service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class TeacherMainFrame extends JFrame {
    private JPanel contentPanel;
    private User currentTeacher;
    private CreditApplicationService applicationService;
    private UserService userService;
    private JTable applicationTable;
    private DefaultTableModel applicationTableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    private JComboBox<String> statusComboBox;

    public TeacherMainFrame(User teacher) {
        this.currentTeacher = teacher;
        this.applicationService = new CreditApplicationService();
        this.userService = new UserService();

        setTitle("创新学分认证系统 - 教师 - " + teacher.getName());
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        // 创建左侧导航栏
        JPanel navPanel = createNavPanel();
        mainPanel.add(navPanel, BorderLayout.WEST);

        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setLayout(new CardLayout());
        contentPanel.setBackground(Color.WHITE);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // 初始化内容面板
        initContentPanels();

        setContentPane(mainPanel);
    }

    private JPanel createNavPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setPreferredSize(new Dimension(200, getHeight()));
        navPanel.setBackground(new Color(51, 122, 183));
        navPanel.setLayout(new BorderLayout());  // 改用BorderLayout来布局

        // 创建一个面板来包含主要的导航按钮
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(new Color(51, 122, 183));

        // 添加导航按钮
        String[] navItems = {"审核学分", "查看学分明细", "个人信息"};
        for (String item : navItems) {
            JButton navButton = createNavButton(item);
            buttonPanel.add(navButton);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        // 创建返回登录按钮面板
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoutPanel.setBackground(new Color(51, 122, 183));
        JButton logoutButton = new JButton("返回登录");
        logoutButton.setPreferredSize(new Dimension(180, 40));
        logoutButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(217, 83, 79));  // 红色背景
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        
        // 添加返回登录按钮的事件监听
        logoutButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                TeacherMainFrame.this,
                "确定要返回登录界面吗？",
                "确认退出",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                // 关闭当前窗口
                dispose();
                // 打开登录窗口
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });

        logoutPanel.add(logoutButton);

        // 将按钮面板添加到导航面板的顶部，将登出按钮添加到底部
        navPanel.add(buttonPanel, BorderLayout.CENTER);
        navPanel.add(logoutPanel, BorderLayout.SOUTH);

        return navPanel;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(new Color(51, 122, 183));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        button.addActionListener(e -> {
            CardLayout cl = (CardLayout) contentPanel.getLayout();
            cl.show(contentPanel, text);
        });

        return button;
    }

    private void initContentPanels() {
        // 审核学分面板
        JPanel reviewPanel = createReviewPanel();
        contentPanel.add(reviewPanel, "审核学分");

        // 查看学分明细面板
        JPanel detailsPanel = createDetailsPanel();
        contentPanel.add(detailsPanel, "查看学分明细");

        // 个人信息面板
        JPanel profilePanel = createProfilePanel();
        contentPanel.add(profilePanel, "个人信息");
    }

    private JPanel createReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建搜索工具栏
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);

        // 搜索类型选择
        searchTypeComboBox = new JComboBox<>(new String[]{"学号", "姓名", "学院"});
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");

        // 状态筛选
        statusComboBox = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusComboBox.setSelectedItem("待审核");

        searchPanel.add(new JLabel("搜索条件："));
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(new JLabel("状态："));
        searchPanel.add(statusComboBox);

        // 创建申请列表表格
        String[] columnNames = {"学号", "姓名", "学院", "类别", "项目名称", "申请分数", "状态", "操作"};
        applicationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 只有"操作"列可编辑
            }
        };
        applicationTable = new JTable(applicationTableModel);
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        applicationTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        applicationTable.getColumnModel().getColumn(7).setMaxWidth(80);

        // 设置按钮列的渲染器和编辑器
        TableColumn buttonColumn = applicationTable.getColumnModel().getColumn(7);
        buttonColumn.setCellRenderer(new ButtonRenderer());
        buttonColumn.setCellEditor(new ButtonEditor(new JCheckBox(), this::showReviewDialog));

        JScrollPane tableScrollPane = new JScrollPane(applicationTable);

        // 添加事件监听器
        searchButton.addActionListener(e -> refreshApplicationTable());
        statusComboBox.addActionListener(e -> refreshApplicationTable());

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(tableScrollPane, BorderLayout.CENTER);

        // 初始加载数据
        refreshApplicationTable();

        return panel;
    }

    private void refreshApplicationTable() {
        applicationTableModel.setRowCount(0);
        String searchType = (String) searchTypeComboBox.getSelectedItem();
        String searchValue = searchField.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();

        // 转换状态为数据库中的值
        String dbStatus = null;
        if (!"全部".equals(status)) {
            dbStatus = status.equals("待审核") ? "pending" :
                      status.equals("已通过") ? "approved" : "rejected";
        }

        // 获取申请列表
        List<CreditApplication> applications = applicationService.getTeacherApplications(
            currentTeacher.getId(), searchType, searchValue, dbStatus);

        // 填充表格
        for (CreditApplication app : applications) {
            Object[] row = {
                app.getStudentNumber(),
                app.getStudentName(),
                app.getStudentCollege(),
                app.getCategory(),
                app.getItemName(),
                String.format("%.1f", app.getAppliedScore()),
                getStatusText(app.getStatus()),
                "审核"
            };
            applicationTableModel.addRow(row);
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "pending": return "待审核";
            case "approved": return "已通过";
            case "rejected": return "已驳回";
            default: return status;
        }
    }

    private void showReviewDialog(int row) {
        String studentNumber = (String) applicationTable.getValueAt(row, 0);
        String studentName = (String) applicationTable.getValueAt(row, 1);
        String category = (String) applicationTable.getValueAt(row, 3);
        String itemName = (String) applicationTable.getValueAt(row, 4);
        double appliedScore = Double.parseDouble(
            ((String) applicationTable.getValueAt(row, 5)).replace(",", "."));

        // 获取完整的申请信息
        CreditApplication application = applicationService.getApplicationByDetails(
            studentNumber, category, itemName);

        if (application == null) {
            JOptionPane.showMessageDialog(this, "获取申请信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建审核对话框
        JDialog dialog = new JDialog(this, "学分审核", true);
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 基本信息
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("学生："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(studentName + " (" + studentNumber + ")"), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("认证类别："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(category), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("项目名称："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(itemName), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("申请分数："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("%.1f", appliedScore)), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("认定内容："), gbc);
        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(application.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        contentScrollPane.setPreferredSize(new Dimension(400, 100));
        panel.add(contentScrollPane, gbc);

        // 认证材料
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("认证材料："), gbc);
        gbc.gridx = 1;
        JPanel materialPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel materialLabel = new JLabel(application.getMaterialsPath());
        JButton downloadButton = new JButton("下载");
        materialPanel.add(materialLabel);
        materialPanel.add(downloadButton);
        panel.add(materialPanel, gbc);

        // 认定分数
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("认定分数："), gbc);
        gbc.gridx = 1;
        JSpinner scoreSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 5.0, 0.5));
        panel.add(scoreSpinner, gbc);

        // 审核意见
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("审核意见："), gbc);
        gbc.gridx = 1;
        JTextArea feedbackArea = new JTextArea(4, 30);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        JScrollPane feedbackScrollPane = new JScrollPane(feedbackArea);
        panel.add(feedbackScrollPane, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton approveButton = new JButton("通过");
        JButton rejectButton = new JButton("驳回");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(cancelButton);

        // 下载按钮事件
        downloadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(Paths.get(application.getMaterialsPath()).getFileName().toString()));
            if (fileChooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    Files.copy(Paths.get(application.getMaterialsPath()), 
                              fileChooser.getSelectedFile().toPath());
                    JOptionPane.showMessageDialog(dialog, "文件下载成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(dialog, "文件下载失败：" + ex.getMessage(), 
                                               "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 通过按钮事件
        approveButton.addActionListener(e -> {
            double approvedScore = (Double) scoreSpinner.getValue();
            String feedback = feedbackArea.getText().trim();
            
            if (approvedScore <= 0) {
                JOptionPane.showMessageDialog(dialog, "请输入认定分数！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (feedback.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写审核意见！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            application.setApprovedScore(approvedScore);
            application.setFeedback(feedback);
            application.setStatus("approved");

            if (applicationService.updateApplication(application)) {
                JOptionPane.showMessageDialog(dialog, "审核完成！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshApplicationTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "审核失败，请重试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 驳回按钮事件
        rejectButton.addActionListener(e -> {
            String feedback = feedbackArea.getText().trim();
            
            if (feedback.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写审核意见！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            application.setApprovedScore(0.0);
            application.setFeedback(feedback);
            application.setStatus("rejected");

            if (applicationService.updateApplication(application)) {
                JOptionPane.showMessageDialog(dialog, "审核完成！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshApplicationTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "审核失败，请重试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());

        // 设置对话框内容
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);

        dialog.setVisible(true);
    }

    // 表格按钮渲染器
    private class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFocusPainted(false);
            setBorderPainted(true);
            setBackground(new Color(240, 240, 240));  // 浅灰色背景
            setForeground(Color.BLACK);
            setFont(new Font("微软雅黑", Font.PLAIN, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("审核");
            setForeground(Color.BLACK);  // 确保每次渲染时都设置黑色
            return this;
        }
    }

    // 表格按钮编辑器
    private class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private boolean isPushed;
        private final ReviewCallback callback;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox, ReviewCallback callback) {
            super(checkBox);
            this.callback = callback;
            button = new JButton();
            button.setOpaque(true);
            button.setFocusPainted(false);
            button.setBorderPainted(true);
            button.setBackground(new Color(240, 240, 240));  // 浅灰色背景
            button.setForeground(Color.BLACK);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            
            button.addActionListener(e -> {
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            button.setText("审核");
            button.setForeground(Color.BLACK);  // 确保编辑状态时也是黑色
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                SwingUtilities.invokeLater(() -> callback.onReview(currentRow));
            }
            isPushed = false;
            return "审核";
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    @FunctionalInterface
    private interface ReviewCallback {
        void onReview(int row);
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);

        searchPanel.add(new JLabel("学生搜索："));
        JTextField searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        JButton refreshButton = new JButton("刷新");
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // 创建表格
        String[] columnNames = {"学号", "姓名", "学院", "申请项目", "申请分数", "认定分数", "成绩等级", "审核状态", "审核日期", "审核意见"};
        DefaultTableModel detailsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable detailsTable = new JTable(detailsTableModel);
        JScrollPane tableScrollPane = new JScrollPane(detailsTable);

        // 创建统计面板
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createTitledBorder("统计信息"));

        JLabel totalAppliedLabel = new JLabel("总申请学分：0.0");
        JLabel totalApprovedLabel = new JLabel("总认定学分：0.0");
        JLabel overallGradeLabel = new JLabel("总体等级：-");

        statsPanel.add(totalAppliedLabel);
        statsPanel.add(Box.createHorizontalStrut(20));
        statsPanel.add(totalApprovedLabel);
        statsPanel.add(Box.createHorizontalStrut(20));
        statsPanel.add(overallGradeLabel);

        // 创建加载数据的方法
        ActionListener loadData = e -> {
            // 清空表格
            detailsTableModel.setRowCount(0);

            // 获取搜索文本
            String searchText = searchField.getText().trim();
            
            // 获取学生的申请记录
            List<CreditApplication> applications;
            if (searchText.isEmpty()) {
                // 如果没有搜索文本，获取所有记录
                applications = applicationService.getTeacherApplications(
                    currentTeacher.getId(), null, null, null);
            } else {
                // 如果有搜索文本，按学号搜索
                applications = applicationService.getTeacherApplications(
                    currentTeacher.getId(), "学号", searchText, null);
            }

            if (applications.isEmpty() && !searchText.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "未找到相关记录！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 计算统计信息
            double totalApplied = 0.0;
            double totalApproved = 0.0;

            // 填充表格
            for (CreditApplication app : applications) {
                Object[] row = {
                    app.getStudentNumber(),
                    app.getStudentName(),
                    app.getStudentCollege(),
                    app.getCategory() + "-" + app.getItemName(),
                    String.format("%.1f", app.getAppliedScore()),
                    app.getStatus().equals("approved") ? String.format("%.1f", app.getApprovedScore()) : "-",
                    app.getStatus().equals("approved") ? app.getGrade() : "-",
                    getStatusText(app.getStatus()),
                    app.getUpdatedAt() != null ? app.getUpdatedAt().toString() : "-",
                    app.getFeedback() != null ? app.getFeedback() : "-"
                };
                detailsTableModel.addRow(row);

                totalApplied += app.getAppliedScore();
                if (app.getStatus().equals("approved")) {
                    totalApproved += app.getApprovedScore();
                }
            }

            // 更新统计信息
            totalAppliedLabel.setText(String.format("总申请学分：%.1f", totalApplied));
            totalApprovedLabel.setText(String.format("总认定学分：%.1f", totalApproved));
            overallGradeLabel.setText("总体等级：" + calculateOverallGrade(totalApproved));
        };

        // 搜索按钮事件
        searchButton.addActionListener(e -> {
            if (searchField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(panel, "请输入搜索内容！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            loadData.actionPerformed(e);
        });

        // 刷新按钮事件
        refreshButton.addActionListener(loadData);

        // 布局
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(tableScrollPane, BorderLayout.CENTER);
        panel.add(statsPanel, BorderLayout.SOUTH);

        // 初始加载数据
        loadData.actionPerformed(null);

        return panel;
    }

    private String calculateOverallGrade(double totalScore) {
        if (totalScore >= 7.0) {
            return "优秀";
        } else if (totalScore >= 6.0) {
            return "良好";
        } else if (totalScore >= 5.0) {
            return "中等";
        } else if (totalScore >= 4.0) {
            return "及格";
        } else {
            return "不及格";
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 用户名（不可修改）
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        usernameField.setText(currentTeacher.getUsername());
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);

        // 姓名
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        nameField.setText(currentTeacher.getName());
        formPanel.add(nameField, gbc);

        // 所属学院
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("所属学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(20);
        collegeField.setText(currentTeacher.getCollege());
        formPanel.add(collegeField, gbc);

        // 原密码
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("原密码："), gbc);
        gbc.gridx = 1;
        JPasswordField oldPasswordField = new JPasswordField(20);
        formPanel.add(oldPasswordField, gbc);

        // 新密码
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField newPasswordField = new JPasswordField(20);
        formPanel.add(newPasswordField, gbc);

        // 确认新密码
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("确认新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        JButton updateButton = new JButton("更新信息");
        buttonPanel.add(updateButton);

        // 更新按钮事件
        updateButton.addActionListener(e -> {
            // 获取表单数据
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // 验证表单
            if (name.isEmpty() || college.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "姓名和学院不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 如果输入了密码，则验证密码
            if (!oldPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty()) {
                if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "修改密码时，所有密码字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(panel, "两次输入的新密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (newPassword.length() < 6) {
                    JOptionPane.showMessageDialog(panel, "新密码长度不能少于6位！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // 更新用户信息
            currentTeacher.setName(name);
            currentTeacher.setCollege(college);
            if (!oldPassword.isEmpty()) {
                currentTeacher.setPassword(newPassword);
            }

            // 调用服务更新信息
            boolean success = userService.updateUser(currentTeacher, oldPassword);
            if (success) {
                JOptionPane.showMessageDialog(panel, "信息更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                // 清空密码字段
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(panel, "信息更新失败，请检查原密码是否正确！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 布局
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(formPanel);

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
} 