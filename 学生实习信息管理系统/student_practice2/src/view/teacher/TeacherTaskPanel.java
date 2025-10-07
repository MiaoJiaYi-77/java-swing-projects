package view.teacher;

import dao.StudentDao;
import dao.TaskDao;
import dao.impl.StudentDaoImpl;
import dao.impl.TaskDaoImpl;
import entity.Student;
import entity.Task;
import entity.Teacher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;

/**
 * 教师任务管理面板
 */
public class TeacherTaskPanel extends JPanel {
    private Teacher teacher;
    private TaskDao taskDao = new TaskDaoImpl();
    private StudentDao studentDao = new StudentDaoImpl();
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    
    public TeacherTaskPanel(Teacher teacher) {
        this.teacher = teacher;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("任务管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "学生姓名", "任务名称", "创建时间", "截止时间", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        
        // 添加表格双击事件
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewTaskDetail();
                }
            }
        });
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(taskTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加按钮
        addButton = new JButton("添加任务");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addTask();
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑按钮
        editButton = new JButton("编辑任务");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editTask();
            }
        });
        buttonPanel.add(editButton);
        
        // 删除按钮
        deleteButton = new JButton("删除任务");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteTask();
            }
        });
        buttonPanel.add(deleteButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTaskList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载任务列表
        refreshTaskList();
    }
    
    /**
     * 刷新任务列表
     */
    private void refreshTaskList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取教师分配的所有任务
        List<Task> tasks = taskDao.findByAssignerId(teacher.getUserId());
        for (Task task : tasks) {
            Object[] rowData = {
                task.getId(),
                task.getStudentName(),
                task.getTitle(),
                task.getCreateTime(),
                task.getDeadline(),
                task.getStatus() == 0 ? "未完成" : "已完成"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 查看任务详情
     */
    private void viewTaskDetail() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        Task task = taskDao.findById(taskId);
        if (task == null) {
            JOptionPane.showMessageDialog(this, "任务不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建任务详情对话框
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "任务详情", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "任务详情", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("任务详情");
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(null);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学生姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学生姓名:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JTextField studentNameField = new JTextField(task.getStudentName(), 20);
        studentNameField.setEditable(false);
        formPanel.add(studentNameField, gbc);
        
        // 任务名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("任务名称:"), gbc);
        
        gbc.gridx = 1;
        JTextField titleField = new JTextField(task.getTitle(), 20);
        titleField.setEditable(false);
        formPanel.add(titleField, gbc);
        
        // 任务描述
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("任务描述:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea descriptionArea = new JTextArea(task.getDescription(), 5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setEditable(false);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 创建时间
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("创建时间:"), gbc);
        
        gbc.gridx = 1;
        JTextField createTimeField = new JTextField(task.getCreateTime().toString(), 20);
        createTimeField.setEditable(false);
        formPanel.add(createTimeField, gbc);
        
        // 截止时间
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("截止时间:"), gbc);
        
        gbc.gridx = 1;
        JTextField deadlineField = new JTextField(task.getDeadline() != null ? task.getDeadline().toString() : "", 20);
        deadlineField.setEditable(false);
        formPanel.add(deadlineField, gbc);
        
        // 状态
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("状态:"), gbc);
        
        gbc.gridx = 1;
        JTextField statusField = new JTextField(task.getStatus() == 0 ? "未完成" : "已完成", 20);
        statusField.setEditable(false);
        formPanel.add(statusField, gbc);
        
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
     * 添加任务
     */
    private void addTask() {
        // 获取教师负责的所有学生
        List<Student> students = studentDao.findByTeacherId(teacher.getId());
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "您没有负责的学生", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建添加任务对话框
        Window window2 = SwingUtilities.getWindowAncestor(this);
        JDialog dialog2;
        if (window2 instanceof Frame) {
            dialog2 = new JDialog((Frame) window2, "添加任务", true);
        } else if (window2 instanceof Dialog) {
            dialog2 = new JDialog((Dialog) window2, "添加任务", true);
        } else {
            dialog2 = new JDialog();
            dialog2.setTitle("添加任务");
            dialog2.setModal(true);
        }
        dialog2.setLayout(new BorderLayout());
        dialog2.setSize(400, 400);
        dialog2.setLocationRelativeTo(null);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学生选择
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学生:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JComboBox<String> studentComboBox = new JComboBox<>();
        for (Student student : students) {
            studentComboBox.addItem(student.getName());
        }
        formPanel.add(studentComboBox, gbc);
        
        // 任务名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("任务名称:"), gbc);
        
        gbc.gridx = 1;
        JTextField titleField = new JTextField(20);
        formPanel.add(titleField, gbc);
        
        // 任务描述
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("任务描述:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 截止时间
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("截止时间:"), gbc);
        
        gbc.gridx = 1;
        JTextField deadlineField = new JTextField(20);
        deadlineField.setToolTipText("格式: yyyy-MM-dd HH:mm:ss");
        formPanel.add(deadlineField, gbc);
        
        dialog2.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String description = descriptionArea.getText().trim();
                String deadlineText = deadlineField.getText().trim();
                
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog2, "任务名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 获取选中的学生
                int selectedIndex = studentComboBox.getSelectedIndex();
                if (selectedIndex == -1) {
                    JOptionPane.showMessageDialog(dialog2, "请选择学生", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Student selectedStudent = students.get(selectedIndex);
                
                // 创建任务对象
                Task task = new Task();
                task.setStudentId(selectedStudent.getId());
                task.setAssignerId(teacher.getUserId());
                task.setTitle(title);
                task.setDescription(description);
                task.setCreateTime(new Date());
                task.setStatus(0); // 未完成
                
                // 设置截止时间（如果有）
                if (!deadlineText.isEmpty()) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        task.setDeadline(sdf.parse(deadlineText));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog2, "截止时间格式错误，请使用yyyy-MM-dd HH:mm:ss格式", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                // 保存任务
                int result = taskDao.add(task);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog2, "添加成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog2.dispose();
                    refreshTaskList();
                } else {
                    JOptionPane.showMessageDialog(dialog2, "添加失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog2.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        dialog2.add(buttonPanel, BorderLayout.SOUTH);
        dialog2.setVisible(true);
    }
    
    /**
     * 编辑任务
     */
    private void editTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的任务", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        Task task = taskDao.findById(taskId);
        if (task == null) {
            JOptionPane.showMessageDialog(this, "任务不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建编辑任务对话框
        Window window3 = SwingUtilities.getWindowAncestor(this);
        JDialog dialog3;
        if (window3 instanceof Frame) {
            dialog3 = new JDialog((Frame) window3, "编辑任务", true);
        } else if (window3 instanceof Dialog) {
            dialog3 = new JDialog((Dialog) window3, "编辑任务", true);
        } else {
            dialog3 = new JDialog();
            dialog3.setTitle("编辑任务");
            dialog3.setModal(true);
        }
        dialog3.setLayout(new BorderLayout());
        dialog3.setSize(400, 350);
        dialog3.setLocationRelativeTo(null);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学生姓名（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("学生姓名:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JTextField studentNameField = new JTextField(task.getStudentName(), 20);
        studentNameField.setEditable(false);
        formPanel.add(studentNameField, gbc);
        
        // 任务名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("任务名称:"), gbc);
        
        gbc.gridx = 1;
        JTextField titleField = new JTextField(task.getTitle(), 20);
        formPanel.add(titleField, gbc);
        
        // 任务描述
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("任务描述:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea descriptionArea = new JTextArea(task.getDescription(), 5, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 截止时间
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("截止时间:"), gbc);
        
        gbc.gridx = 1;
        JTextField deadlineField = new JTextField(task.getDeadline() != null ? 
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(task.getDeadline()) : "", 20);
        deadlineField.setToolTipText("格式: yyyy-MM-dd HH:mm:ss");
        formPanel.add(deadlineField, gbc);
        
        dialog3.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String description = descriptionArea.getText().trim();
                String deadlineText = deadlineField.getText().trim();
                
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog3, "任务名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 更新任务信息
                task.setTitle(title);
                task.setDescription(description);
                
                // 设置截止时间（如果有）
                if (!deadlineText.isEmpty()) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        task.setDeadline(sdf.parse(deadlineText));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog3, "截止时间格式错误，请使用yyyy-MM-dd HH:mm:ss格式", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    task.setDeadline(null);
                }
                
                // 保存任务
                int result = taskDao.update(task);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog3, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog3.dispose();
                    refreshTaskList();
                } else {
                    JOptionPane.showMessageDialog(dialog3, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog3.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        dialog3.add(buttonPanel, BorderLayout.SOUTH);
        dialog3.setVisible(true);
    }
    
    /**
     * 删除任务
     */
    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的任务", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除选中的任务吗？", "确认", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int taskId = (int) tableModel.getValueAt(selectedRow, 0);
            int result = taskDao.deleteById(taskId);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshTaskList();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 