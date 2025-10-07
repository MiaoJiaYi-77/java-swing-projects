package com.categoryManagement;

import com.center.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateSubcategory extends JFrame {
    private JComboBox<String> subcategoryComboBox;
    private JTextField newNameField;

    public UpdateSubcategory() {
        setTitle("修改小类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2));
        JLabel subcategoryLabel = new JLabel("选择小类科目:");
        JLabel newNameLabel = new JLabel("新名称:");
        subcategoryComboBox = new JComboBox<>();
        newNameField = new JTextField();
        JButton updateButton = new JButton("确认更新");

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String newSubcategoryName = newNameField.getText().trim();
                String selectedSubcategory = (String) subcategoryComboBox.getSelectedItem();
                if (selectedSubcategory != null && !newSubcategoryName.isEmpty()) {
                    updateSubcategoryInDatabase(selectedSubcategory, newSubcategoryName);
                } else {
                    JOptionPane.showMessageDialog(UpdateSubcategory.this, "请选择小类科目并输入新名称");
                }
            }
        });

        panel.add(subcategoryLabel);
        panel.add(subcategoryComboBox);
        panel.add(newNameLabel);
        panel.add(newNameField);
        panel.add(new JLabel());
        panel.add(updateButton);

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

    private void updateSubcategoryInDatabase(String oldSubcategoryName, String newSubcategoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE subcategory SET name = ? WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newSubcategoryName);
            stmt.setString(2, oldSubcategoryName);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "小类科目更新成功！");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "更新小类科目失败");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新小类科目失败: " + ex.getMessage());
        }
    }

}
