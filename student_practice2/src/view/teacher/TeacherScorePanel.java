package view.teacher;

import dao.ScoreDao;
import dao.StudentDao;
import dao.impl.ScoreDaoImpl;
import dao.impl.StudentDaoImpl;
import entity.Score;
import entity.Student;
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
 * 教师评分管理面板
 */
public class TeacherScorePanel extends JPanel {
    private Teacher teacher;
    private ScoreDao scoreDao = new ScoreDaoImpl();
    private StudentDao studentDao = new StudentDaoImpl();
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    
    public TeacherScorePanel(Teacher teacher) {
        this.teacher = teacher;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("评分管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        String[] columnNames = {"ID", "学生姓名", "分数", "评语", "评分时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scoreTable = new JTable(tableModel);
        scoreTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        scoreTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        scoreTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        scoreTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        scoreTable.getColumnModel().getColumn(3).setPreferredWidth(300);
        scoreTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        // 添加表格双击事件
        scoreTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewScoreDetail();
                }
            }
        });
        
        // 添加表格滚动面板
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加按钮
        addButton = new JButton("添加评分");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addScore();
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑按钮
        editButton = new JButton("编辑评分");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editScore();
            }
        });
        buttonPanel.add(editButton);
        
        // 删除按钮
        deleteButton = new JButton("删除评分");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteScore();
            }
        });
        buttonPanel.add(deleteButton);
        
        // 刷新按钮
        refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshScoreList();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载评分列表
        refreshScoreList();
    }
    
    /**
     * 刷新评分列表
     */
    private void refreshScoreList() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取教师的所有评分记录
        List<Score> scores = scoreDao.findByTeacherId(teacher.getId());
        for (Score score : scores) {
            Object[] rowData = {
                score.getId(),
                score.getStudentName(),
                score.getScore(),
                score.getComment(),
                score.getCreateTime()
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 查看评分详情
     */
    private void viewScoreDetail() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        int scoreId = (int) tableModel.getValueAt(selectedRow, 0);
        Score score = scoreDao.findById(scoreId);
        if (score == null) {
            JOptionPane.showMessageDialog(this, "评分记录不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建评分详情对话框
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "评分详情", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "评分详情", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("评分详情");
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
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
        JTextField studentNameField = new JTextField(score.getStudentName(), 20);
        studentNameField.setEditable(false);
        formPanel.add(studentNameField, gbc);
        
        // 分数
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("分数:"), gbc);
        
        gbc.gridx = 1;
        JTextField scoreField = new JTextField(String.valueOf(score.getScore()), 20);
        scoreField.setEditable(false);
        formPanel.add(scoreField, gbc);
        
        // 评语
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("评语:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea commentArea = new JTextArea(score.getComment(), 5, 20);
        commentArea.setLineWrap(true);
        commentArea.setEditable(false);
        formPanel.add(new JScrollPane(commentArea), gbc);
        
        // 评分时间
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("评分时间:"), gbc);
        
        gbc.gridx = 1;
        JTextField createTimeField = new JTextField(score.getCreateTime().toString(), 20);
        createTimeField.setEditable(false);
        formPanel.add(createTimeField, gbc);
        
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
     * 添加评分
     */
    private void addScore() {
        // 获取教师负责的所有学生
        List<Student> students = studentDao.findByTeacherId(teacher.getId());
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "您没有负责的学生", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建添加评分对话框
        Window window2 = SwingUtilities.getWindowAncestor(this);
        JDialog dialog2;
        if (window2 instanceof Frame) {
            dialog2 = new JDialog((Frame) window2, "添加评分", true);
        } else if (window2 instanceof Dialog) {
            dialog2 = new JDialog((Dialog) window2, "添加评分", true);
        } else {
            dialog2 = new JDialog();
            dialog2.setTitle("添加评分");
            dialog2.setModal(true);
        }
        dialog2.setLayout(new BorderLayout());
        dialog2.setSize(400, 350);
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
        
        // 分数
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("分数:"), gbc);
        
        gbc.gridx = 1;
        JTextField scoreField = new JTextField(20);
        formPanel.add(scoreField, gbc);
        
        // 评语
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("评语:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea commentArea = new JTextArea(5, 20);
        commentArea.setLineWrap(true);
        formPanel.add(new JScrollPane(commentArea), gbc);
        
        dialog2.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String scoreText = scoreField.getText().trim();
                String comment = commentArea.getText().trim();
                
                if (scoreText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog2, "分数不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 验证分数格式
                double scoreValue;
                try {
                    scoreValue = Double.parseDouble(scoreText);
                    if (scoreValue < 0 || scoreValue > 100) {
                        JOptionPane.showMessageDialog(dialog2, "分数必须在0-100之间", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog2, "分数必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 获取选中的学生
                int selectedIndex = studentComboBox.getSelectedIndex();
                if (selectedIndex == -1) {
                    JOptionPane.showMessageDialog(dialog2, "请选择学生", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Student selectedStudent = students.get(selectedIndex);
                
                // 创建评分对象
                Score score = new Score();
                score.setStudentId(selectedStudent.getId());
                score.setTeacherId(teacher.getId());
                score.setScore(scoreValue);
                score.setComment(comment);
                score.setCreateTime(new Date());
                
                // 保存评分
                int result = scoreDao.add(score);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog2, "添加成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog2.dispose();
                    refreshScoreList();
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
     * 编辑评分
     */
    private void editScore() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的评分", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int scoreId = (int) tableModel.getValueAt(selectedRow, 0);
        Score score = scoreDao.findById(scoreId);
        if (score == null) {
            JOptionPane.showMessageDialog(this, "评分记录不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建编辑评分对话框
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, "编辑评分", true);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, "编辑评分", true);
        } else {
            dialog = new JDialog();
            dialog.setTitle("编辑评分");
            dialog.setModal(true);
        }
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);
        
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
        JTextField studentNameField = new JTextField(score.getStudentName(), 20);
        studentNameField.setEditable(false);
        formPanel.add(studentNameField, gbc);
        
        // 分数
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("分数:"), gbc);
        
        gbc.gridx = 1;
        JTextField scoreField = new JTextField(String.valueOf(score.getScore()), 20);
        formPanel.add(scoreField, gbc);
        
        // 评语
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("评语:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea commentArea = new JTextArea(score.getComment(), 5, 20);
        commentArea.setLineWrap(true);
        formPanel.add(new JScrollPane(commentArea), gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String scoreText = scoreField.getText().trim();
                String comment = commentArea.getText().trim();
                
                if (scoreText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "分数不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 验证分数格式
                double scoreValue;
                try {
                    scoreValue = Double.parseDouble(scoreText);
                    if (scoreValue < 0 || scoreValue > 100) {
                        JOptionPane.showMessageDialog(dialog, "分数必须在0-100之间", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "分数必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 更新评分信息
                score.setScore(scoreValue);
                score.setComment(comment);
                
                // 保存评分
                int result = scoreDao.update(score);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshScoreList();
                } else {
                    JOptionPane.showMessageDialog(dialog, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    /**
     * 删除评分
     */
    private void deleteScore() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的评分", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除选中的评分吗？", "确认", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int scoreId = (int) tableModel.getValueAt(selectedRow, 0);
            int result = scoreDao.deleteById(scoreId);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshScoreList();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 