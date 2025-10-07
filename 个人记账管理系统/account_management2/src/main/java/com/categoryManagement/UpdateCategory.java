package com.categoryManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UpdateCategory extends JFrame {
    private JComboBox<String> categoryComboBox;
    private JTextField newNameField;

    public UpdateCategory() {
        setTitle("修改大类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2));
        JLabel categoryLabel = new JLabel("选择大类科目:");
        JLabel newNameLabel = new JLabel("新名称:");
        categoryComboBox = new JComboBox<>();
        newNameField = new JTextField();
        JButton updateButton = new JButton("确认更新");

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String newCategoryName = newNameField.getText().trim();
                if (categoryComboBox.getItemCount() > 0 && !newCategoryName.isEmpty()) {
                    String selectedCategory = (String) categoryComboBox.getSelectedItem();
                    updateCategoryInDatabase(selectedCategory, newCategoryName);
                } else {
                    JOptionPane.showMessageDialog(UpdateCategory.this, "请选择大类科目并输入新名称");
                }
            }
        });

        panel.add(categoryLabel);
        panel.add(categoryComboBox);
        panel.add(newNameLabel);
        panel.add(newNameField);
        panel.add(new JLabel());
        panel.add(updateButton);

        loadCategories();

        add(panel);
        setVisible(true);
    }

    private void loadCategories() {
        categoryComboBox.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT name FROM category";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String categoryName = rs.getString("name");
                categoryComboBox.addItem(categoryName);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "无法加载大类科目列表: " + ex.getMessage());
        }
    }

    private void updateCategoryInDatabase(String oldCategoryName, String newCategoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE category SET name = ? WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newCategoryName);
            stmt.setString(2, oldCategoryName);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "大类科目更新成功！");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "更新大类科目失败");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新大类科目失败: " + ex.getMessage());
        }
    }

}
