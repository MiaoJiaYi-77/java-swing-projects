package com.categoryManagement;

import com.center.DatabaseConnection;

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

public class FindCategory extends JFrame {

    private JTable categoryTable;
    private JTable subcategoryTable;
    private DefaultTableModel categoryModel;
    private DefaultTableModel subcategoryModel;

    public FindCategory() {

        setTitle("查询科目");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 大类科目表格
        categoryModel = new DefaultTableModel();
        categoryTable = new JTable(categoryModel);
        categoryModel.addColumn("ID");
        categoryModel.addColumn("大类科目");

        // 小类科目表格
        subcategoryModel = new DefaultTableModel();
        subcategoryTable = new JTable(subcategoryModel);
        subcategoryModel.addColumn("ID");
        subcategoryModel.addColumn("大类ID");
        subcategoryModel.addColumn("小类科目");

        // 加载数据
        loadCategories();
        loadSubcategories();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(categoryTable), new JScrollPane(subcategoryTable));
        splitPane.setDividerLocation(300);

        add(splitPane, BorderLayout.CENTER);
    }

    private void loadCategories() {
        categoryModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM category";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                categoryModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadSubcategories() {
        subcategoryModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM subcategory";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getInt("category_id"));
                row.add(rs.getString("name"));
                subcategoryModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
