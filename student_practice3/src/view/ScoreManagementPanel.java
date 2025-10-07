package view;

import entity.Student;
import utils.StudentManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ScoreManagementPanel extends JPanel {
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton editButton;
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> sortComboBox;
    
    public ScoreManagementPanel() {
        initComponents();
        loadScores();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("刷新");
        editButton = new JButton("编辑成绩");
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");
        sortComboBox = new JComboBox<>(new String[]{"按成绩降序", "按成绩升序", "按姓名排序"});
        
        toolBar.add(refreshButton);
        toolBar.add(editButton);
        toolBar.add(new JLabel("搜索:"));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        toolBar.add(new JLabel("排序:"));
        toolBar.add(sortComboBox);
        
        // 创建表格
        String[] columnNames = {"ID", "姓名", "院系", "专业", "班级", "负责教师", "成绩"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scoreTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        
        // 添加统计面板
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBorder(BorderFactory.createTitledBorder("成绩统计"));
        
        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 刷新按钮
        refreshButton.addActionListener(e -> loadScores());
        
        // 编辑成绩按钮
        editButton.addActionListener(e -> {
            int row = scoreTable.getSelectedRow();
            if (row >= 0) {
                int studentId = (int) scoreTable.getValueAt(row, 0);
                Student student = StudentManager.getStudentById(studentId);
                if (student != null) {
                    showScoreEditDialog(student);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });
        
        // 搜索按钮
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Student> students = StudentManager.searchStudents(keyword);
                updateTable(students);
            } else {
                loadScores();
            }
        });
        
        // 排序下拉框
        sortComboBox.addActionListener(e -> {
            String selected = (String) sortComboBox.getSelectedItem();
            if (selected != null) {
                switch (selected) {
                    case "按成绩降序":
                        updateTable(StudentManager.getAllStudentsSortedByScore());
                        break;
                    case "按成绩升序":
                        updateTable(StudentManager.getAllStudentsSortedByScoreAsc());
                        break;
                    case "按姓名排序":
                        updateTable(StudentManager.getAllStudentsSortedByName());
                        break;
                }
            }
        });
    }
    
    private void loadScores() {
        List<Student> students = StudentManager.getAllStudents();
        updateTable(students);
        updateStats(students);
    }
    
    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            Object[] rowData = {
                student.getId(),
                student.getName(),
                student.getDepartment(),
                student.getMajor(),
                student.getClassName(),
                student.getTeacherName(),
                student.getScore()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void updateStats(List<Student> students) {
        if (students.isEmpty()) {
            return;
        }
        
        // 计算统计数据
        float totalScore = 0;
        float maxScore = Float.MIN_VALUE;
        float minScore = Float.MAX_VALUE;
        int passCount = 0;
        
        for (Student student : students) {
            float score = student.getScore();
            totalScore += score;
            maxScore = Math.max(maxScore, score);
            minScore = Math.min(minScore, score);
            if (score >= 60) {
                passCount++;
            }
        }
        
        float avgScore = totalScore / students.size();
        float passRate = (float) passCount / students.size() * 100;
        
        // 更新统计面板
        Component[] components = ((JPanel) getComponent(2)).getComponents();
        if (components.length == 0) {
            JPanel statsPanel = (JPanel) getComponent(2);
            statsPanel.add(new JLabel(String.format("平均分: %.2f", avgScore)));
            statsPanel.add(new JLabel(String.format("最高分: %.2f", maxScore)));
            statsPanel.add(new JLabel(String.format("最低分: %.2f", minScore)));
            statsPanel.add(new JLabel(String.format("及格率: %.2f%%", passRate)));
        } else {
            ((JLabel) components[0]).setText(String.format("平均分: %.2f", avgScore));
            ((JLabel) components[1]).setText(String.format("最高分: %.2f", maxScore));
            ((JLabel) components[2]).setText(String.format("最低分: %.2f", minScore));
            ((JLabel) components[3]).setText(String.format("及格率: %.2f%%", passRate));
        }
    }
    
    private void showScoreEditDialog(Student student) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                   "编辑成绩",
                                   true);
        dialog.setSize(300, 150);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("学生:"));
        formPanel.add(new JLabel(student.getName()));
        formPanel.add(new JLabel("成绩:"));
        JTextField scoreField = new JTextField(String.valueOf(student.getScore()));
        formPanel.add(scoreField);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            try {
                float score = Float.parseFloat(scoreField.getText().trim());
                if (score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
                
                student.setScore(score);
                if (StudentManager.updateStudent(student)) {
                    JOptionPane.showMessageDialog(dialog, "成绩修改成功！");
                    dialog.dispose();
                    loadScores();
                } else {
                    JOptionPane.showMessageDialog(dialog, "成绩修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的成绩（0-100）！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
} 