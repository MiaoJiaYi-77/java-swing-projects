package ui;

import dao.CreditApplicationDao;
import dao.UserDao;
import dao.impl.CreditApplicationDaoImpl;
import dao.impl.UserDaoImpl;
import entity.CreditApplication;
import entity.Student;
import entity.Teacher;
import entity.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Date;
import java.util.List;

public class TeacherMainFrame extends JFrame {
    // 定义颜色常量
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color TABLE_HEADER_COLOR = new Color(33, 37, 41);
    private static final Font MAIN_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 16);

    private User currentUser;
    private UserDao userDao;
    private CreditApplicationDao applicationDao;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel applicationTableModel;

    public TeacherMainFrame(User user) {
        this.currentUser = user;
        this.userDao = new UserDaoImpl();
        this.applicationDao = new CreditApplicationDaoImpl();
        setupGlobalStyle();
        initComponents();
        loadData();
    }

    private void setupGlobalStyle() {
        // 设置全局UI样式
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("OptionPane.background", BACKGROUND_COLOR);
        UIManager.put("Button.font", MAIN_FONT);
        UIManager.put("Label.font", MAIN_FONT);
        UIManager.put("TextField.font", MAIN_FONT);
        UIManager.put("Table.font", MAIN_FONT);
        UIManager.put("TableHeader.font", MAIN_FONT);
        UIManager.put("ComboBox.font", MAIN_FONT);
        UIManager.put("TabbedPane.font", TITLE_FONT);
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", Color.BLACK);
        UIManager.put("Button.select", PRIMARY_COLOR.darker());
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
        UIManager.put("OptionPane.buttonFont", MAIN_FONT);
        UIManager.put("OptionPane.buttonForeground", Color.BLACK);
        // 设置选项卡的样式为白底黑字
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.selectedForeground", Color.BLACK);
        UIManager.put("TabbedPane.foreground", Color.BLACK);
        UIManager.put("TabbedPane.background", Color.WHITE);
        UIManager.put("TabbedPane.highlight", Color.WHITE);
        UIManager.put("TabbedPane.light", Color.WHITE);
        UIManager.put("TabbedPane.shadow", Color.WHITE);
        UIManager.put("TabbedPane.darkShadow", Color.WHITE);
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 教师");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        // 创建工具栏
        JToolBar mainToolBar = new JToolBar();
        mainToolBar.setFloatable(false);
        mainToolBar.setBackground(PRIMARY_COLOR);
        mainToolBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        // 添加返回登录按钮
        JButton logoutButton = createStyledButton("返回登录");
        JButton profileButton = createStyledButton("个人信息");
        mainToolBar.add(logoutButton);
        mainToolBar.addSeparator(new Dimension(10, 0));
        mainToolBar.add(profileButton);
        add(mainToolBar, BorderLayout.NORTH);

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.setFont(TITLE_FONT);
        tabbedPane.setForeground(Color.BLACK);

        tabbedPane.addTab("我的学生", createStudentPanel());
        tabbedPane.addTab("学分申请", createApplicationPanel());

        // 自定义Tab字体和高亮
        tabbedPane.addChangeListener(e -> {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                JLabel label = new JLabel(tabbedPane.getTitleAt(i));
                if (i == tabbedPane.getSelectedIndex()) {
                    label.setFont(TITLE_FONT.deriveFont(Font.BOLD, 18f));
                    label.setForeground(Color.BLACK);
                    label.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, PRIMARY_COLOR));
                } else {
                    label.setFont(TITLE_FONT.deriveFont(Font.PLAIN, 16f));
                    label.setForeground(new Color(80, 80, 80));
                    label.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
                }
                tabbedPane.setTabComponentAt(i, label);
            }
        });

        // 初始化一次
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            JLabel label = new JLabel(tabbedPane.getTitleAt(i));
            if (i == tabbedPane.getSelectedIndex()) {
                label.setFont(TITLE_FONT.deriveFont(Font.BOLD, 18f));
                label.setForeground(Color.BLACK);
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, PRIMARY_COLOR));
            } else {
                label.setFont(TITLE_FONT.deriveFont(Font.PLAIN, 16f));
                label.setForeground(new Color(80, 80, 80));
                label.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
            }
            tabbedPane.setTabComponentAt(i, label);
        }

        add(tabbedPane, BorderLayout.CENTER);

        // 添加事件监听
        logoutButton.addActionListener(e -> logout());
        profileButton.addActionListener(e -> showProfileDialog());
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 创建工具栏
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(BACKGROUND_COLOR);
        toolBar.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JButton viewCreditsButton = createStyledButton("查看学分明细");
        toolBar.add(viewCreditsButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"学号", "姓名", "学院", "年级"};
        studentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable studentTable = new JTable(studentTableModel);
        styleTable(studentTable);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加查看学分明细事件
        viewCreditsButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow >= 0) {
                String studentId = studentTableModel.getValueAt(selectedRow, 0).toString();
                showCreditDetailsDialog(studentId);
            } else {
                JOptionPane.showMessageDialog(TeacherMainFrame.this,
                    "请选择要查看的学生！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createApplicationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 创建工具栏
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(BACKGROUND_COLOR);
        toolBar.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        // 添加搜索条件
        toolBar.add(new JLabel("年级："));
        JTextField gradeField = new JTextField(10);
        gradeField.setFont(MAIN_FONT);
        toolBar.add(gradeField);
        
        toolBar.add(new JLabel("学院："));
        JTextField collegeField = new JTextField(10);
        collegeField.setFont(MAIN_FONT);
        toolBar.add(collegeField);
        
        toolBar.add(new JLabel("姓名："));
        JTextField nameField = new JTextField(10);
        nameField.setFont(MAIN_FONT);
        toolBar.add(nameField);
        
        toolBar.add(new JLabel("学号："));
        JTextField studentIdField = new JTextField(10);
        studentIdField.setFont(MAIN_FONT);
        toolBar.add(studentIdField);

        toolBar.addSeparator();
        
        JComboBox<String> filterComboBox = new JComboBox<>(new String[]{"全部", "待审核", "已审核"});
        filterComboBox.setFont(MAIN_FONT);
        filterComboBox.setBackground(Color.WHITE);
        JButton searchButton = createStyledButton("查询");
        toolBar.add(new JLabel("状态："));
        toolBar.add(filterComboBox);
        toolBar.add(searchButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"申请ID", "学生姓名", "学号", "年级", "学院", "类型", "项目", "申请学分", "认定学分", "状态", "操作"};
        applicationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable applicationTable = new JTable(applicationTableModel);
        styleTable(applicationTable);
        
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加查询事件
        searchButton.addActionListener(e -> {
            String grade = gradeField.getText().trim();
            String college = collegeField.getText().trim();
            String name = nameField.getText().trim();
            String studentId = studentIdField.getText().trim();
            String filter = filterComboBox.getSelectedItem().toString();
            loadApplications(filter, grade, college, name, studentId);
        });

        // 表格点击事件
        applicationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = applicationTable.rowAtPoint(evt.getPoint());
                int col = applicationTable.columnAtPoint(evt.getPoint());
                
                // 检查是否点击了操作列（最后一列）
                if (row >= 0 && col == applicationTable.getColumnCount() - 1) {
                    String applicationId = applicationTable.getValueAt(row, 0).toString();
                    String status = applicationTable.getValueAt(row, 9).toString();
                    
                    if ("待审核".equals(status)) {
                        showReviewDialog(applicationId);
                    } else {
                        JOptionPane.showMessageDialog(TeacherMainFrame.this,
                            "该申请已审核完成！",
                            "提示",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        return panel;
    }

    private void styleTable(JTable table) {
        table.setFont(MAIN_FONT);
        table.setRowHeight(30);
        table.setIntercellSpacing(new Dimension(10, 5));
        table.setGridColor(new Color(233, 236, 239));
        table.setSelectionBackground(PRIMARY_COLOR.brighter());
        table.setSelectionForeground(Color.WHITE);
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.BLACK);
        header.setFont(MAIN_FONT);
        header.setBorder(null);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(MAIN_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadData() {
        loadStudents();
        loadApplications("全部", "", "", "", "");
    }

    private void loadStudents() {
        // 清空表格
        studentTableModel.setRowCount(0);

        // 获取教师的学生列表
        List<Student> students = userDao.getStudentsByTeacher(currentUser.getId());
        for (Student student : students) {
            Object[] rowData = {
                student.getStudentId(),
                student.getName(),
                student.getCollege(),
                student.getGrade()
            };
            studentTableModel.addRow(rowData);
        }
    }

    private void loadApplications(String filter, String grade, String college, String name, String studentId) {
        // 清空表格
        applicationTableModel.setRowCount(0);

        try {
            // 获取申请列表
            List<CreditApplication> applications = applicationDao.getApplicationsByConditions(
                currentUser.getId(),  // teacherId
                filter,              // status
                grade,              // grade
                college,            // college
                name,               // studentName
                studentId           // studentId
            );
            
            System.out.println("查询到 " + applications.size() + " 条申请记录");

            for (CreditApplication app : applications) {
                Student student = userDao.getStudentById(app.getStudentId());
                if (student != null) {
                    String approvedCreditsStr = app.getApprovedCredits() != null ? 
                        String.format("%.1f", app.getApprovedCredits()) : "";

                    // 调试信息
                    System.out.println("加载申请: ID=" + app.getId() + ", 状态=" + app.getStatus());
                    
                    Object[] rowData = {
                        app.getId(),
                        student.getName(),
                        student.getStudentId(),
                        student.getGrade(),
                        student.getCollege(),
                        app.getType(),
                        app.getProject(),
                        String.format("%.1f", app.getAppliedCredits()),
                        approvedCreditsStr,
                        app.getStatus(),
                        app.getStatus().equals("待审核") ? "审核" : "已审核"
                    };
                    applicationTableModel.addRow(rowData);
                } else {
                    System.out.println("警告: 找不到学生信息，学生ID=" + app.getStudentId());
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "加载申请数据失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "确定要返回登录界面吗？",
            "确认",
            JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }


    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        
        JLabel label = new JLabel(labelText);
        label.setFont(MAIN_FONT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(field, gbc);
    }


    private void showProfileDialog() {
        Teacher teacher = userDao.getTeacherById(currentUser.getId());
        if (teacher == null) {
            JOptionPane.showMessageDialog(this,
                "获取用户信息失败！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "个人信息", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 显示基本信息
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("工号："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(teacher.getTeacherId()), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(teacher.getName()), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(teacher.getCollege()), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("职称："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(teacher.getTitle()), gbc);

        // 添加修改密码按钮
        JButton changePasswordButton = new JButton("修改密码");
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(changePasswordButton, gbc);

        // 添加修改密码事件
        changePasswordButton.addActionListener(e -> {
            JPasswordField oldPasswordField = new JPasswordField();
            JPasswordField newPasswordField = new JPasswordField();
            JPasswordField confirmPasswordField = new JPasswordField();

            Object[] message = {
                "原密码：", oldPasswordField,
                "新密码：", newPasswordField,
                "确认密码：", confirmPasswordField
            };

            int option = JOptionPane.showConfirmDialog(dialog,
                message,
                "修改密码",
                JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                String oldPassword = new String(oldPasswordField.getPassword());
                String newPassword = new String(newPasswordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());

                try {
                    if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        throw new Exception("请填写所有密码字段！");
                    }

                    if (!newPassword.equals(confirmPassword)) {
                        throw new Exception("两次输入的新密码不一致！");
                    }

                    // 验证原密码
                    User user = userDao.login(currentUser.getUsername(), oldPassword);
                    if (user == null) {
                        throw new Exception("原密码错误！");
                    }

                    // 更新密码
                    if (userDao.updatePassword(currentUser.getId(), newPassword)) {
                        JOptionPane.showMessageDialog(dialog,
                            "密码修改成功！",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        throw new Exception("密码修改失败！");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog,
                        ex.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showCreditDetailsDialog(String studentId) {
        // 使用学号获取学生信息
        Student student = userDao.getStudentByStudentId(studentId);
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                "找不到该学生信息！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "学分明细", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());

        // 显示学生基本信息
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoPanel.add(new JLabel("学生姓名：" + student.getName()));
        infoPanel.add(new JLabel("学号：" + student.getStudentId()));
        infoPanel.add(new JLabel("学院：" + student.getCollege()));
        infoPanel.add(new JLabel("年级：" + student.getGrade()));
        panel.add(infoPanel, BorderLayout.NORTH);

        // 创建申请列表表格
        String[] columnNames = {"申请时间", "类型", "项目", "申请学分", "认定学分", "成绩等级", "审核状态", "审核意见"};
        DefaultTableModel detailsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable detailsTable = new JTable(detailsTableModel);
        
        // 获取该学生的所有申请
        List<CreditApplication> applications = applicationDao.getApplicationsByStudentId(student.getId());
        double totalAppliedCredits = 0;
        double totalApprovedCredits = 0;
        String overallGrade = "未评定";
        
        for (CreditApplication app : applications) {
            Object[] rowData = {
                app.getApplyDate(),
                app.getType(),
                app.getProject(),
                app.getAppliedCredits(),
                app.getApprovedCredits(),
                app.getGrade(),
                app.getStatus(),
                app.getComment()
            };
            detailsTableModel.addRow(rowData);
            
            totalAppliedCredits += app.getAppliedCredits();
            if (app.getApprovedCredits() != null) {
                totalApprovedCredits += app.getApprovedCredits();
            }
        }
        
        // 计算总体成绩等级
        if (!applications.isEmpty()) {
            overallGrade = calculateGrade(totalApprovedCredits, student.getId());
        }

        // 添加表格到滚动面板
        panel.add(new JScrollPane(detailsTable), BorderLayout.CENTER);

        // 添加统计信息面板
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 5));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statsPanel.add(new JLabel("总申请学分：" + totalAppliedCredits));
        statsPanel.add(new JLabel("总认定学分：" + totalApprovedCredits));
        statsPanel.add(new JLabel("总体成绩等级：" + overallGrade));
        panel.add(statsPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showReviewDialog(String applicationId) {
        CreditApplication application = applicationDao.getApplicationById(applicationId);
        if (application == null) {
            JOptionPane.showMessageDialog(this,
                "找不到该申请信息！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 再次检查状态，确保在打开对话框时申请仍处于待审核状态
        if (!"待审核".equals(application.getStatus())) {
            JOptionPane.showMessageDialog(this,
                "该申请已审核完成！",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Student student = userDao.getStudentById(application.getStudentId());
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                "找不到学生信息！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "学分审核", true);
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // 显示申请信息
        addFormField(panel, "学生姓名：", new JLabel(student.getName()), gbc, 0);
        addFormField(panel, "学号：", new JLabel(student.getStudentId()), gbc, 1);
        addFormField(panel, "学院：", new JLabel(student.getCollege()), gbc, 2);
        addFormField(panel, "年级：", new JLabel(student.getGrade()), gbc, 3);
        addFormField(panel, "申请类型：", new JLabel(application.getType()), gbc, 4);
        addFormField(panel, "申请项目：", new JLabel(application.getProject()), gbc, 5);
        addFormField(panel, "申请学分：", new JLabel(String.valueOf(application.getAppliedCredits())), gbc, 6);
        addFormField(panel, "申请时间：", new JLabel(application.getApplyDate().toString()), gbc, 7);

        // 认定内容（多行文本）
        JLabel contentLabel = new JLabel("认定内容：");
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        panel.add(contentLabel, gbc);

        JTextArea contentArea = new JTextArea(application.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(MAIN_FONT);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(0, 100));
        gbc.gridy = 9;
        panel.add(contentScroll, gbc);

        // 添加材料下载按钮
        JButton downloadButton = createStyledButton("下载申请材料");
        gbc.gridy = 10;
        panel.add(downloadButton, gbc);

        // 认定学分输入
        JLabel creditsLabel = new JLabel("认定学分：");
        gbc.gridy = 11;
        panel.add(creditsLabel, gbc);

        JTextField creditsField = new JTextField(10);
        creditsField.setFont(MAIN_FONT);
        gbc.gridy = 12;
        panel.add(creditsField, gbc);

        // 审核意见输入
        JLabel commentLabel = new JLabel("审核意见：");
        gbc.gridy = 13;
        panel.add(commentLabel, gbc);

        JTextArea commentArea = new JTextArea(5, 20);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setFont(MAIN_FONT);
        JScrollPane commentScroll = new JScrollPane(commentArea);
        gbc.gridy = 14;
        panel.add(commentScroll, gbc);

        // 添加提交按钮
        JButton submitButton = createStyledButton("提交审核");
        gbc.gridy = 15;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        // 添加材料下载事件
        downloadButton.addActionListener(e -> {
            String materials = application.getMaterials();
            
            if (materials != null && !materials.isEmpty()) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("保存申请材料");
                
                // 从原始文件路径中提取文件名
                String fileName = new File(materials).getName();
                fileChooser.setSelectedFile(new File(fileName));
                
                if (fileChooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    File source = new File(materials);
                    File dest = fileChooser.getSelectedFile();
                    
                    try {
                        // 检查源文件是否存在
                        if (!source.exists()) {
                            throw new Exception("找不到源文件: " + source.getAbsolutePath());
                        }
                        
                        // 复制文件
                        java.nio.file.Files.copy(source.toPath(), dest.toPath(), 
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        JOptionPane.showMessageDialog(dialog,
                            "文件下载成功！",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog,
                            "文件下载失败：" + ex.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "没有可下载的申请材料！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });

        // 添加提交事件
        submitButton.addActionListener(e -> {
            try {
                String creditsStr = creditsField.getText().trim();
                String comment = commentArea.getText().trim();

                if (creditsStr.isEmpty() || comment.isEmpty()) {
                    throw new Exception("请填写所有必填字段！");
                }

                double credits;
                try {
                    credits = Double.parseDouble(creditsStr);
                    if (credits < 0) {
                        throw new Exception();
                    }
                } catch (Exception ex) {
                    throw new Exception("请输入有效的学分数！");
                }

                // 检查认定学分是否超过申请学分
                if (credits > application.getAppliedCredits()) {
                    throw new Exception("认定学分不能超过申请学分！");
                }

                // 计算成绩等级
                String grade = calculateGrade(credits, application.getStudentId());

                // 更新申请对象
                application.setApprovedCredits(credits);
                application.setGrade(grade);
                application.setStatus("已审核");
                application.setComment(comment);
                application.setReviewDate(new Date());

                // 提交审核
                if (applicationDao.updateApplication(application)) {
                    JOptionPane.showMessageDialog(dialog,
                        "审核提交成功！",
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    // 刷新表格显示
                    loadApplications("全部", "", "", "", "");
                } else {
                    throw new Exception("审核提交失败！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "审核提交失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        // 添加滚动面板
        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }

    private String calculateGrade(double credits, String studentId) {
        // 获取该学生的所有已审核申请
        List<CreditApplication> applications = applicationDao.getApplicationsByStudentId(studentId);
        
        double maxSingleCredit = 0;
        int countAbove3 = 0;
        double totalCredits = 0;
        
        // 统计学分情况
        for (CreditApplication app : applications) {
            if (app.getApprovedCredits() != null && "已审核".equals(app.getStatus())) {
                double credit = app.getApprovedCredits();
                totalCredits += credit;
                
                // 更新最高单项分数
                if (credit > maxSingleCredit) {
                    maxSingleCredit = credit;
                }
                
                // 统计3分及以上的项目数
                if (credit >= 3.0) {
                    countAbove3++;
                }
            }
        }
        
        // 加上当前正在审核的学分
        totalCredits += credits;
        if (credits > maxSingleCredit) {
            maxSingleCredit = credits;
        }
        if (credits >= 3.0) {
            countAbove3++;
        }
        
        // 按照评分细则判断等级
        if (maxSingleCredit >= 4.0 || countAbove3 >= 2 || totalCredits >= 7.0) {
            return "优秀";
        } else if (maxSingleCredit >= 3.0 || totalCredits >= 6.0) {
            return "良好";
        } else if (totalCredits >= 5.0) {
            return "中等";
        } else if (totalCredits >= 4.0) {
            return "及格";
        } else {
            return "不及格";
        }
    }
}