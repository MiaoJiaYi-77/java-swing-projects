package com.categoryManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddCategory extends JFrame {
    private JTextField categoryNameField;

    public AddCategory() {
        setTitle("添加大类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel nameLabel = new JLabel("大类科目名称:");
        nameLabel.setBounds(20, 20, 100, 20);
        add(nameLabel);

        categoryNameField = new JTextField();
        categoryNameField.setBounds(120, 20, 200, 20);
        add(categoryNameField);

        JButton addButton = new JButton("确认添加");
        addButton.setBounds(120, 60, 100, 30);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String categoryName = categoryNameField.getText().trim();
                if (!categoryName.isEmpty()) {
                    addCategoryToDatabase(categoryName);
                } else {
                    JOptionPane.showMessageDialog(AddCategory.this, "请输入大类科目名称");
                }
            }
        });
        add(addButton);

        setVisible(true);
    }

    private void addCategoryToDatabase(String categoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO category (name) VALUES (?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, categoryName);
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "大类科目添加成功！");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "添加大类科目失败");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加大类科目失败: " + ex.getMessage());
        }
    }


}
