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

public class AddSubcategory extends JFrame {
    private JComboBox<String> categoryComboBox;
    private JTextField subcategoryNameField;

    public AddSubcategory() {
        setTitle("添加小类科目");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel categoryLabel = new JLabel("选择大类科目:");
        categoryLabel.setBounds(20, 20, 100, 20);
        add(categoryLabel);

        categoryComboBox = new JComboBox<>();
        categoryComboBox.setBounds(120, 20, 200, 20);
        add(categoryComboBox);

        JLabel subcategoryLabel = new JLabel("小类科目名称:");
        subcategoryLabel.setBounds(20, 50, 100, 20);
        add(subcategoryLabel);

        subcategoryNameField = new JTextField();
        subcategoryNameField.setBounds(120, 50, 200, 20);
        add(subcategoryNameField);

        JButton addButton = new JButton("确认添加");
        addButton.setBounds(120, 80, 100, 30);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String categoryName = (String) categoryComboBox.getSelectedItem();
                String subcategoryName = subcategoryNameField.getText().trim();
                if (categoryName != null && !subcategoryName.isEmpty()) {
                    addSubcategoryToDatabase(categoryName, subcategoryName);
                } else {
                    JOptionPane.showMessageDialog(AddSubcategory.this, "请选择大类科目并输入小类科目名称");
                }
            }
        });
        add(addButton);

        loadCategories();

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

    private void addSubcategoryToDatabase(String categoryName, String subcategoryName) {
        try (Connection conn = DatabaseConnection.getConnection()) {

            String categoryIdQuery = "SELECT id FROM category WHERE name = ?";
            PreparedStatement categoryIdStmt = conn.prepareStatement(categoryIdQuery);
            categoryIdStmt.setString(1, categoryName);
            ResultSet rs = categoryIdStmt.executeQuery();
            if (rs.next()) {
                int categoryId = rs.getInt("id");


                String sql = "INSERT INTO subcategory (category_id, name) VALUES (?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, categoryId);
                stmt.setString(2, subcategoryName);
                int rowsInserted = stmt.executeUpdate();
                if (rowsInserted > 0) {
                    JOptionPane.showMessageDialog(this, "小类科目添加成功！");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "添加小类科目失败");
                }
            } else {
                JOptionPane.showMessageDialog(this, "未找到选定的大类科目");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加小类科目失败: " + ex.getMessage());
        }
    }

}
