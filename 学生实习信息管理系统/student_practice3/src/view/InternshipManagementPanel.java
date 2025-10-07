package view;

import entity.Internship;
import utils.InternshipManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class InternshipManagementPanel extends JPanel {
    private JTable internshipTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> statusFilter;
    
    public InternshipManagementPanel() {
        initComponents();
        loadInternships();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建工具栏
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton = new JButton("添加职位");
        editButton = new JButton("编辑");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");
        searchField = new JTextField(15);
        searchButton = new JButton("搜索");
        statusFilter = new JComboBox<>(new String[]{"全部", "开放", "关闭"});
        
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);
        toolBar.add(new JLabel("搜索:"));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        toolBar.add(new JLabel("状态:"));
        toolBar.add(statusFilter);
        
        // 创建表格
        String[] columnNames = {"ID", "企业", "职位名称", "招聘规模", "发布日期", "截止日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        internshipTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(internshipTable);
        
        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 添加职位按钮
        addButton.addActionListener(e -> showInternshipDialog(null));
        
        // 编辑按钮
        editButton.addActionListener(e -> {
            int row = internshipTable.getSelectedRow();
            if (row >= 0) {
                int internshipId = (int) internshipTable.getValueAt(row, 0);
                Internship internship = InternshipManager.getInternshipById(internshipId);
                if (internship != null) {
                    showInternshipDialog(internship);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！");
            }
        });
        
        // 删除按钮
        deleteButton.addActionListener(e -> {
            int row = internshipTable.getSelectedRow();
            if (row >= 0) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确定要删除该职位吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    int internshipId = (int) internshipTable.getValueAt(row, 0);
                    if (InternshipManager.deleteInternship(internshipId)) {
                        JOptionPane.showMessageDialog(this, "删除成功！");
                        loadInternships();
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！");
            }
        });
        
        // 刷新按钮
        refreshButton.addActionListener(e -> loadInternships());
        
        // 搜索按钮
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Internship> internships = InternshipManager.searchInternships(keyword);
                updateTable(internships);
            } else {
                loadInternships();
            }
        });
        
        // 状态过滤
        statusFilter.addActionListener(e -> {
            String status = (String) statusFilter.getSelectedItem();
            if ("全部".equals(status)) {
                loadInternships();
            } else {
                List<Internship> internships = InternshipManager.getInternshipsByStatus(status);
                updateTable(internships);
            }
        });
    }
    
    private void loadInternships() {
        List<Internship> internships = InternshipManager.getAllInternships();
        updateTable(internships);
    }
    
    private void updateTable(List<Internship> internships) {
        tableModel.setRowCount(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Internship internship : internships) {
            Object[] rowData = {
                internship.getId(),
                internship.getCompanyName(),
                internship.getPosition(),
                internship.getQuota(),
                dateFormat.format(internship.getPostDate()),
                internship.getDeadline() != null ? dateFormat.format(internship.getDeadline()) : "",
                internship.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showInternshipDialog(Internship internship) {
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                   internship == null ? "添加职位" : "编辑职位",
                                   true);
        dialog.setSize(500, 600);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加表单字段
        JComboBox<String> companyCombo = new JComboBox<>(InternshipManager.getAllCompanyNames());
        JTextField positionField = new JTextField(20);
        JTextArea requirementsArea = new JTextArea(5, 20);
        requirementsArea.setLineWrap(true);
        JTextField quotaField = new JTextField(20);
        JTextField deadlineField = new JTextField(20);
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"开放", "关闭"});
        
        if (internship != null) {
            companyCombo.setSelectedItem(internship.getCompanyName());
            positionField.setText(internship.getPosition());
            requirementsArea.setText(internship.getRequirements());
            quotaField.setText(String.valueOf(internship.getQuota()));
            if (internship.getDeadline() != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                deadlineField.setText(dateFormat.format(internship.getDeadline()));
            }
            statusCombo.setSelectedItem(internship.getStatus());
        }
        
        formPanel.add(new JLabel("企业:"));
        formPanel.add(companyCombo);
        formPanel.add(new JLabel("职位名称:"));
        formPanel.add(positionField);
        formPanel.add(new JLabel("招聘要求:"));
        formPanel.add(new JScrollPane(requirementsArea));
        formPanel.add(new JLabel("招聘规模:"));
        formPanel.add(quotaField);
        formPanel.add(new JLabel("截止日期:"));
        formPanel.add(deadlineField);
        formPanel.add(new JLabel("状态:"));
        formPanel.add(statusCombo);
        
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
            String position = positionField.getText().trim();
            if (position.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入职位名称！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int quota = Integer.parseInt(quotaField.getText().trim());
                if (quota <= 0) {
                    throw new NumberFormatException();
                }
                
                // 解析日期
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date deadline = null;
                String deadlineStr = deadlineField.getText().trim();
                if (!deadlineStr.isEmpty()) {
                    try {
                        deadline = dateFormat.parse(deadlineStr);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "请输入正确的日期格式（yyyy-MM-dd）！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                // 创建或更新实习职位对象
                Internship newInternship = internship == null ? new Internship() : internship;
                String companyName = (String) companyCombo.getSelectedItem();
                newInternship.setCompanyId(InternshipManager.getCompanyIdByName(companyName));
                newInternship.setPosition(position);
                newInternship.setRequirements(requirementsArea.getText().trim());
                newInternship.setQuota(quota);
                newInternship.setDeadline(deadline);
                newInternship.setStatus((String) statusCombo.getSelectedItem());
                
                boolean success;
                if (internship == null) {
                    newInternship.setPostDate(new Date());
                    success = InternshipManager.addInternship(newInternship);
                } else {
                    success = InternshipManager.updateInternship(newInternship);
                }
                
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "操作成功！");
                    dialog.dispose();
                    loadInternships();
                } else {
                    JOptionPane.showMessageDialog(dialog, "操作失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的招聘规模！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dialog.dispose());
        
        // 显示对话框
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}