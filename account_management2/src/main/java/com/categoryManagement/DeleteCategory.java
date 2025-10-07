package com.categoryManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeleteCategory extends JFrame {
    private JComboBox<String> categoryComboBox;

    public DeleteCategory() {
        setTitle("删除大类科目");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        JLabel categoryLabel = new JLabel("选择大类科目:");
        categoryComboBox = new JComboBox<>();
        JButton deleteButton = new JButton("确认删除");

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCategory = (String) categoryComboBox.getSelectedItem();
                if (selectedCategory != null) {
                    int confirm = JOptionPane.showConfirmDialog(DeleteCategory.this,
                            "确认删除大类科目 '" + selectedCategory + "' 吗？", "确认删除",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        deleteCategoryFromDatabase(selectedCategory);
                    }
                } else {
                    JOptionPane.showMessageDialog(DeleteCategory.this, "请选择要删除的大类科目");
                }
            }
        });

        panel.add(categoryLabel);
        panel.add(categoryComboBox);
        panel.add(deleteButton);

        loadCategories();

        add(panel);
        setVisible(true);
    }

    private void loadCategories() {
        categoryComboBox.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT name FROM category";
            PreparedStatement stmt = conn.prepareStatement(sql);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                String categoryName = rs.getString("name");
                categoryComboBox.addItem(categoryName);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "无法加载大类科目列表: " + ex.getMessage());
        }
    }

    private void deleteCategoryFromDatabase(String categoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM category WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, categoryName);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "大类科目删除成功！");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "删除大类科目失败");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除大类科目失败: " + ex.getMessage());
        }
    }

}
