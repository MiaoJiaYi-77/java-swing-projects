package view.teacher;

import dao.StudentDao;
import dao.impl.StudentDaoImpl;
import entity.Student;
import entity.Teacher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 教师管理学生面板
 */
public class TeacherStudentPanel extends JPanel {
    private Teacher teacher;
    private StudentDao studentDao = new StudentDaoImpl();
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton viewResumeButton;
    
    public TeacherStudentPanel(Teacher teacher) {
        this.teacher = teacher;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("学生管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "姓名", "院系", "专业", "班级", "简历状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        // 添加表格双击事件
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewStudentDetail();
                }
            }
        });
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 查看简历按钮
        viewResumeButton = new JButton("查看简历");
        viewResumeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewStudentResume();
            }
        });
        buttonPanel.add(viewResumeButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshStudentList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载学生列表
        refreshStudentList();
    }
    
    /**
     * 刷新学生列表
     */
    private void refreshStudentList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取该教师负责的所有学生
        List<Student> students = studentDao.findByTeacherId(teacher.getId());
        for (Student student : students) {
            Object[] rowData = {
                student.getId(),
                student.getName(),
                student.getDepartment(),
                student.getMajor(),
                student.getClassName(),
                student.getResumePath() != null ? "已上传" : "未上传"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 查看学生详情
     */
    private void viewStudentDetail() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        int studentId = (int) tableModel.getValueAt(selectedRow, 0);
        Student student = studentDao.findById(studentId);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "学生信息不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建学生详情对话框
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "学生详情", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "学生详情", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("学生详情");
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("姓名:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JTextField nameField = new JTextField(student.getName(), 20);
        nameField.setEditable(false);
        formPanel.add(nameField, gbc);
        
        // 院系
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("院系:"), gbc);
        
        gbc.gridx = 1;
        JTextField departmentField = new JTextField(student.getDepartment(), 20);
        departmentField.setEditable(false);
        formPanel.add(departmentField, gbc);
        
        // 专业
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("专业:"), gbc);
        
        gbc.gridx = 1;
        JTextField majorField = new JTextField(student.getMajor(), 20);
        majorField.setEditable(false);
        formPanel.add(majorField, gbc);
        
        // 班级
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("班级:"), gbc);
        
        gbc.gridx = 1;
        JTextField classNameField = new JTextField(student.getClassName(), 20);
        classNameField.setEditable(false);
        formPanel.add(classNameField, gbc);
        
        // 擅长技能
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("擅长技能:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea skillsArea = new JTextArea(student.getSkills(), 5, 20);
        skillsArea.setLineWrap(true);
        skillsArea.setEditable(false);
        formPanel.add(new JScrollPane(skillsArea), gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(closeButton);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    /**
     * 查看学生简历
     */
    private void viewStudentResume() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择一名学生", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int studentId = (int) tableModel.getValueAt(selectedRow, 0);
        Student student = studentDao.findById(studentId);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "学生信息不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (student.getResumePath() == null) {
            JOptionPane.showMessageDialog(this, "该学生尚未上传简历", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 打开简历文件
        try {
            java.awt.Desktop.getDesktop().open(new java.io.File(student.getResumePath()));
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "无法打开简历文件: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 