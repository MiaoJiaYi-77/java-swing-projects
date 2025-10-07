package student;

import log.Database;
import log.MainFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class StudentFrame extends JFrame {

    private JPanel mainPanel;
    private JButton addStudentButton;
    private JButton deleteStudentButton;
    private JButton findStudentButton;
    private JButton updateStudentButton;
    private JButton importStudentButton;
    private JButton exportStudentButton;
    private JButton returnButton;

    private JTable table;
    private DefaultTableModel model;

    public static void main(String[] args) {
        new StudentFrame().setVisible(true);
    }

    public StudentFrame() {
        setTitle("学生信息管理系统");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        JLabel titleLabel = new JLabel("学生信息", JLabel.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 25));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("姓名");
        model.addColumn("学号");
        model.addColumn("性别");
        model.addColumn("年龄");
        model.addColumn("电话号码");

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        addStudentButton = new JButton("添加");
        deleteStudentButton = new JButton("删除");
        findStudentButton = new JButton("刷新");
        updateStudentButton = new JButton("修改");
        importStudentButton = new JButton("导入");
        exportStudentButton = new JButton("导出");
        returnButton = new JButton("返回");

        buttonPanel.add(addStudentButton);
        buttonPanel.add(deleteStudentButton);
        buttonPanel.add(findStudentButton);
        buttonPanel.add(updateStudentButton);
        buttonPanel.add(importStudentButton);
        buttonPanel.add(exportStudentButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainFrame().setVisible(true);
            }
        });

        addStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Add().setVisible(true);
            }
        });

        deleteStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int studentId = (int) model.getValueAt(selectedRow, 0);
                    deleteStudent(studentId);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的学生");
                }
            }
        });

        findStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findStudent();
            }
        });

        updateStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    int studentId = (int) model.getValueAt(selectedRow, 0);
                    new Modify().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的学生");
                }
            }
        });

        importStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Import().setVisible(true);
                findStudent();
            }
        });

        exportStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Export().setVisible(true);
            }
        });

        findStudent();

        setVisible(true);
    }

    private void findStudent() {
        model.setRowCount(0);

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM student";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("gender"));
                row.add(rs.getInt("age"));
                row.add(rs.getString("phone"));
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询学生信息失败: " + ex.getMessage());
        }
    }

    private void deleteStudent(int studentId) {
        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM student WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, "学生删除成功！");
                findStudent(); // 重新加载数据
            } else {
                JOptionPane.showMessageDialog(this, "删除学生失败：找不到对应的学生");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除学生失败: " + ex.getMessage());
        }
    }
}
