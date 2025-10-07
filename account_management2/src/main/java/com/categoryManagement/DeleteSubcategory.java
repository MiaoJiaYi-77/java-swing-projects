package com.categoryManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeleteSubcategory extends JFrame {
    private JComboBox<String> subcategoryComboBox;

    public DeleteSubcategory() {
        setTitle("删除小类科目");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        JLabel subcategoryLabel = new JLabel("选择小类科目:");
        subcategoryComboBox = new JComboBox<>();
        JButton deleteButton = new JButton("确认删除");

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedSubcategory = (String) subcategoryComboBox.getSelectedItem();
                if (selectedSubcategory != null) {
                    int confirm = JOptionPane.showConfirmDialog(DeleteSubcategory.this,
                            "确认删除小类科目 '" + selectedSubcategory + "' 吗？", "确认删除",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        deleteSubcategoryFromDatabase(selectedSubcategory);
                    }
                } else {
                    JOptionPane.showMessageDialog(DeleteSubcategory.this, "请选择要删除的小类科目");
                }
            }
        });

        panel.add(subcategoryLabel);
        panel.add(subcategoryComboBox);
        panel.add(deleteButton);

        loadSubcategories();

        add(panel);
        setVisible(true);
    }

    private void loadSubcategories() {
        subcategoryComboBox.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT name FROM subcategory";
            PreparedStatement stmt = conn.prepareStatement(sql);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                String subcategoryName = rs.getString("name");
                subcategoryComboBox.addItem(subcategoryName);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "无法加载小类科目列表: " + ex.getMessage());
        }
    }

    private void deleteSubcategoryFromDatabase(String subcategoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM subcategory WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, subcategoryName);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "小类科目删除成功！");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "删除小类科目失败");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除小类科目失败: " + ex.getMessage());
        }
    }

}
