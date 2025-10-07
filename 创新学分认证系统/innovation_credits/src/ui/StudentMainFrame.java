package ui;

import dao.CreditApplicationDao;
import dao.CreditStandardDao;
import dao.UserDao;
import dao.impl.CreditApplicationDaoImpl;
import dao.impl.CreditStandardDaoImpl;
import dao.impl.UserDaoImpl;
import entity.CreditApplication;
import entity.CreditStandard;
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

public class StudentMainFrame extends JFrame {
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
    private CreditStandardDao standardDao;
    private DefaultTableModel applicationTableModel;
    private DefaultTableModel standardTableModel;

    public StudentMainFrame(User user) {
        this.currentUser = user;
        this.userDao = new UserDaoImpl();
        this.applicationDao = new CreditApplicationDaoImpl();
        this.standardDao = new CreditStandardDaoImpl();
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
        setTitle("创新学分认证系统 - 学生");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        // 创建工具栏
        JToolBar mainToolBar = new JToolBar();
        mainToolBar.setFloatable(false);
        mainToolBar.setBackground(PRIMARY_COLOR);
        mainToolBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        // 添加工具栏按钮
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

        tabbedPane.addTab("认证标准", createStandardPanel());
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

    private JPanel createStandardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 创建表格
        String[] columnNames = {"类型", "项目名称", "描述", "最高可认定学分"};
        standardTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable standardTable = new JTable(standardTableModel);
        styleTable(standardTable);
        
        JScrollPane scrollPane = new JScrollPane(standardTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        panel.add(scrollPane, BorderLayout.CENTER);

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
        
        JButton addButton = createStyledButton("申请学分");
        toolBar.add(addButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"申请ID", "类型", "项目", "申请学分", "认定学分", "状态", "审核意见"};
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

        // 添加申请按钮事件
        addButton.addActionListener(e -> showAddApplicationDialog());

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

    private void showAddApplicationDialog() {
        JDialog dialog = new JDialog(this, "申请学分", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加输入字段
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("认证类型："), gbc);
        JComboBox<String> typeComboBox = new JComboBox<>();
        List<CreditStandard> standards = standardDao.getAllStandards();
        for (CreditStandard standard : standards) {
            String type = standard.getType();
            boolean exists = false;
            for (int i = 0; i < typeComboBox.getItemCount(); i++) {
                if (type.equals(typeComboBox.getItemAt(i))) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                typeComboBox.addItem(type);
            }
        }
        gbc.gridx = 1;
        panel.add(typeComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("认定项目："), gbc);
        JComboBox<CreditStandard> projectComboBox = new JComboBox<>();
        gbc.gridx = 1;
        panel.add(projectComboBox, gbc);

        // 当选择类型时更新项目列表
        typeComboBox.addActionListener(e -> {
            String selectedType = (String) typeComboBox.getSelectedItem();
            projectComboBox.removeAllItems();
            if (selectedType != null) {
                List<CreditStandard> typeStandards = standardDao.getStandardsByType(selectedType);
                for (CreditStandard standard : typeStandards) {
                    projectComboBox.addItem(standard);
                }
            }
        });

        // 自动触发一次，确保初始加载
        if (typeComboBox.getItemCount() > 0) {
            typeComboBox.setSelectedIndex(0);
        }

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("认定内容："), gbc);
        JTextArea contentArea = new JTextArea(5, 20);
        contentArea.setLineWrap(true);
        gbc.gridx = 1;
        panel.add(new JScrollPane(contentArea), gbc);

        // 添加最高可得分数标签
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel maxCreditsLabel = new JLabel("最高可得分数：");
        panel.add(maxCreditsLabel, gbc);
        gbc.gridx = 1;
        JLabel maxCreditsValueLabel = new JLabel("0.0");
        maxCreditsValueLabel.setForeground(Color.RED);
        panel.add(maxCreditsValueLabel, gbc);

        // 当选择项目时更新最高可得分数
        projectComboBox.addActionListener(e -> {
            CreditStandard selectedStandard = (CreditStandard) projectComboBox.getSelectedItem();
            if (selectedStandard != null) {
                maxCreditsValueLabel.setText(String.format("%.1f", selectedStandard.getMaxCredits()));
            } else {
                maxCreditsValueLabel.setText("0.0");
            }
        });

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("申请学分："), gbc);
        JTextField creditsField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(creditsField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("认证材料："), gbc);
        JTextField materialsField = new JTextField(20);
        materialsField.setEditable(false);
        JButton chooseFileButton = new JButton("选择文件");
        JPanel filePanel = new JPanel(new BorderLayout());
        filePanel.add(materialsField, BorderLayout.CENTER);
        filePanel.add(chooseFileButton, BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(filePanel, gbc);

        // 添加选择文件事件
        chooseFileButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                materialsField.setText(file.getAbsolutePath());
            }
        });

        // 添加提交按钮
        JButton submitButton = new JButton("提交");
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(submitButton, gbc);

        // 添加提交事件
        submitButton.addActionListener(e -> {
            try {
                if (typeComboBox.getSelectedItem() == null || projectComboBox.getSelectedItem() == null) {
                    throw new Exception("请选择认证类型和项目！");
                }

                String content = contentArea.getText().trim();
                String creditsStr = creditsField.getText().trim();
                String materials = materialsField.getText().trim();

                if (content.isEmpty() || creditsStr.isEmpty() || materials.isEmpty()) {
                    throw new Exception("请填写所有必填字段！");
                }

                double credits;
                try {
                    credits = Double.parseDouble(creditsStr);
                    if (credits <= 0) {
                        throw new Exception();
                    }
                } catch (Exception ex) {
                    throw new Exception("请输入有效的学分数！");
                }

                // 检查申请学分是否超过最高限制
                CreditStandard selectedStandard = (CreditStandard) projectComboBox.getSelectedItem();
                if (credits > selectedStandard.getMaxCredits()) {
                    throw new Exception("申请学分不能超过最高限制：" + selectedStandard.getMaxCredits());
                }

                // 获取学生信息
                Student student = userDao.getStudentById(currentUser.getId());
                if (student == null || student.getTeacherId() == null) {
                    throw new Exception("请先联系管理员分配导师！");
                }

                // 创建申请
                CreditApplication application = new CreditApplication();
                application.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
                application.setStudentId(currentUser.getId());
                application.setTeacherId(student.getTeacherId());
                application.setType(selectedStandard.getType());
                application.setProject(selectedStandard.getName());
                application.setContent(content);
                application.setAppliedCredits(credits);
                application.setMaterials(materials);
                application.setStatus("待审核");
                application.setApplyDate(new Date());

                if (applicationDao.addApplication(application)) {
                    JOptionPane.showMessageDialog(dialog,
                        "申请提交成功！",
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadData();
                } else {
                    throw new Exception("申请提交失败！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void showProfileDialog() {
        JDialog dialog = new JDialog(this, "个人信息", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Student student = userDao.getStudentById(currentUser.getId());
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                "获取用户信息失败！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 显示基本信息
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(student.getStudentId()), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(student.getName()), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(student.getCollege()), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("年级："), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(student.getGrade()), gbc);

        // 显示导师信息
        if (student.getTeacherId() != null) {
            Teacher teacher = userDao.getTeacherById(student.getTeacherId());
            if (teacher != null) {
                gbc.gridx = 0; gbc.gridy = 4;
                panel.add(new JLabel("导师："), gbc);
                gbc.gridx = 1;
                panel.add(new JLabel(teacher.getName()), gbc);
            }
        }

        // 添加修改密码按钮
        JButton changePasswordButton = new JButton("修改密码");
        gbc.gridx = 0; gbc.gridy = 5;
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

    private void loadData() {
        // 加载认证标准
        standardTableModel.setRowCount(0);
        List<CreditStandard> standards = standardDao.getAllStandards();
        for (CreditStandard standard : standards) {
            Object[] rowData = {
                standard.getType(),
                standard.getName(),
                standard.getDescription(),
                standard.getMaxCredits()
            };
            standardTableModel.addRow(rowData);
        }

        // 加载申请列表
        applicationTableModel.setRowCount(0);
        List<CreditApplication> applications = applicationDao.getApplicationsByStudent(currentUser.getId());
        for (CreditApplication app : applications) {
            Object[] rowData = {
                app.getId(),
                app.getType(),
                app.getProject(),
                app.getAppliedCredits(),
                app.getApprovedCredits(),
                app.getStatus(),
                app.getComment()
            };
            applicationTableModel.addRow(rowData);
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
}