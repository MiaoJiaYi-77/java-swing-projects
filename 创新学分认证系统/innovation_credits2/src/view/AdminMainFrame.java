package view;

import model.User;
import model.CreditStandard;
import service.UserService;
import service.CreditStandardService;
import service.CreditApplicationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminMainFrame extends JFrame {
    private User currentAdmin;
    private UserService userService;
    private CreditStandardService standardService;
    private CreditApplicationService applicationService = new CreditApplicationService();
    private JPanel contentPanel;
    private JTable teacherTable;
    private JTable studentTable;
    private JTable standardTable;
    private JTable statisticsTable;
    private DefaultTableModel teacherTableModel;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel standardTableModel;
    private DefaultTableModel statisticsTableModel;
    private JComboBox<String> statusComboBox;
    private JComboBox<String> gradeComboBox;

    public AdminMainFrame(User admin) {
        this.currentAdmin = admin;
        this.userService = new UserService();
        this.standardService = new CreditStandardService();
        
        setTitle("创新学分认证系统 - 管理员 - " + admin.getName());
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
        String[] navItems = {"教师管理", "学生管理", "认证标准管理", "个人信息", "统计"};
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
                AdminMainFrame.this,
                "确定要返回登录界面吗？",
                "确认退出",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        logoutPanel.add(logoutButton);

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
            switch (text) {
                case "教师管理":
                    refreshTeacherTable();
                    break;
                case "学生管理":
                    refreshStudentTable();
                    break;
                case "认证标准管理":
                    refreshStandardTable();
                    break;
                case "统计":
                    refreshStatisticsTable();
                    break;
            }
        });

        return button;
    }

    private void initContentPanels() {
        // 教师管理面板
        JPanel teacherPanel = createTeacherPanel();
        contentPanel.add(teacherPanel, "教师管理");

        // 学生管理面板
        JPanel studentPanel = createStudentPanel();
        contentPanel.add(studentPanel, "学生管理");

        // 认证标准管理面板
        JPanel standardPanel = createStandardPanel();
        contentPanel.add(standardPanel, "认证标准管理");

        // 个人信息面板
        JPanel profilePanel = createProfilePanel();
        contentPanel.add(profilePanel, "个人信息");

        // 统计面板
        JPanel statisticsPanel = createStatisticsPanel();
        contentPanel.add(statisticsPanel, "统计");
    }

    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加教师");
        JButton editButton = new JButton("修改信息");
        JButton deleteButton = new JButton("删除教师");
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);

        // 创建表格
        String[] columnNames = {"ID", "用户名", "姓名", "学院", "工号"};
        teacherTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teacherTable = new JTable(teacherTableModel);
        JScrollPane scrollPane = new JScrollPane(teacherTable);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddTeacherDialog());
        editButton.addActionListener(e -> showEditTeacherDialog());
        deleteButton.addActionListener(e -> deleteSelectedTeacher());

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加学生");
        JButton editButton = new JButton("修改信息");
        JButton deleteButton = new JButton("删除学生");
        JButton assignButton = new JButton("分配导师");
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(assignButton);

        // 创建表格
        String[] columnNames = {"ID", "用户名", "姓名", "学院", "学号", "导师"};
        studentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentTableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddStudentDialog());
        editButton.addActionListener(e -> showEditStudentDialog());
        deleteButton.addActionListener(e -> deleteSelectedStudent());
        assignButton.addActionListener(e -> showAssignTeacherDialog());

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("添加标准");
        JButton editButton = new JButton("修改标准");
        JButton deleteButton = new JButton("删除标准");
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);

        // 创建表格
        String[] columnNames = {"ID", "类别", "项目名称", "最高分数", "描述"};
        standardTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        standardTable = new JTable(standardTableModel);
        JScrollPane scrollPane = new JScrollPane(standardTable);

        // 添加按钮事件
        addButton.addActionListener(e -> showAddStandardDialog());
        editButton.addActionListener(e -> showEditStandardDialog());
        deleteButton.addActionListener(e -> deleteSelectedStandard());

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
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

        // 用户名（不可修改）
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        usernameField.setText(currentAdmin.getUsername());
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);

        // 姓名
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        nameField.setText(currentAdmin.getName());
        formPanel.add(nameField, gbc);

        // 原密码
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("原密码："), gbc);
        gbc.gridx = 1;
        JPasswordField oldPasswordField = new JPasswordField(20);
        formPanel.add(oldPasswordField, gbc);

        // 新密码
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField newPasswordField = new JPasswordField(20);
        formPanel.add(newPasswordField, gbc);

        // 确认新密码
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("确认新密码："), gbc);
        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        JButton saveButton = new JButton("保存修改");
        buttonPanel.add(saveButton);

        // 保存按钮事件
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "姓名不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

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

            currentAdmin.setName(name);
            if (!oldPassword.isEmpty()) {
                currentAdmin.setPassword(newPassword);
            }

            if (userService.updateUser(currentAdmin, oldPassword)) {
                JOptionPane.showMessageDialog(panel, "信息更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(panel, "更新失败，请检查原密码是否正确！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(formPanel);

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusComboBox = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已拒绝"});
        gradeComboBox = new JComboBox<>(new String[]{"全部", "优秀", "良好", "中等", "及格", "不及格"});
        JButton queryButton = new JButton("查询");
        JButton exportButton = new JButton("导出CSV");
        toolBar.add(new JLabel("审核状态："));
        toolBar.add(statusComboBox);
        toolBar.add(new JLabel("成绩等级："));
        toolBar.add(gradeComboBox);
        toolBar.add(queryButton);
        toolBar.add(exportButton);

        // 表格
        String[] columnNames = {"学号", "姓名", "类别", "项目名称", "申请分数", "审核分数", "成绩等级", "审核状态", "导师", "申请时间", "更新时间"};
        statisticsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statisticsTable = new JTable(statisticsTableModel);
        JScrollPane scrollPane = new JScrollPane(statisticsTable);

        // 查询按钮事件
        queryButton.addActionListener(e -> refreshStatisticsTable());
        // 导出按钮事件
        exportButton.addActionListener(e -> exportStatisticsToCSV());

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshTeacherTable() {
        teacherTableModel.setRowCount(0);
        List<User> teachers = userService.getAllTeachers();
        for (User teacher : teachers) {
            Object[] row = {
                teacher.getId(),
                teacher.getUsername(),
                teacher.getName(),
                teacher.getCollege(),
                teacher.getStudentId()
            };
            teacherTableModel.addRow(row);
        }
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        List<User> students = userService.getAllStudents();
        for (User student : students) {
            User teacher = userService.getStudentTeacher(student.getId());
            String teacherName = teacher != null ? teacher.getName() : "未分配";
            
            Object[] row = {
                student.getId(),
                student.getUsername(),
                student.getName(),
                student.getCollege(),
                student.getStudentId(),
                teacherName
            };
            studentTableModel.addRow(row);
        }
    }

    private void refreshStandardTable() {
        standardTableModel.setRowCount(0);
        List<CreditStandard> standards = standardService.getAllStandards();
        for (CreditStandard standard : standards) {
            Object[] row = {
                standard.getId(),
                standard.getCategory(),
                standard.getItemName(),
                standard.getMaxScore(),
                standard.getDescription()
            };
            standardTableModel.addRow(row);
        }
    }

    private void refreshStatisticsTable() {
        statisticsTableModel.setRowCount(0);
        String status = statusComboBox.getSelectedItem().toString();
        String grade = gradeComboBox.getSelectedItem().toString();
        List<model.CreditApplication> applications;
        // 中文转英文映射
        String statusEn = status;
        if ("待审核".equals(status)) statusEn = "pending";
        else if ("已通过".equals(status)) statusEn = "approved";
        else if ("已拒绝".equals(status)) statusEn = "rejected";
        else if ("全部".equals(status)) statusEn = "全部";
        if (!"全部".equals(status) && "全部".equals(grade)) {
            applications = applicationService.getApplicationsByStatus(statusEn);
        } else if ("全部".equals(status) && !"全部".equals(grade)) {
            applications = applicationService.getApplicationsByGrade(grade);
        } else if (!"全部".equals(status) && !"全部".equals(grade)) {
            applications = applicationService.getApplicationsByStatus(statusEn);
            applications.removeIf(app -> app.getGrade() == null || !app.getGrade().equals(grade));
        } else {
            applications = applicationService.getAllApplications();
        }
        for (model.CreditApplication app : applications) {
            // 状态英文转中文
            String statusZh = app.getStatus();
            if ("pending".equals(statusZh)) statusZh = "待审核";
            else if ("approved".equals(statusZh)) statusZh = "已通过";
            else if ("rejected".equals(statusZh)) statusZh = "已拒绝";
            statisticsTableModel.addRow(new Object[]{
                app.getStudentNumber(),
                app.getStudentName(),
                app.getCategory(),
                app.getItemName(),
                app.getAppliedScore(),
                app.getApprovedScore(),
                app.getGrade(),
                statusZh,
                app.getTeacherName(),
                app.getCreatedAt(),
                app.getUpdatedAt()
            });
        }
    }

    private void exportStatisticsToCSV() {
        String status = statusComboBox.getSelectedItem().toString();
        String grade = gradeComboBox.getSelectedItem().toString();
        // 中文转英文映射
        String statusEn = status;
        if ("待审核".equals(status)) statusEn = "pending";
        else if ("已通过".equals(status)) statusEn = "approved";
        else if ("已拒绝".equals(status)) statusEn = "rejected";
        else if ("全部".equals(status)) statusEn = "全部";
        List<model.CreditApplication> applications;
        if (!"全部".equals(status) && "全部".equals(grade)) {
            applications = applicationService.getApplicationsByStatus(statusEn);
        } else if ("全部".equals(status) && !"全部".equals(grade)) {
            applications = applicationService.getApplicationsByGrade(grade);
        } else if (!"全部".equals(status) && !"全部".equals(grade)) {
            applications = applicationService.getApplicationsByStatus(statusEn);
            applications.removeIf(app -> app.getGrade() == null || !app.getGrade().equals(grade));
        } else {
            applications = applicationService.getAllApplications();
        }
        // 导出时也将状态转为中文
        StringBuilder csv = new StringBuilder();
        csv.append("学号,姓名,类别,项目名称,申请分数,审核分数,成绩等级,审核状态,导师,申请时间,更新时间\n");
        for (model.CreditApplication app : applications) {
            String statusZh = app.getStatus();
            if ("pending".equals(statusZh)) statusZh = "待审核";
            else if ("approved".equals(statusZh)) statusZh = "已通过";
            else if ("rejected".equals(statusZh)) statusZh = "已拒绝";
            csv.append(String.format("%s,%s,%s,%s,%.1f,%s,%s,%s,%s,%s,%s\n",
                app.getStudentNumber(),
                app.getStudentName(),
                app.getCategory(),
                app.getItemName(),
                app.getAppliedScore(),
                app.getApprovedScore() != null ? String.format("%.1f", app.getApprovedScore()) : "",
                app.getGrade(),
                statusZh,
                app.getTeacherName(),
                app.getCreatedAt(),
                app.getUpdatedAt()
            ));
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存CSV文件");
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            try (java.io.FileWriter fw = new java.io.FileWriter(fileToSave)) {
                fw.write(csv.toString());
                JOptionPane.showMessageDialog(this, "导出成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 对话框方法
    private void showAddTeacherDialog() {
        JDialog dialog = new JDialog(this, "添加教师", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // 姓名
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 学院
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(20);
        formPanel.add(collegeField, gbc);
        
        // 工号
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("工号："), gbc);
        gbc.gridx = 1;
        JTextField teacherIdField = new JTextField(20);
        formPanel.add(teacherIdField, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String teacherId = teacherIdField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || name.isEmpty() || 
                college.isEmpty() || teacherId.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User teacher = new User();
            teacher.setUsername(username);
            teacher.setPassword(password);
            teacher.setName(name);
            teacher.setCollege(college);
            teacher.setStudentId(teacherId);
            
            if (userService.addTeacher(teacher)) {
                JOptionPane.showMessageDialog(dialog, "添加教师成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshTeacherTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "添加教师失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditTeacherDialog() {
        int selectedRow = teacherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的教师！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int teacherId = (int) teacherTable.getValueAt(selectedRow, 0);
        User teacher = userService.getUserById(teacherId);
        if (teacher == null) {
            JOptionPane.showMessageDialog(this, "获取教师信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "修改教师信息", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 姓名
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(teacher.getName(), 20);
        formPanel.add(nameField, gbc);
        
        // 学院
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(teacher.getCollege(), 20);
        formPanel.add(collegeField, gbc);
        
        // 工号
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("工号："), gbc);
        gbc.gridx = 1;
        JTextField teacherIdField = new JTextField(teacher.getStudentId(), 20);
        formPanel.add(teacherIdField, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String teacherIdStr = teacherIdField.getText().trim();
            
            if (name.isEmpty() || college.isEmpty() || teacherIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            teacher.setName(name);
            teacher.setCollege(college);
            teacher.setStudentId(teacherIdStr);
            
            if (userService.updateTeacher(teacher)) {
                JOptionPane.showMessageDialog(dialog, "修改教师信息成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshTeacherTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "修改教师信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedTeacher() {
        int selectedRow = teacherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的教师！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int teacherId = (int) teacherTable.getValueAt(selectedRow, 0);
        String teacherName = (String) teacherTable.getValueAt(selectedRow, 2);
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要删除教师 " + teacherName + " 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            if (userService.deleteTeacher(teacherId)) {
                JOptionPane.showMessageDialog(this, "删除教师成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshTeacherTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除教师失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // 姓名
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 学院
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(20);
        formPanel.add(collegeField, gbc);
        
        // 学号
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        JTextField studentIdField = new JTextField(20);
        formPanel.add(studentIdField, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String studentId = studentIdField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || name.isEmpty() || 
                college.isEmpty() || studentId.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User student = new User();
            student.setUsername(username);
            student.setPassword(password);
            student.setName(name);
            student.setCollege(college);
            student.setStudentId(studentId);
            
            if (userService.addStudent(student)) {
                JOptionPane.showMessageDialog(dialog, "添加学生成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshStudentTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "添加学生失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditStudentDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的学生！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int studentId = (int) studentTable.getValueAt(selectedRow, 0);
        User student = userService.getUserById(studentId);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "获取学生信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "修改学生信息", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 姓名
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(student.getName(), 20);
        formPanel.add(nameField, gbc);
        
        // 学院
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        JTextField collegeField = new JTextField(student.getCollege(), 20);
        formPanel.add(collegeField, gbc);
        
        // 学号
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        JTextField studentIdField = new JTextField(student.getStudentId(), 20);
        formPanel.add(studentIdField, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String college = collegeField.getText().trim();
            String studentIdStr = studentIdField.getText().trim();
            
            if (name.isEmpty() || college.isEmpty() || studentIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            student.setName(name);
            student.setCollege(college);
            student.setStudentId(studentIdStr);
            
            if (userService.updateStudent(student)) {
                JOptionPane.showMessageDialog(dialog, "修改学生信息成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshStudentTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "修改学生信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的学生！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int studentId = (int) studentTable.getValueAt(selectedRow, 0);
        String studentName = (String) studentTable.getValueAt(selectedRow, 2);
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要删除学生 " + studentName + " 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            if (userService.deleteStudent(studentId)) {
                JOptionPane.showMessageDialog(this, "删除学生成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshStudentTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除学生失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAssignTeacherDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要分配导师的学生！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        final int selectedStudentId = (int) studentTable.getValueAt(selectedRow, 0);
        String studentName = (String) studentTable.getValueAt(selectedRow, 2);
        
        JDialog dialog = new JDialog(this, "分配导师 - " + studentName, true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);
        
        // 创建教师列表
        String[] columnNames = {"ID", "姓名", "学院", "工号"};
        DefaultTableModel teacherListModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable teacherList = new JTable(teacherListModel);
        JScrollPane scrollPane = new JScrollPane(teacherList);
        
        // 加载教师数据
        List<User> teachers = userService.getAllTeachers();
        for (User teacher : teachers) {
            Object[] row = {
                teacher.getId(),
                teacher.getName(),
                teacher.getCollege(),
                teacher.getStudentId()
            };
            teacherListModel.addRow(row);
        }
        
        JPanel buttonPanel = new JPanel();
        JButton assignButton = new JButton("分配");
        JButton cancelButton = new JButton("取消");
        
        assignButton.addActionListener(e -> {
            int selectedTeacherRow = teacherList.getSelectedRow();
            if (selectedTeacherRow == -1) {
                JOptionPane.showMessageDialog(dialog, "请选择要分配的导师！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            final int selectedTeacherId = (int) teacherList.getValueAt(selectedTeacherRow, 0);
            String teacherName = (String) teacherList.getValueAt(selectedTeacherRow, 1);
            
            if (userService.assignTeacher(selectedStudentId, selectedTeacherId)) {
                JOptionPane.showMessageDialog(dialog, "分配导师成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshStudentTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "分配导师失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(assignButton);
        buttonPanel.add(cancelButton);
        
        formPanel.add(scrollPane, BorderLayout.CENTER);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showAddStandardDialog() {
        JDialog dialog = new JDialog(this, "添加认证标准", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 类别
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("类别："), gbc);
        gbc.gridx = 1;
        JTextField categoryField = new JTextField(20);
        formPanel.add(categoryField, gbc);
        
        // 项目名称
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("项目名称："), gbc);
        gbc.gridx = 1;
        JTextField itemNameField = new JTextField(20);
        formPanel.add(itemNameField, gbc);
        
        // 最高分数
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("最高分数："), gbc);
        gbc.gridx = 1;
        JTextField maxScoreField = new JTextField(20);
        formPanel.add(maxScoreField, gbc);
        
        // 描述
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("描述："), gbc);
        gbc.gridx = 1;
        JTextArea descriptionArea = new JTextArea(3, 20);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        formPanel.add(descriptionScroll, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String category = categoryField.getText().trim();
            String itemName = itemNameField.getText().trim();
            String maxScoreStr = maxScoreField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (category.isEmpty() || itemName.isEmpty() || maxScoreStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "类别、项目名称和最高分数必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double maxScore = Double.parseDouble(maxScoreStr);
                if (maxScore <= 0) {
                    JOptionPane.showMessageDialog(dialog, "最高分数必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                CreditStandard standard = new CreditStandard();
                standard.setCategory(category);
                standard.setItemName(itemName);
                standard.setMaxScore(maxScore);
                standard.setDescription(description);
                
                if (standardService.addStandard(standard)) {
                    JOptionPane.showMessageDialog(dialog, "添加认证标准成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshStandardTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "添加认证标准失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "最高分数必须是有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditStandardDialog() {
        int selectedRow = standardTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的认证标准！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int standardId = (int) standardTable.getValueAt(selectedRow, 0);
        CreditStandard standard = standardService.getStandardById(standardId);
        if (standard == null) {
            JOptionPane.showMessageDialog(this, "获取认证标准信息失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "修改认证标准", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 类别
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("类别："), gbc);
        gbc.gridx = 1;
        JTextField categoryField = new JTextField(standard.getCategory(), 20);
        formPanel.add(categoryField, gbc);
        
        // 项目名称
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("项目名称："), gbc);
        gbc.gridx = 1;
        JTextField itemNameField = new JTextField(standard.getItemName(), 20);
        formPanel.add(itemNameField, gbc);
        
        // 最高分数
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("最高分数："), gbc);
        gbc.gridx = 1;
        JTextField maxScoreField = new JTextField(String.valueOf(standard.getMaxScore()), 20);
        formPanel.add(maxScoreField, gbc);
        
        // 描述
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("描述："), gbc);
        gbc.gridx = 1;
        JTextArea descriptionArea = new JTextArea(standard.getDescription(), 3, 20);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        formPanel.add(descriptionScroll, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        saveButton.addActionListener(e -> {
            String category = categoryField.getText().trim();
            String itemName = itemNameField.getText().trim();
            String maxScoreStr = maxScoreField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (category.isEmpty() || itemName.isEmpty() || maxScoreStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "类别、项目名称和最高分数必须填写！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double maxScore = Double.parseDouble(maxScoreStr);
                if (maxScore <= 0) {
                    JOptionPane.showMessageDialog(dialog, "最高分数必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                standard.setCategory(category);
                standard.setItemName(itemName);
                standard.setMaxScore(maxScore);
                standard.setDescription(description);
                
                if (standardService.updateStandard(standard)) {
                    JOptionPane.showMessageDialog(dialog, "修改认证标准成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshStandardTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "修改认证标准失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "最高分数必须是有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedStandard() {
        int selectedRow = standardTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的认证标准！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int standardId = (int) standardTable.getValueAt(selectedRow, 0);
        String itemName = (String) standardTable.getValueAt(selectedRow, 2);
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要删除认证标准 " + itemName + " 吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            if (standardService.deleteStandard(standardId)) {
                JOptionPane.showMessageDialog(this, "删除认证标准成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshStandardTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除认证标准失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 