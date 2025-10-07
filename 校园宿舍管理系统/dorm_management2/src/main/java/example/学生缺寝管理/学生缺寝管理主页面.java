package example.学生缺寝管理;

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


public class 学生缺寝管理主页面 extends JFrame {
    public static void main(String[] args) {
        new 学生缺寝管理主页面().setVisible(true);
    }

    private JPanel mainPanel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton findButton;
    private JButton updateButton;
    private JButton returnButton;
    private JTable table;
    private DefaultTableModel model;

    public 学生缺寝管理主页面() {
        setTitle("缺勤记录管理系统");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("记录ID");
        model.addColumn("学生ID");
        model.addColumn("缺寝日期");

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        addButton = new JButton("添加缺勤记录");
        deleteButton = new JButton("删除缺勤记录");
        findButton = new JButton("查找缺勤记录");
        updateButton = new JButton("修改缺勤记录");
        returnButton = new JButton("返回主页面");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(findButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(returnButton);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 增加缺寝().setVisible(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 删除缺寝().setVisible(true);
            }
        });

        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findAbsence();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new 修改缺寝().setVisible(true);
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new 主界面().setVisible(true);
            }
        });

        findAbsence();

        setVisible(true);
    }

    private void findAbsence() {
        model.setRowCount(0);

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT * FROM student_absence";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int studentId = rs.getInt("student_id");
                String absenceDate = rs.getString("absence_date");
                model.addRow(new Object[]{id, studentId, absenceDate});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询学生信息失败: " + ex.getMessage());
        }
    }

}
