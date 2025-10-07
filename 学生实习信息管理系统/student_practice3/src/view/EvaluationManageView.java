package view;

import entity.Evaluation;
import utils.EvaluationManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class EvaluationManageView extends JFrame {
    private final Integer evaluatorId;
    private final String evaluatorRole;
    private JTable evaluationTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    
    public EvaluationManageView(Integer evaluatorId, String evaluatorRole) {
        this.evaluatorId = evaluatorId;
        this.evaluatorRole = evaluatorRole;
        initComponents();
        loadEvaluations();
    }
    
    private void initComponents() {
        setTitle("评价管理");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建表格模型
        String[] columnNames = {"ID", "学生姓名", "评分", "评语", "评价时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // 创建表格
        evaluationTable = new JTable(tableModel);
        evaluationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(evaluationTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加评价");
        editButton = new JButton("修改评价");
        deleteButton = new JButton("删除评价");
        refreshButton = new JButton("刷新列表");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 添加评价按钮事件
        addButton.addActionListener(e -> showEvaluationDialog(null));
        
        // 修改评价按钮事件
        editButton.addActionListener(e -> {
            int selectedRow = evaluationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int evaluationId = (int) tableModel.getValueAt(selectedRow, 0);
                Evaluation evaluation = EvaluationManager.getEvaluationById(evaluationId);
                if (evaluation != null) {
                    showEvaluationDialog(evaluation);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个评价！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 删除评价按钮事件
        deleteButton.addActionListener(e -> {
            int selectedRow = evaluationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int evaluationId = (int) tableModel.getValueAt(selectedRow, 0);
                deleteEvaluation(evaluationId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个评价！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadEvaluations());
    }
    
    private void loadEvaluations() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取评价者的所有评价
        List<Evaluation> evaluations = EvaluationManager.getEvaluatorEvaluations(evaluatorId);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (Evaluation evaluation : evaluations) {
            Object[] rowData = {
                evaluation.getId(),
                evaluation.getStudentName(),
                evaluation.getScore(),
                evaluation.getComment(),
                dateFormat.format(evaluation.getCreatedAt())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showEvaluationDialog(Evaluation evaluation) {
        // 创建对话框
        JDialog dialog = new JDialog(this, evaluation == null ? "添加评价" : "修改评价", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        
        // 如果是添加评价，需要选择学生
        JComboBox<String> studentComboBox = null;
        if (evaluation == null) {
            formPanel.add(new JLabel("学生:"));
            studentComboBox = new JComboBox<>();
            // TODO: 从数据库加载学生列表
            formPanel.add(studentComboBox);
        }
        
        formPanel.add(new JLabel("评分 (0-100):"));
        JTextField scoreField = new JTextField(10);
        if (evaluation != null) {
            scoreField.setText(String.valueOf(evaluation.getScore()));
        }
        formPanel.add(scoreField);
        
        formPanel.add(new JLabel("评语:"));
        JTextArea commentArea = new JTextArea(5, 20);
        commentArea.setLineWrap(true);
        if (evaluation != null) {
            commentArea.setText(evaluation.getComment());
        }
        JScrollPane commentScrollPane = new JScrollPane(commentArea);
        formPanel.add(commentScrollPane);
        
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
        final JComboBox<String> finalStudentComboBox = studentComboBox;
        submitButton.addActionListener(e -> {
            try {
                // 验证评分
                double score = Double.parseDouble(scoreField.getText().trim());
                if (score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
                
                // 验证评语
                String comment = commentArea.getText().trim();
                if (comment.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入评语！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (evaluation == null) {
                    // 添加评价
                    if (finalStudentComboBox.getSelectedIndex() == -1) {
                        JOptionPane.showMessageDialog(dialog, "请选择学生！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // TODO: 获取选中学生的ID
                    int studentId = 1; // 临时使用固定值
                    
                    Evaluation newEvaluation = new Evaluation(studentId, evaluatorId, score, comment);
                    if (EvaluationManager.addEvaluation(newEvaluation)) {
                        JOptionPane.showMessageDialog(dialog, "评价添加成功！");
                        dialog.dispose();
                        loadEvaluations();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "评价添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    // 修改评价
                    evaluation.setScore(score);
                    evaluation.setComment(comment);
                    if (EvaluationManager.updateEvaluation(evaluation)) {
                        JOptionPane.showMessageDialog(dialog, "评价修改成功！");
                        dialog.dispose();
                        loadEvaluations();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "评价修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入0-100之间的评分！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteEvaluation(int evaluationId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要删除该评价吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // TODO: 获取学生ID
            int studentId = 1; // 临时使用固定值
            
            if (EvaluationManager.deleteEvaluation(evaluationId, studentId)) {
                JOptionPane.showMessageDialog(this, "评价删除成功！");
                loadEvaluations();
            } else {
                JOptionPane.showMessageDialog(this, "评价删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            EvaluationManageView view = new EvaluationManageView(1, "教师");
            view.setVisible(true);
        });
    }
} 