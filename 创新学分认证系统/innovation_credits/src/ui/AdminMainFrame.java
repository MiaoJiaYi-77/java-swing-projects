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
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.List;

public class AdminMainFrame extends JFrame {
    // 定义颜色常量
    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color TABLE_HEADER_COLOR = new Color(33, 37, 41);
    private static final Font MAIN_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 16);

    private User currentUser;
    private UserDao userDao;
    private CreditApplicationDao applicationDao;
    private JTabbedPane tabbedPane;
    private DefaultTableModel teacherTableModel;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel applicationTableModel;

    public AdminMainFrame(User user) {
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
        setTitle("创新学分认证系统 - 管理员");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        // 创建工具栏
        JToolBar mainToolBar = new JToolBar();
        mainToolBar.setFloatable(false);
        mainToolBar.setBackground(PRIMARY_COLOR);
        mainToolBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        // 添加返回登录按钮
        JButton logoutButton = createStyledButton("返回登录");
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(TITLE_FONT);
        logoutButton.addActionListener(e -> logout());
        mainToolBar.add(logoutButton);
        add(mainToolBar, BorderLayout.NORTH);

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        tabbedPane.setFont(TITLE_FONT);
        tabbedPane.setForeground(Color.BLACK);

        // 添加选项卡
        tabbedPane.addTab("教师管理", createTeacherPanel());
        tabbedPane.addTab("学生管理", createStudentPanel());
        tabbedPane.addTab("学分统计", createApplicationPanel());

        // 自定义Tab字体和高亮
        tabbedPane.addChangeListener(e -> {
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                JLabel label = new JLabel(tabbedPane.getTitleAt(i));
                if (i == tabbedPane.getSelectedIndex()) {
                    label.setFont(TITLE_FONT.deriveFont(Font.BOLD, 18f));
                    label.setForeground(Color.BLACK);
                    label.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, PRIMARY_COLOR)); // 底部高亮线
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
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(TITLE_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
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

    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 创建工具栏
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(BACKGROUND_COLOR);
        toolBar.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JButton addTeacherButton = createStyledButton("添加教师");
        toolBar.add(addTeacherButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"ID", "工号", "姓名", "学院", "职称"};
        teacherTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable teacherTable = new JTable(teacherTableModel);
        styleTable(teacherTable);
        
        JScrollPane scrollPane = new JScrollPane(teacherTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听
        addTeacherButton.addActionListener(e -> showAddTeacherDialog());

        return panel;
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
        
        JButton addStudentButton = createStyledButton("添加学生");
        JButton assignTeacherButton = createStyledButton("分配导师");
        toolBar.add(addStudentButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(assignTeacherButton);
        panel.add(toolBar, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"ID", "学号", "姓名", "学院", "年级", "导师"};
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

        // 添加事件监听
        addStudentButton.addActionListener(e -> showAddStudentDialog());
        assignTeacherButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow >= 0) {
                showAssignTeacherDialog(studentTableModel.getValueAt(selectedRow, 0).toString());
            } else {
                JOptionPane.showMessageDialog(AdminMainFrame.this,
                    "请选择要分配导师的学生！",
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

        // 创建搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(BACKGROUND_COLOR);
        searchPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel filterLabel = new JLabel("筛选条件：");
        filterLabel.setFont(MAIN_FONT);
        
        JComboBox<String> filterComboBox = new JComboBox<>(new String[]{"全部", "待审核", "已审核"});
        filterComboBox.setFont(MAIN_FONT);
        filterComboBox.setBackground(Color.WHITE);
        
        JButton searchButton = createStyledButton("查询");
        JButton exportButton = createStyledButton("导出");
        
        searchPanel.add(filterLabel);
        searchPanel.add(filterComboBox);
        searchPanel.add(searchButton);
        searchPanel.add(exportButton);
        panel.add(searchPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"申请ID", "学生姓名", "类型", "项目", "申请学分", "认定学分", "状态"};
        applicationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable applicationTable = new JTable(applicationTableModel);
        styleTable(applicationTable);
        
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(75, 0, 253)));
        panel.add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听
        searchButton.addActionListener(e -> {
            String filter = filterComboBox.getSelectedItem().toString();
            loadApplications(filter);
        });

        exportButton.addActionListener(e -> exportApplications());

        return panel;
    }

    private void loadData() {

        loadTeachers();
        loadStudents();
        loadApplications("全部");
    }

    private void loadTeachers() {
        // 清空表格
        teacherTableModel.setRowCount(0);

        // 从数据库加载教师数据
        List<Teacher> teachers = userDao.getAllTeachers();
        for (Teacher teacher : teachers) {
            Object[] rowData = {
                teacher.getId(),
                teacher.getTeacherId(),
                teacher.getName(),
                teacher.getCollege(),
                teacher.getTitle()
            };
            teacherTableModel.addRow(rowData);
        }
    }

    private void loadStudents() {
        // 清空表格
        studentTableModel.setRowCount(0);

        // 从数据库加载学生数据
        List<Student> students = userDao.getAllStudents();
        for (Student student : students) {
            String teacherName = "";
            if (student.getTeacherId() != null) {
                Teacher teacher = userDao.getTeacherById(student.getTeacherId());
                if (teacher != null) {
                    teacherName = teacher.getName();
                }
            }
            Object[] rowData = {
                student.getId(),
                student.getStudentId(),
                student.getName(),
                student.getCollege(),
                student.getGrade(),
                teacherName
            };
            studentTableModel.addRow(rowData);
        }
    }

    private void loadApplications(String filter) {
        // 清空表格
        applicationTableModel.setRowCount(0);

        // 根据筛选条件加载数据
        List<CreditApplication> applications;
        if ("全部".equals(filter)) {
            applications = applicationDao.getAllApplications();
        } else if ("待审核".equals(filter) || "已审核".equals(filter)) {
            applications = applicationDao.getApplicationsByStatus(filter);
        } else {
            applications = applicationDao.getApplicationsByStatus(filter);
        }

        for (CreditApplication app : applications) {
            Student student = userDao.getStudentById(app.getStudentId());
            String studentName = student != null ? student.getName() : "";
            Object[] rowData = {
                app.getId(),
                studentName,
                app.getType(),
                app.getProject(),
                app.getAppliedCredits(),
                app.getApprovedCredits(),
                app.getStatus()
            };
            applicationTableModel.addRow(rowData);
        }
    }

    private void showAddTeacherDialog() {
        JDialog dialog = new JDialog(this, "添加教师", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加输入字段
        JTextField teacherIdField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField collegeField = new JTextField(20);
        JTextField titleField = new JTextField(20);

        addFormField(panel, "工号：", teacherIdField, gbc, 0);
        addFormField(panel, "姓名：", nameField, gbc, 1);
        addFormField(panel, "学院：", collegeField, gbc, 2);
        addFormField(panel, "职称：", titleField, gbc, 3);

        // 添加提交按钮
        JButton submitButton = createStyledButton("提交");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        // 添加提交事件
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String teacherId = teacherIdField.getText().trim();
                    String name = nameField.getText().trim();
                    String college = collegeField.getText().trim();
                    String title = titleField.getText().trim();

                    if (teacherId.isEmpty() || name.isEmpty() || college.isEmpty()) {
                        throw new Exception("请填写所有必填字段！");
                    }

                    // 创建教师用户，使用工号作为ID
                    Teacher teacher = new Teacher(teacherId, teacherId, name, "teacher", name, college, title);
                    if (userDao.addTeacher(teacher)) {
                        JOptionPane.showMessageDialog(dialog,
                            "教师添加成功！\n初始密码：123456",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        // 刷新教师列表
                        loadTeachers();
                        // 刷新学生列表（因为可能涉及导师分配）
                        loadStudents();
                    } else {
                        throw new Exception("教师添加失败！");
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
        
        if (field instanceof JTextField) {
            ((JTextField) field).setFont(MAIN_FONT);
        }
        panel.add(field, gbc);
    }

    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 添加输入字段
        JTextField studentIdField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField collegeField = new JTextField(20);
        JTextField gradeField = new JTextField(20);

        addFormField(panel, "学号：", studentIdField, gbc, 0);
        addFormField(panel, "姓名：", nameField, gbc, 1);
        addFormField(panel, "学院：", collegeField, gbc, 2);
        addFormField(panel, "年级：", gradeField, gbc, 3);

        // 添加提交按钮
        JButton submitButton = createStyledButton("提交");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        // 添加提交事件
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String studentId = studentIdField.getText().trim();
                    String name = nameField.getText().trim();
                    String college = collegeField.getText().trim();
                    String grade = gradeField.getText().trim();

                    if (studentId.isEmpty() || name.isEmpty() || college.isEmpty() || grade.isEmpty()) {
                        throw new Exception("请填写所有必填字段！");
                    }

                    // 创建学生用户，使用学号作为ID
                    Student student = new Student(studentId, studentId, name, "student", name, college, grade, null);
                    if (userDao.addStudent(student)) {
                        JOptionPane.showMessageDialog(dialog,
                            "学生添加成功！\n初始密码：123456",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        // 刷新学生列表
                        loadStudents();
                        // 刷新应用列表（因为可能涉及学生信息）
                        loadApplications("全部");
                    } else {
                        throw new Exception("学生添加失败！");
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

    private void showAssignTeacherDialog(String studentId) {
        Student student = userDao.getStudentById(studentId);
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                "找不到该学生信息！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "分配导师", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 显示学生信息
        JLabel nameLabel = new JLabel("学生姓名：" + student.getName());
        nameLabel.setFont(MAIN_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(nameLabel, gbc);

        JLabel idLabel = new JLabel("学号：" + student.getStudentId());
        idLabel.setFont(MAIN_FONT);
        gbc.gridy = 1;
        panel.add(idLabel, gbc);

        JLabel collegeLabel = new JLabel("学院：" + student.getCollege());
        collegeLabel.setFont(MAIN_FONT);
        gbc.gridy = 2;
        panel.add(collegeLabel, gbc);

        // 添加教师选择下拉框
        JLabel teacherLabel = new JLabel("选择导师：");
        teacherLabel.setFont(MAIN_FONT);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(teacherLabel, gbc);
        
        List<Teacher> teachers = userDao.getTeachersByCollege(student.getCollege());
        JComboBox<String> teacherComboBox = new JComboBox<>();
        teacherComboBox.setFont(MAIN_FONT);
        teacherComboBox.setBackground(Color.WHITE);
        for (Teacher teacher : teachers) {
            teacherComboBox.addItem(teacher.getName() + " (" + teacher.getTeacherId() + ")");
        }
        gbc.gridx = 1;
        panel.add(teacherComboBox, gbc);

        // 添加提交按钮
        JButton submitButton = createStyledButton("提交");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        // 添加提交事件
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int selectedIndex = teacherComboBox.getSelectedIndex();
                    if (selectedIndex < 0) {
                        throw new Exception("请选择导师！");
                    }

                    Teacher selectedTeacher = teachers.get(selectedIndex);
                    if (userDao.assignTeacher(student.getId(), selectedTeacher.getId())) {
                        JOptionPane.showMessageDialog(dialog,
                            "导师分配成功！",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        loadStudents(); // 刷新表格
                    } else {
                        throw new Exception("导师分配失败！");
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

    private void exportApplications() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("学分统计.csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                        new FileOutputStream(file), "GBK"))) {
                    // 写入表头
                    writer.println("学号,姓名,学院,年级,认证类型,项目,申请学分,认定学分,状态,申请日期,审核日期");

                    // 获取所有申请
                    List<CreditApplication> applications = applicationDao.getAllApplications();
                    for (CreditApplication app : applications) {
                        Student student = userDao.getStudentById(app.getStudentId());
                        if (student != null) {
                            writer.printf("%s,%s,%s,%s,%s,%s,%.1f,%.1f,%s,%s,%s\n",
                                student.getStudentId(),
                                student.getName(),
                                student.getCollege(),
                                student.getGrade(),
                                app.getType(),
                                app.getProject(),
                                app.getAppliedCredits(),
                                app.getApprovedCredits() == null ? 0.0 : app.getApprovedCredits(),
                                app.getStatus(),
                                app.getApplyDate(),
                                app.getReviewDate() != null ? app.getReviewDate() : "");
                        }
                    }
                    JOptionPane.showMessageDialog(this,
                        "导出成功！",
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                    "导出失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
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