package view.teacher;

import entity.User;
import entity.Student;
import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TeacherStudentPanel extends JPanel {
    private User currentUser;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton viewLogButton;
    private JButton manageScoreButton;

    public TeacherStudentPanel(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadStudents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 创建标题
        JLabel titleLabel = new JLabel("学生管理", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"学号", "姓名", "院系", "专业", "班级", "成绩"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(scrollPane, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        viewLogButton = new JButton("查看日志");
        manageScoreButton = new JButton("管理成绩");

        viewLogButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int studentId = (int) studentTable.getValueAt(selectedRow, 0);
                showStudentLog(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });

        manageScoreButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int studentId = (int) studentTable.getValueAt(selectedRow, 0);
                showScoreDialog(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个学生！");
            }
        });

        buttonPanel.add(viewLogButton);
        buttonPanel.add(manageScoreButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM students WHERE teacher = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUser.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getString("major"),
                    rs.getString("class_name"),
                    rs.getFloat("score")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
            DBUtil.closeConnection(conn);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载学生信息失败: " + e.getMessage());
        }
    }

    private void showStudentLog(int studentId) {
        // 创建并显示学生日志查看窗口
        JDialog logDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "学生日志", true);
        logDialog.setSize(800, 600);
        logDialog.setLocationRelativeTo(this);
        logDialog.add(new StudentLogViewPanel(studentId));
        logDialog.setVisible(true);
    }

    private void showScoreDialog(int studentId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "管理成绩", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel scoreLabel = new JLabel("成绩:");
        JTextField scoreField = new JTextField(10);
        
        formPanel.add(scoreLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(scoreField, gbc);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(e -> {
            try {
                float score = Float.parseFloat(scoreField.getText());
                if (score < 0 || score > 100) {
                    JOptionPane.showMessageDialog(dialog, "成绩必须在0-100之间！");
                    return;
                }

                Connection conn = DBUtil.getConnection();
                String sql = "UPDATE students SET score = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setFloat(1, score);
                pstmt.setInt(2, studentId);
                pstmt.executeUpdate();
                pstmt.close();
                DBUtil.closeConnection(conn);

                dialog.dispose();
                loadStudents();
                JOptionPane.showMessageDialog(this, "成绩更新成功！");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的成绩！");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "更新成绩失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
} 