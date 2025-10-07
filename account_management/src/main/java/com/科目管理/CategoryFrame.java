package com.科目管理;

import com.example.Database;
import com.example.MainFrame;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class CategoryFrame extends JFrame {
    private JTable categoryTable;
    private JTable subcategoryTable;
    private DefaultTableModel categoryModel;
    private DefaultTableModel subcategoryModel;

    public CategoryFrame() {
        setTitle("科目管理");
        setSize(1000, 600);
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

        // 面板
        JPanel panel = new JPanel();
        JButton reButton=new JButton("刷新");
        JButton addCategoryButton = new JButton("添加大类");
        JButton editCategoryButton = new JButton("修改大类");
        JButton deleteCategoryButton = new JButton("删除大类");
        JButton addSubcategoryButton = new JButton("添加小类");
        JButton editSubcategoryButton = new JButton("修改小类");
        JButton deleteSubcategoryButton = new JButton("删除小类");
        JButton importButton = new JButton("导入科目");
        JButton exportButton = new JButton("导出科目");
        JButton returnButton = new JButton("返回主页面");
        reButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new CategoryFrame().setVisible(true);
            }
        });
        addCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddCategoryFrame().setVisible(true);
            }
        });

        editCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = categoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int categoryId = (int) categoryModel.getValueAt(selectedRow, 0);
                    new EditCategoryFrame(categoryId).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的大类科目");
                }
            }
        });

        deleteCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = categoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int categoryId = (int) categoryModel.getValueAt(selectedRow, 0);
                    deleteCategory(categoryId);
                    loadCategories();
                    loadSubcategories();
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的大类科目");
                }
            }
        });

        addSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddSubcategoryFrame().setVisible(true);
            }
        });

        editSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = subcategoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int subcategoryId = (int) subcategoryModel.getValueAt(selectedRow, 0);
                    new EditSubcategoryFrame(subcategoryId).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的小类科目");
                }
            }
        });

        deleteSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = subcategoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int subcategoryId = (int) subcategoryModel.getValueAt(selectedRow, 0);
                    deleteSubcategory(subcategoryId);
                    loadSubcategories();
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的小类科目");
                }
            }
        });

        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportCategoriesFrame().importCategories();
                loadCategories();
                loadSubcategories();
            }
        });

        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportCategoriesFrame().exportCategories();
            }
        });
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭当前窗口
                dispose();
                // 打开主页面
                new MainFrame().setVisible(true);
            }
        });

        panel.add(reButton);
        panel.add(addCategoryButton);
        panel.add(editCategoryButton);
        panel.add(deleteCategoryButton);
        panel.add(addSubcategoryButton);
        panel.add(editSubcategoryButton);
        panel.add(deleteSubcategoryButton);
        panel.add(importButton);
        panel.add(exportButton);
        panel.add(returnButton);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(categoryTable), new JScrollPane(subcategoryTable));
        splitPane.setDividerLocation(300);

        add(splitPane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        categoryModel.setRowCount(0);
        try (Connection conn = Database.getConnection()) {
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
        try (Connection conn = Database.getConnection()) {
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

    private void deleteCategory(int categoryId) {
        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM category WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "大类科目删除成功！");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除大类科目失败: " + ex.getMessage());
        }
    }

    private void deleteSubcategory(int subcategoryId) {
        try (Connection conn = Database.getConnection()) {
            String sql = "DELETE FROM subcategory WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subcategoryId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "小类科目删除成功！");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除小类科目失败: " + ex.getMessage());
        }
    }
}

