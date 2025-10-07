package view.admin;

import utils.DBUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

/**
 * 管理员系统配置管理面板
 */
public class SystemConfigPanel extends JPanel {
    private JTable configTable;
    private DefaultTableModel tableModel;
    private Properties systemConfig;
    
    public SystemConfigPanel() {
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("系统配置管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建配置面板
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 系统参数配置面板
        JPanel systemConfigPanel = createSystemConfigPanel();
        tabbedPane.addTab("系统参数配置", systemConfigPanel);
        
        // 数据库管理面板
        JPanel databasePanel = createDatabasePanel();
        tabbedPane.addTab("数据库管理", databasePanel);
        
        // 系统日志面板
        JPanel systemLogPanel = createSystemLogPanel();
        tabbedPane.addTab("系统日志", systemLogPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    /**
     * 创建系统参数配置面板
     */
    private JPanel createSystemConfigPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        String[] columnNames = {"参数名", "参数值", "描述"};
        tableModel = new DefaultTableModel(columnNames, 0);
        
        // 创建表格
        configTable = new JTable(tableModel);
        configTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(configTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(tablePanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加参数按钮
        JButton addButton = new JButton("添加参数");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showConfigDialog(null, -1);
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑参数按钮
        JButton editButton = new JButton("编辑参数");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = configTable.getSelectedRow();
                if (selectedRow != -1) {
                    String paramName = (String) tableModel.getValueAt(selectedRow, 0);
                    String paramValue = (String) tableModel.getValueAt(selectedRow, 1);
                    showConfigDialog(paramName, selectedRow);
                } else {
                    JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                        "请选择要编辑的参数", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(editButton);
        
        // 删除参数按钮
        JButton deleteButton = new JButton("删除参数");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = configTable.getSelectedRow();
                if (selectedRow != -1) {
                    String paramName = (String) tableModel.getValueAt(selectedRow, 0);
                    int option = JOptionPane.showConfirmDialog(SystemConfigPanel.this, 
                        "确定要删除该参数吗？", "确认删除", JOptionPane.YES_NO_OPTION);
                    if (option == JOptionPane.YES_OPTION) {
                        systemConfig.remove(paramName);
                        tableModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                            "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                        "请选择要删除的参数", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(deleteButton);
        
        // 保存配置按钮
        JButton saveButton = new JButton("保存配置");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                    "配置保存功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载系统参数
        loadSystemConfig();
        
        return panel;
    }
    
    /**
     * 创建数据库管理面板
     */
    private JPanel createDatabasePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        infoPanel.add(new JLabel("数据库类型: MySQL"));
        infoPanel.add(new JLabel("数据库名称: student_practice"));
        infoPanel.add(new JLabel("数据库版本: 5.7"));
        infoPanel.add(new JLabel("连接状态: 已连接"));
        
        panel.add(infoPanel, BorderLayout.NORTH);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 备份数据库按钮
        JButton backupButton = new JButton("备份数据库");
        backupButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backupDatabase();
            }
        });
        buttonPanel.add(backupButton);
        
        // 恢复数据库按钮
        JButton restoreButton = new JButton("恢复数据库");
        restoreButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                    "数据库恢复功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(restoreButton);
        
        // 重建数据库按钮
        JButton rebuildButton = new JButton("重建数据库");
        rebuildButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showConfirmDialog(SystemConfigPanel.this, 
                    "重建数据库将清空所有数据，确定要继续吗？", "警告", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    rebuildDatabase();
                }
            }
        });
        buttonPanel.add(rebuildButton);
        
        // 测试连接按钮
        JButton testButton = new JButton("测试连接");
        testButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                testDatabaseConnection();
            }
        });
        buttonPanel.add(testButton);
        
        panel.add(buttonPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * 创建系统日志面板
     */
    private JPanel createSystemLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建日志文本区域
        JTextArea logTextArea = new JTextArea();
        logTextArea.setEditable(false);
        logTextArea.setText("系统日志功能待实现...");
        
        // 添加文本区域到滚动面板
        JScrollPane scrollPane = new JScrollPane(logTextArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 刷新日志按钮
        JButton refreshButton = new JButton("刷新日志");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logTextArea.setText("系统日志刷新功能待实现...");
            }
        });
        buttonPanel.add(refreshButton);
        
        // 清空日志按钮
        JButton clearButton = new JButton("清空日志");
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logTextArea.setText("");
            }
        });
        buttonPanel.add(clearButton);
        
        // 导出日志按钮
        JButton exportButton = new JButton("导出日志");
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(SystemConfigPanel.this, 
                    "日志导出功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(exportButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * 加载系统参数
     */
    private void loadSystemConfig() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 创建系统参数
        systemConfig = new Properties();
        
        // 添加默认参数
        systemConfig.setProperty("system.name", "学生实习信息管理系统");
        systemConfig.setProperty("system.version", "1.0");
        systemConfig.setProperty("system.admin", "admin");
        systemConfig.setProperty("system.theme", "默认主题");
        systemConfig.setProperty("system.language", "中文");
        systemConfig.setProperty("system.pageSize", "10");
        
        // 添加数据到表格
        for (Object key : systemConfig.keySet()) {
            String paramName = (String) key;
            String paramValue = systemConfig.getProperty(paramName);
            String description = getParamDescription(paramName);
            
            tableModel.addRow(new Object[]{paramName, paramValue, description});
        }
    }
    
    /**
     * 获取参数描述
     */
    private String getParamDescription(String paramName) {
        switch (paramName) {
            case "system.name": return "系统名称";
            case "system.version": return "系统版本";
            case "system.admin": return "管理员账号";
            case "system.theme": return "系统主题";
            case "system.language": return "系统语言";
            case "system.pageSize": return "分页大小";
            default: return "";
        }
    }
    
    /**
     * 显示参数配置对话框
     */
    private void showConfigDialog(String paramName, int rowIndex) {
        // 创建对话框
        JDialog dialog = new JDialog();
        dialog.setTitle(paramName == null ? "添加参数" : "编辑参数");
        dialog.setModal(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 参数名
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("参数名:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1;
        JTextField nameField = new JTextField(paramName != null ? paramName : "", 20);
        nameField.setEditable(paramName == null); // 只有添加时才能编辑参数名
        formPanel.add(nameField, gbc);
        
        // 参数值
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("参数值:"), gbc);
        
        gbc.gridx = 1;
        JTextField valueField = new JTextField(
            paramName != null ? systemConfig.getProperty(paramName) : "", 20);
        formPanel.add(valueField, gbc);
        
        // 描述
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("描述:"), gbc);
        
        gbc.gridx = 1;
        JTextField descriptionField = new JTextField(
            paramName != null ? getParamDescription(paramName) : "", 20);
        formPanel.add(descriptionField, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 验证表单
                String name = nameField.getText().trim();
                String value = valueField.getText().trim();
                String description = descriptionField.getText().trim();
                
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入参数名", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (value.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入参数值", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 保存参数
                systemConfig.setProperty(name, value);
                
                // 更新表格
                if (rowIndex == -1) { // 添加
                    tableModel.addRow(new Object[]{name, value, description});
                } else { // 编辑
                    tableModel.setValueAt(value, rowIndex, 1);
                    tableModel.setValueAt(description, rowIndex, 2);
                }
                
                dialog.dispose();
            }
        });
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        // 添加面板到对话框
        dialog.setLayout(new BorderLayout());
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.setVisible(true);
    }
    
    /**
     * 备份数据库
     */
    private void backupDatabase() {
        try {
            // 创建备份文件夹
            File backupDir = new File("backup");
            if (!backupDir.exists()) {
                backupDir.mkdir();
            }
            
            // 生成备份文件名
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String backupFileName = "backup/db_backup_" + dateFormat.format(new Date()) + ".sql";
            
            // 创建备份文件
            File backupFile = new File(backupFileName);
            FileWriter writer = new FileWriter(backupFile);
            
            // 连接数据库
            Connection conn = DBUtil.getConnection();
            Statement stmt = conn.createStatement();
            
            // 获取所有表名
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            while (rs.next()) {
                String tableName = rs.getString(1);
                
                // 写入表结构
                writer.write("-- Table structure for " + tableName + "\n");
                writer.write("DROP TABLE IF EXISTS `" + tableName + "`;\n");
                
                ResultSet tableRs = stmt.executeQuery("SHOW CREATE TABLE " + tableName);
                if (tableRs.next()) {
                    String createTable = tableRs.getString(2);
                    writer.write(createTable + ";\n\n");
                }
                tableRs.close();
                
                // 写入表数据
                writer.write("-- Data for table " + tableName + "\n");
                ResultSet dataRs = stmt.executeQuery("SELECT * FROM " + tableName);
                while (dataRs.next()) {
                    writer.write("INSERT INTO `" + tableName + "` VALUES (");
                    for (int i = 1; i <= dataRs.getMetaData().getColumnCount(); i++) {
                        Object value = dataRs.getObject(i);
                        if (value == null) {
                            writer.write("NULL");
                        } else if (value instanceof String) {
                            writer.write("'" + ((String) value).replace("'", "\\'") + "'");
                        } else {
                            writer.write(value.toString());
                        }
                        
                        if (i < dataRs.getMetaData().getColumnCount()) {
                            writer.write(", ");
                        }
                    }
                    writer.write(");\n");
                }
                dataRs.close();
                
                writer.write("\n");
            }
            
            // 关闭连接和写入器
            rs.close();
            stmt.close();
            conn.close();
            writer.close();
            
            JOptionPane.showMessageDialog(this, 
                "数据库备份成功，文件保存在：" + backupFile.getAbsolutePath(), 
                "备份成功", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "数据库备份失败: " + e.getMessage(), 
                "备份失败", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * 重建数据库
     */
    private void rebuildDatabase() {
        try {
            // 连接数据库
            Connection conn = DBUtil.getConnection();
            Statement stmt = conn.createStatement();
            
            // 获取所有表名
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            while (rs.next()) {
                String tableName = rs.getString(1);
                
                // 删除表
                stmt.executeUpdate("DROP TABLE IF EXISTS `" + tableName + "`");
            }
            
            // 关闭连接
            rs.close();
            stmt.close();
            conn.close();
            
            // 执行初始化脚本
            // 这里假设有一个初始化脚本文件，实际应用中需要实现执行脚本的功能
            JOptionPane.showMessageDialog(this, 
                "数据库已重建，请重新执行初始化脚本", 
                "重建成功", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "数据库重建失败: " + e.getMessage(), 
                "重建失败", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * 测试数据库连接
     */
    private void testDatabaseConnection() {
        try {
            // 连接数据库
            Connection conn = DBUtil.getConnection();
            
            // 测试连接
            if (conn != null && !conn.isClosed()) {
                JOptionPane.showMessageDialog(this, 
                    "数据库连接成功", 
                    "连接测试", JOptionPane.INFORMATION_MESSAGE);
                conn.close();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "数据库连接失败", 
                    "连接测试", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "数据库连接失败: " + e.getMessage(), 
                "连接测试", JOptionPane.ERROR_MESSAGE);
        }
    }
} 