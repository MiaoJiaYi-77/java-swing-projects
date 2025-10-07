package view;

import model.CreditApplication;
import model.CreditStandard;
import model.User;
import service.CreditApplicationService;
import service.CreditStandardService;
import service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

public class StudentMainFrame extends JFrame {
    private JPanel contentPanel;
    private CreditStandardService standardService;
    private CreditApplicationService applicationService;
    private JTable standardTable;
    private DefaultTableModel standardTableModel;
    private JTextArea descriptionArea;
    private User currentStudent;
    private JTable applicationTable;
    private DefaultTableModel applicationTableModel;
    private double totalScore = 0.0;
    private UserService userService;

    public StudentMainFrame(User student) {
        this.currentStudent = student;
        this.userService = new UserService();
        standardService = new CreditStandardService();
        applicationService = new CreditApplicationService();
        
        setTitle("创新学分认证系统 - 学生 - " + student.getName());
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
        navPanel.setLayout(new BorderLayout());

        // 创建一个面板来包含主要的导航按钮
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(new Color(51, 122, 183));

        // 添加导航按钮
        String[] navItems = {"申请学分", "查看申请记录", "个人信息"};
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
                StudentMainFrame.this,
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
        // 申请学分面板
        JPanel applyPanel = createApplyPanel();
        contentPanel.add(applyPanel, "申请学分");

        // 查看申请记录面板
        JPanel recordPanel = createStandardPanel();
        contentPanel.add(recordPanel, "查看申请记录");

        // 个人信息面板
        JPanel profilePanel = createProfilePanel();
        contentPanel.add(profilePanel, "个人信息");
    }

    private JPanel createStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 类别筛选
        JLabel categoryLabel = new JLabel("类别：");
        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem("全部");
        for (String category : standardService.getAllCategories()) {
            categoryComboBox.addItem(category);
        }
        
        toolBar.add(categoryLabel);
        toolBar.add(categoryComboBox);

        // 创建表格
        String[] columnNames = {"类别", "项目名称", "最高分数"};
        standardTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        standardTable = new JTable(standardTableModel);
        standardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(standardTable);

        // 创建详情面板
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("认证标准详情"));
        
        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionArea);
        
        detailPanel.add(descriptionScrollPane, BorderLayout.CENTER);

        // 使用JSplitPane分割表格和详情
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScrollPane, detailPanel);
        splitPane.setResizeWeight(0.6);

        // 添加事件监听器
        categoryComboBox.addActionListener(e -> refreshStandardTable((String) categoryComboBox.getSelectedItem()));
        
        standardTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = standardTable.getSelectedRow();
                if (selectedRow != -1) {
                    String category = (String) standardTable.getValueAt(selectedRow, 0);
                    String itemName = (String) standardTable.getValueAt(selectedRow, 1);
                    List<CreditStandard> standards = standardService.getStandardsByCategory(category);
                    for (CreditStandard standard : standards) {
                        if (standard.getItemName().equals(itemName)) {
                            descriptionArea.setText(standard.getDescription());
                            break;
                        }
                    }
                }
            }
        });

        // 初始加载数据
        refreshStandardTable("全部");

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void refreshStandardTable(String category) {
        standardTableModel.setRowCount(0);
        List<CreditStandard> standards;
        
        if ("全部".equals(category)) {
            standards = standardService.getAllStandards();
        } else {
            standards = standardService.getStandardsByCategory(category);
        }
        
        for (CreditStandard standard : standards) {
            Object[] row = {
                standard.getCategory(),
                standard.getItemName(),
                String.format("%.1f", standard.getMaxScore())
            };
            standardTableModel.addRow(row);
        }
        
        // 清空详情区域
        descriptionArea.setText("");
    }

    private JPanel createApplyPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加申请项");
        JButton submitButton = new JButton("提交申请");
        JLabel totalScoreLabel = new JLabel("申请总分：0.0");
        
        toolBar.add(addButton);
        toolBar.add(Box.createRigidArea(new Dimension(20, 0)));
        toolBar.add(submitButton);
        toolBar.add(Box.createRigidArea(new Dimension(20, 0)));
        toolBar.add(totalScoreLabel);

        // 创建申请表格
        String[] columnNames = {"类别", "项目名称", "申请分数", "认定内容", "认证材料", "操作"};
        applicationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(applicationTableModel);
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(applicationTable);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddApplicationDialog(totalScoreLabel));
        submitButton.addActionListener(e -> submitApplication());

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(tableScrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void showAddApplicationDialog(JLabel totalScoreLabel) {
        // 获取学生的导师
        User teacher = applicationService.getStudentTeacher(currentStudent.getId());
        if (teacher == null) {
            JOptionPane.showMessageDialog(this, "您还没有分配导师，请联系管理员！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "添加申请项", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 导师信息（只读）
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("审核教师："), gbc);
        gbc.gridx = 1;
        JTextField teacherField = new JTextField(teacher.getName() + " (" + teacher.getStudentId() + ")");
        teacherField.setEditable(false);
        panel.add(teacherField, gbc);

        // 选择认证标准
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("认证类别："), gbc);
        gbc.gridx = 1;
        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem("请选择类别");
        for (String category : standardService.getAllCategories()) {
            categoryComboBox.addItem(category);
        }
        panel.add(categoryComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("认证项目："), gbc);
        gbc.gridx = 1;
        DefaultComboBoxModel<CreditStandard> standardModel = new DefaultComboBoxModel<>();
        JComboBox<CreditStandard> standardComboBox = new JComboBox<>(standardModel);
        standardComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof CreditStandard) {
                    value = ((CreditStandard) value).getItemName();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        standardComboBox.setEnabled(false);
        panel.add(standardComboBox, gbc);

        // 申请分数
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("申请分数："), gbc);
        gbc.gridx = 1;
        JSpinner scoreSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 5.0, 0.5));
        scoreSpinner.setEnabled(false);
        panel.add(scoreSpinner, gbc);

        // 认定内容
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("认定内容："), gbc);
        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(5, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        panel.add(contentScrollPane, gbc);

        // 认证材料
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("认证材料："), gbc);
        gbc.gridx = 1;
        JPanel filePanel = new JPanel(new BorderLayout());
        JTextField fileField = new JTextField();
        fileField.setEditable(false);
        JButton browseButton = new JButton("浏览");
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);
        panel.add(filePanel, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        // 事件处理
        categoryComboBox.addActionListener(e -> {
            String selectedCategory = (String) categoryComboBox.getSelectedItem();
            standardModel.removeAllElements();
            if (!"请选择类别".equals(selectedCategory)) {
                List<CreditStandard> standards = standardService.getStandardsByCategory(selectedCategory);
                for (CreditStandard standard : standards) {
                    standardModel.addElement(standard);
                }
                standardComboBox.setEnabled(true);
            } else {
                standardComboBox.setEnabled(false);
            }
        });

        standardComboBox.addActionListener(e -> {
            CreditStandard selectedStandard = (CreditStandard) standardComboBox.getSelectedItem();
            if (selectedStandard != null) {
                SpinnerNumberModel model = (SpinnerNumberModel) scoreSpinner.getModel();
                model.setMaximum(selectedStandard.getMaxScore());
                scoreSpinner.setEnabled(true);
            } else {
                scoreSpinner.setEnabled(false);
            }
        });

        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择认证材料");
            if (fileChooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                fileField.setText(file.getAbsolutePath());
            }
        });

        confirmButton.addActionListener(e -> {
            String category = (String) categoryComboBox.getSelectedItem();
            CreditStandard standard = (CreditStandard) standardComboBox.getSelectedItem();
            double score = (Double) scoreSpinner.getValue();
            String content = contentArea.getText().trim();
            String materialsPath = fileField.getText();

            if ("请选择类别".equals(category) || standard == null || content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写完整信息！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 添加到表格
            Object[] row = {
                category,
                standard.getItemName(),
                String.format("%.1f", score),
                content,
                materialsPath,
                "删除"
            };
            applicationTableModel.addRow(row);
            totalScore += score;
            totalScoreLabel.setText(String.format("申请总分：%.1f", totalScore));

            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        // 添加删除按钮的点击事件
        applicationTable.getColumn("操作").setCellRenderer(new ButtonRenderer());
        applicationTable.getColumn("操作").setCellEditor(new ButtonEditor(new JCheckBox(), totalScoreLabel));

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void submitApplication() {
        if (applicationTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "请至少添加一个申请项！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要提交申请吗？提交后将无法修改。", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 获取学生的导师
        User teacher = applicationService.getStudentTeacher(currentStudent.getId());
        if (teacher == null) {
            JOptionPane.showMessageDialog(this, "您还没有分配导师，请联系管理员！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean allSuccess = true;
        for (int i = 0; i < applicationTableModel.getRowCount(); i++) {
            String category = (String) applicationTableModel.getValueAt(i, 0);
            String itemName = (String) applicationTableModel.getValueAt(i, 1);
            double score = Double.parseDouble((String) applicationTableModel.getValueAt(i, 2));
            String content = (String) applicationTableModel.getValueAt(i, 3);
            String materialsPath = (String) applicationTableModel.getValueAt(i, 4);

            // 获取标准ID
            List<CreditStandard> standards = standardService.getStandardsByCategory(category);
            CreditStandard standard = null;
            for (CreditStandard s : standards) {
                if (s.getItemName().equals(itemName)) {
                    standard = s;
                    break;
                }
            }

            if (standard == null) {
                allSuccess = false;
                continue;
            }

            // 创建申请
            CreditApplication application = new CreditApplication();
            application.setStudentId(currentStudent.getId());
            application.setTeacherId(teacher.getId());
            application.setStandardId(standard.getId());
            application.setAppliedScore(score);
            application.setContent(content);
            application.setMaterialsPath(materialsPath);

            if (!applicationService.createApplication(application)) {
                allSuccess = false;
            }
        }

        if (allSuccess) {
            JOptionPane.showMessageDialog(this, "申请提交成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            // 清空表格和总分
            applicationTableModel.setRowCount(0);
            totalScore = 0.0;
        } else {
            JOptionPane.showMessageDialog(this, "部分申请项提交失败，请重试！", "错误", JOptionPane.ERROR_MESSAGE);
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
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名（只读）
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(currentStudent.getUsername());
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);

        // 姓名
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(currentStudent.getName());
        formPanel.add(nameField, gbc);

        // 学院
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(currentStudent.getCollege());
        formPanel.add(collegeField, gbc);

        // 学号（只读）
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        JTextField studentIdField = new JTextField(currentStudent.getStudentId());
        studentIdField.setEditable(false);
        formPanel.add(studentIdField, gbc);

        // 原密码
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("原密码："), gbc);
        gbc.gridx = 1;
        JPasswordField oldPasswordField = new JPasswordField();
        formPanel.add(oldPasswordField, gbc);

        // 新密码
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField newPasswordField = new JPasswordField();
        formPanel.add(newPasswordField, gbc);

        // 确认新密码
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("确认新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField();
        formPanel.add(confirmPasswordField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        JButton saveButton = new JButton("保存修改");
        buttonPanel.add(saveButton);

        // 保存按钮事件
        saveButton.addActionListener(e -> {
            // 获取表单数据
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // 验证表单
            if (name.isEmpty() || college.isEmpty()) {
                JOptionPane.showMessageDialog(this, "姓名和学院不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 如果输入了密码，则验证密码
            if (!oldPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty()) {
                if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "修改密码时，所有密码字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(this, "两次输入的新密码不一致！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (newPassword.length() < 6) {
                    JOptionPane.showMessageDialog(this, "新密码长度不能少于6位！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // 更新用户信息
            currentStudent.setName(name);
            currentStudent.setCollege(college);
            
            // 调用服务更新信息
            if (userService.updateUser(currentStudent, oldPassword, newPassword)) {
                JOptionPane.showMessageDialog(this, "个人信息更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                // 清空密码字段
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "更新失败，请检查原密码是否正确！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 将表单面板放在滚动面板中
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);

        // 布局
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // 表格按钮渲染器
    private class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("删除");
            return this;
        }
    }

    // 表格按钮编辑器
    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private JLabel totalScoreLabel;

        public ButtonEditor(JCheckBox checkBox, JLabel totalScoreLabel) {
            super(checkBox);
            this.totalScoreLabel = totalScoreLabel;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = "删除";
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = applicationTable.getSelectedRow();
                double score = Double.parseDouble((String) applicationTableModel.getValueAt(row, 2));
                applicationTableModel.removeRow(row);
                totalScore -= score;
                totalScoreLabel.setText(String.format("申请总分：%.1f", totalScore));
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}