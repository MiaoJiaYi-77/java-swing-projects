package com.科目管理;

import com.example.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EditCategoryFrame extends JFrame {
    private JTextField nameField;
    private int categoryId;

    public EditCategoryFrame(int categoryId) {
        this.categoryId = categoryId;

        setTitle("修改大类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(2, 2));

        add(new JLabel("大类科目名称:"));
        nameField = new JTextField();
        add(nameField);

        JButton updateButton = new JButton("修改");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateCategory();
            }
        });
        add(updateButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        add(cancelButton);

        loadCategory();
    }

    private void loadCategory() {
        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT name FROM category WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void updateCategory() {
        String name = nameField.getText();

        try (Connection conn = Database.getConnection()) {
            String sql = "UPDATE category SET name = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, categoryId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "大类科目修改成功！");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改大类科目失败: " + ex.getMessage());
        }
    }
}

