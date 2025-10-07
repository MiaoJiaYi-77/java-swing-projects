package view.teacher;

import entity.User;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

public class InternshipEvaluationPanel extends JPanel {
    private User currentUser;
    private JTable evaluationTable;
    private DefaultTableModel tableModel;
    private JButton addEvaluationButton;
    private JButton viewEvaluationButton;

    public InternshipEvaluationPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadEvaluations();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建标题
        JLabel titleLabel = new JLabel("实习评价管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"学号", "学生姓名", "实习单位", "评价日期", "评分", "评价内容"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        evaluationTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(evaluationTable);
        add(scrollPane, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        addEvaluationButton = new JButton("添加评价");
        viewEvaluationButton = new JButton("查看评价");

        addEvaluationButton.addActionListener(e -> showAddEvaluationDialog());
        viewEvaluationButton.addActionListener(e -> {
            int selectedRow = evaluationTable.getSelectedRow();
            if (selectedRow >= 0) {
                int studentId = (int) evaluationTable.getValueAt(selectedRow, 0);
                showViewEvaluationDialog(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });

        buttonPanel.add(addEvaluationButton);
        buttonPanel.add(viewEvaluationButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadEvaluations() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT e.*, s.name as student_name, c.name as company_name " +
                        "FROM evaluations e " +
                        "JOIN students s ON e.student_id = s.id " +
                        "LEFT JOIN internships i ON i.id = (SELECT internship_id FROM applications WHERE student_id = s.id LIMIT 1) " +
                        "LEFT JOIN companies c ON i.company_id = c.id " +
                        "WHERE e.evaluator_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getString("company_name"),
                    rs.getTimestamp("created_at"),
                    rs.getFloat("score"),
                    rs.getString("comment")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载评价信息失败: " + e.getMessage());
        }
    }

    private void showAddEvaluationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加评价", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学生选择下拉框
        JComboBox<String> studentComboBox = new JComboBox<>();
        loadStudentsIntoComboBox(studentComboBox);

        // 评分输入
        JTextField scoreField = new JTextField(10);
        
        // 评价内容
        JTextArea commentsArea = new JTextArea(5, 20);
        commentsArea.setLineWrap(true);
        JScrollPane commentsScrollPane = new JScrollPane(commentsArea);

        // 添加组件到面板
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("选择学生:"), gbc);
        gbc.gridx = 1;
        formPanel.add(studentComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("评分(0-100):"), gbc);
        gbc.gridx = 1;
        formPanel.add(scoreField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("评价内容:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(commentsScrollPane, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> {
            try {
                String selectedStudent = (String) studentComboBox.getSelectedItem();
                if (selectedStudent == null) {
                    JOptionPane.showMessageDialog(dialog, "请选择学生！");
                    return;
                }

                int studentId = Integer.parseInt(selectedStudent.split(" - ")[0]);
                float score = Float.parseFloat(scoreField.getText());
                if (score < 0 || score > 100) {
                    JOptionPane.showMessageDialog(dialog, "评分必须在0-100之间！");
                    return;
                }

                String comments = commentsArea.getText().trim();
                if (comments.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入评价内容！");
                    return;
                }

                saveEvaluation(studentId, score, comments);
                dialog.dispose();
                loadEvaluations();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的评分！");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void loadStudentsIntoComboBox(JComboBox<String> comboBox) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT id, name FROM students WHERE teacher = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                comboBox.addItem(rs.getInt("id") + " - " + rs.getString("name"));
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生列表失败: " + e.getMessage());
        }
    }

    private void saveEvaluation(int studentId, float score, String comments) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "INSERT INTO evaluations (student_id, evaluator_id, score, comment) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, currentUser.getId());
            pstmt.setFloat(3, score);
            pstmt.setString(4, comments);
            pstmt.executeUpdate();

            pstmt.close();
            DBUtil.closeConnection(conn);
            JOptionPane.showMessageDialog(this, "评价保存成功！");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存评价失败: " + e.getMessage());
        }
    }

    private void showViewEvaluationDialog(int studentId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT e.*, s.name as student_name " +
                        "FROM evaluations e " +
                        "JOIN students s ON e.student_id = s.id " +
                        "WHERE e.student_id = ? AND e.evaluator_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "查看评价", true);
                dialog.setSize(400, 400);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout());

                JPanel contentPanel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.fill = GridBagConstraints.HORIZONTAL;

                // 显示评价信息
                gbc.gridx = 0; gbc.gridy = 0;
                contentPanel.add(new JLabel("学生姓名: " + rs.getString("student_name")), gbc);

                gbc.gridy = 1;
                contentPanel.add(new JLabel("评价日期: " + rs.getTimestamp("created_at")), gbc);

                gbc.gridy = 2;
                contentPanel.add(new JLabel("评分: " + rs.getFloat("score")), gbc);

                gbc.gridy = 3;
                contentPanel.add(new JLabel("评价内容:"), gbc);

                JTextArea commentsArea = new JTextArea(rs.getString("comment"));
                commentsArea.setEditable(false);
                commentsArea.setLineWrap(true);
                commentsArea.setWrapStyleWord(true);
                JScrollPane scrollPane = new JScrollPane(commentsArea);
                gbc.gridy = 4;
                gbc.weighty = 1.0;
                gbc.fill = GridBagConstraints.BOTH;
                contentPanel.add(scrollPane, gbc);

                dialog.add(contentPanel, BorderLayout.CENTER);

                JButton closeButton = new JButton("关闭");
                closeButton.addActionListener(e -> dialog.dispose());
                JPanel buttonPanel = new JPanel();
                buttonPanel.add(closeButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);

                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "未找到该学生的评价记录！");
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查看评价失败: " + e.getMessage());
        }
    }
} 