package view;

import entity.Company;
import utils.CompanyManager;
import utils.DBUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;

public class CompanyManagementPanel extends JPanel {
    private JTable companyTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField searchField;
    private JButton searchButton;
    
    public CompanyManagementPanel() {
        initComponents();
        loadCompanies();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton = new JButton("添加企业");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");
        
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);
        toolBar.add(new JLabel("搜索:"));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        
        // 创建表格
        String[] columnNames = {"ID", "企业名称", "地址", "描述"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        companyTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(companyTable);
        
        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 添加企业按钮
        addButton.addActionListener(e -> showCompanyDialog(null));
        
        // 编辑按钮
        editButton.addActionListener(e -> {
            int row = companyTable.getSelectedRow();
            if (row >= 0) {
                int companyId = (int) companyTable.getValueAt(row, 0);
                Company company = CompanyManager.getCompanyById(companyId);
                if (company != null) {
                    showCompanyDialog(company);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个企业！");
            }
        });
        
        // 删除按钮
        deleteButton.addActionListener(e -> {
            int row = companyTable.getSelectedRow();
            if (row >= 0) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确定要删除该企业吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    int companyId = (int) companyTable.getValueAt(row, 0);
                    if (CompanyManager.deleteCompany(companyId)) {
                        JOptionPane.showMessageDialog(this, "删除成功！");
                        loadCompanies();
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个企业！");
            }
        });
        
        // 刷新按钮
        refreshButton.addActionListener(e -> loadCompanies());
        
        // 搜索按钮
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Company> companies = CompanyManager.searchCompanies(keyword);
                updateTable(companies);
            } else {
                loadCompanies();
            }
        });
    }
    
    private void loadCompanies() {
        List<Company> companies = CompanyManager.getAllCompanies();
        updateTable(companies);
    }
    
    private void updateTable(List<Company> companies) {
        tableModel.setRowCount(0);
        for (Company company : companies) {
            Object[] rowData = {
                company.getId(),
                company.getName(),
                company.getAddress(),
                company.getDescription()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showCompanyDialog(Company company) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                   company == null ? "添加企业" : "编辑企业",
                                   true);
        dialog.setSize(400, 500);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加表单字段
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField nameField = new JTextField(20);
        JTextField addressField = new JTextField(20);
        JTextArea descriptionArea = new JTextArea(3, 20);
        
        if (company != null) {
            nameField.setText(company.getName());
            addressField.setText(company.getAddress());
            descriptionArea.setText(company.getDescription());
        }
        
        if (company == null) {
            formPanel.add(new JLabel("用户名:"));
            formPanel.add(usernameField);
            formPanel.add(new JLabel("密码:"));
            formPanel.add(passwordField);
        }
        
        formPanel.add(new JLabel("企业名称:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("地址:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("描述:"));
        formPanel.add(new JScrollPane(descriptionArea));
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        
        // 添加到对话框
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 提交按钮事件
        submitButton.addActionListener(e -> {
            // 验证输入
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入企业名称！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 创建或更新企业对象
            Company newCompany = company == null ? new Company() : company;
            newCompany.setName(name);
            newCompany.setAddress(addressField.getText().trim());
            newCompany.setDescription(descriptionArea.getText().trim());
            
            boolean success;
            if (company == null) {
                // 先创建用户账号
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入用户名和密码！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                try (Connection conn = DBUtil.getConnection()) {
                    // 检查用户名是否已存在
                    String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
                    PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                    checkStmt.setString(1, username);
                    ResultSet rs = checkStmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(dialog, "用户名已存在！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // 创建用户账号
                    String userSql = "INSERT INTO users (username, password, role) VALUES (?, ?, 3)";
                    PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
                    userStmt.setString(1, username);
                    userStmt.setString(2, password);
                    userStmt.executeUpdate();
                    
                    // 获取新创建的用户ID
                    ResultSet generatedKeys = userStmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        newCompany.setUserId(userId);
                        success = CompanyManager.addCompany(newCompany);
                    } else {
                        success = false;
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    success = false;
                }
            } else {
                success = CompanyManager.updateCompany(newCompany);
            }
            
            if (success) {
                JOptionPane.showMessageDialog(dialog, "操作成功！");
                dialog.dispose();
                loadCompanies();
            } else {
                JOptionPane.showMessageDialog(dialog, "操作失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
} 