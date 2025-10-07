package example.学生信息管理;

import example.管理员登陆.Database;
import example.管理员登陆.主界面;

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

public class 学生信息管理主页面 extends JFrame {

    private JPanel panel;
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
        new 学生信息管理主页面();
    }

    public 学生信息管理主页面() {
        setTitle("学生信息管理系统");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("姓名");
        model.addColumn("学号");
        model.addColumn("性别");
        model.addColumn("年龄");
        model.addColumn("联系方式");

        addStudentButton = new JButton("添加学生");
        deleteStudentButton = new JButton("删除学生");
        findStudentButton = new JButton("查找学生");
        updateStudentButton = new JButton("修改学生");
        importStudentButton = new JButton("导入学生信息");
        exportStudentButton = new JButton("导出学生信息");
        returnButton = new JButton("返回主页面");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addStudentButton);
        buttonPanel.add(deleteStudentButton);
        buttonPanel.add(findStudentButton);
        buttonPanel.add(updateStudentButton);
        buttonPanel.add(importStudentButton);
        buttonPanel.add(exportStudentButton);
        buttonPanel.add(returnButton);

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });

        addStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 增加学生().setVisible(true);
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
                    new 修改学生().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的学生");
                }
            }
        });

        importStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导入学生().setVisible(true);
                findStudent(); // 重新加载数据
            }
        });

        exportStudentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 导出学生().setVisible(true);
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);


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
                row.add(rs.getString("contact"));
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
