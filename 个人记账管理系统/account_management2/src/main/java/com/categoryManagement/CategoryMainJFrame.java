package com.categoryManagement;

import com.accountManagement.ImportAccount;
import com.center.MainJFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CategoryMainJFrame extends JFrame {
    public static void main(String[] args) {
        new CategoryMainJFrame().setVisible(true);
    }

    public CategoryMainJFrame() {
        setTitle("科目管理");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);  // 使用绝对布局

        // 创建面板
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBounds(0, 0, 1000, 600);

        // 创建按钮并设置坐标
        JButton addCategoryButton = new JButton("添加大类");
        addCategoryButton.setBounds(200, 50, 200, 30);

        JButton editCategoryButton = new JButton("修改大类");
        editCategoryButton.setBounds(200, 90, 200, 30);

        JButton deleteCategoryButton = new JButton("删除大类");
        deleteCategoryButton.setBounds(200, 130, 200, 30);

        JButton addSubcategoryButton = new JButton("添加小类");
        addSubcategoryButton.setBounds(200, 170, 200, 30);

        JButton editSubcategoryButton = new JButton("修改小类");
        editSubcategoryButton.setBounds(200, 210, 200, 30);

        JButton deleteSubcategoryButton = new JButton("删除小类");
        deleteSubcategoryButton.setBounds(200, 250, 200, 30);

        JButton importButton = new JButton("导入科目");
        importButton.setBounds(200, 290, 200, 30);

        JButton exportButton = new JButton("导出科目");
        exportButton.setBounds(200, 330, 200, 30);

        JButton returnButton = new JButton("返回主页面");
        returnButton.setBounds(200, 370, 200, 30);

        JButton findButton = new JButton("查询科目");
        findButton.setBounds(200, 410, 200, 30);

        // 添加按钮到面板
        mainPanel.add(addCategoryButton);
        mainPanel.add(editCategoryButton);
        mainPanel.add(deleteCategoryButton);
        mainPanel.add(addSubcategoryButton);
        mainPanel.add(editSubcategoryButton);
        mainPanel.add(deleteSubcategoryButton);
        mainPanel.add(importButton);
        mainPanel.add(exportButton);
        mainPanel.add(returnButton);
        mainPanel.add(findButton);

        // 添加面板到窗口
        add(mainPanel);

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new MainJFrame().setVisible(true);
            }
        });
        addCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddCategory().setVisible(true);
            }
        });
        editCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateCategory().setVisible(true);
            }
        });
        deleteCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteCategory().setVisible(true);
            }
        });
        addSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddSubcategory().setVisible(true);
            }
        });
        editSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UpdateSubcategory().setVisible(true);
            }
        });
        deleteSubcategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DeleteSubcategory().setVisible(true);
            }
        });
        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FindCategory().setVisible(true);
            }
        });
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ExportCategory().setVisible(true);
            }
        });
        importButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ImportCategory().setVisible(true);
            }
        });
    }
}
