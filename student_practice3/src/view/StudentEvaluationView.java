package view;

import entity.Evaluation;
import utils.EvaluationManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class StudentEvaluationView extends JFrame {
    private final Integer studentId;
    private JTable evaluationTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JLabel averageScoreLabel;
    
    public StudentEvaluationView(Integer studentId) {
        this.studentId = studentId;
        initComponents();
        loadEvaluations();
    }
    
    private void initComponents() {
        setTitle("我的评价");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建顶部面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        averageScoreLabel = new JLabel("平均分：暂无");
        topPanel.add(averageScoreLabel);
        
        // 创建表格模型
        String[] columnNames = {"评价人", "身份", "评分", "评语", "评价时间"};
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
        refreshButton = new JButton("刷新列表");
        buttonPanel.add(refreshButton);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadEvaluations());
        
        // 表格双击事件
        evaluationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = evaluationTable.getSelectedRow();
                    if (row >= 0) {
                        showEvaluationDetail(row);
                    }
                }
            }
        });
    }
    
    private void loadEvaluations() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取学生的所有评价
        List<Evaluation> evaluations = EvaluationManager.getStudentEvaluations(studentId);
        
        // 计算平均分
        if (!evaluations.isEmpty()) {
            double totalScore = 0;
            for (Evaluation evaluation : evaluations) {
                totalScore += evaluation.getScore();
            }
            double averageScore = totalScore / evaluations.size();
            averageScoreLabel.setText(String.format("平均分：%.2f", averageScore));
        } else {
            averageScoreLabel.setText("平均分：暂无");
        }
        
        // 格式化日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        // 添加数据到表格
        for (Evaluation evaluation : evaluations) {
            Object[] rowData = {
                evaluation.getEvaluatorName(),
                evaluation.getEvaluatorRole(),
                evaluation.getScore(),
                evaluation.getComment(),
                dateFormat.format(evaluation.getCreatedAt())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showEvaluationDetail(int row) {
        String evaluator = (String) tableModel.getValueAt(row, 0);
        String role = (String) tableModel.getValueAt(row, 1);
        Double score = (Double) tableModel.getValueAt(row, 2);
        String comment = (String) tableModel.getValueAt(row, 3);
        String time = (String) tableModel.getValueAt(row, 4);
        
        // 创建详情对话框
        JDialog dialog = new JDialog(this, "评价详情", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建详情面板
        JPanel detailPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        detailPanel.add(new JLabel("评价人：" + evaluator));
        detailPanel.add(new JLabel("身份：" + role));
        detailPanel.add(new JLabel("评分：" + score));
        detailPanel.add(new JLabel("评价时间：" + time));
        detailPanel.add(new JLabel("评语："));
        
        JTextArea commentArea = new JTextArea(comment);
        commentArea.setEditable(false);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane commentScrollPane = new JScrollPane(commentArea);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        dialog.add(detailPanel, BorderLayout.NORTH);
        dialog.add(commentScrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            StudentEvaluationView view = new StudentEvaluationView(1);
            view.setVisible(true);
        });
    }
} 