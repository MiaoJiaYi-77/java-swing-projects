package view.company;

import dao.JobDao;
import dao.impl.JobDaoImpl;
import entity.Company;
import entity.Job;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 企业岗位管理面板
 */
public class CompanyJobPanel extends JPanel {
    private Company company;
    private JobDao jobDao = new JobDaoImpl();
    private JTable jobTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public CompanyJobPanel(Company company) {
        this.company = company;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("岗位管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        String[] columnNames = {"ID", "岗位名称", "工作地点", "薪资", "发布时间", "截止日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };
        
        // 创建表格并设置属性
        jobTable = new JTable(tableModel);
        jobTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jobTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(jobTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        add(tablePanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 添加岗位按钮
        JButton addButton = new JButton("添加岗位");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showJobDialog(null);
            }
        });
        buttonPanel.add(addButton);
        
        // 编辑岗位按钮
        JButton editButton = new JButton("编辑岗位");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = jobTable.getSelectedRow();
                if (selectedRow != -1) {
                    int jobId = (int) tableModel.getValueAt(selectedRow, 0);
                    Job job = jobDao.findById(jobId);
                    if (job != null) {
                        showJobDialog(job);
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                        "请选择要编辑的岗位", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(editButton);
        
        // 删除岗位按钮
        JButton deleteButton = new JButton("删除岗位");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = jobTable.getSelectedRow();
                if (selectedRow != -1) {
                    int jobId = (int) tableModel.getValueAt(selectedRow, 0);
                    int option = JOptionPane.showConfirmDialog(CompanyJobPanel.this, 
                        "确定要删除该岗位吗？", "确认删除", JOptionPane.YES_NO_OPTION);
                    if (option == JOptionPane.YES_OPTION) {
                        int result = jobDao.deleteById(jobId);
                        if (result > 0) {
                            JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                                "删除成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                            loadJobData();
                        } else {
                            JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                                "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                        "请选择要删除的岗位", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(deleteButton);
        
        // 更改状态按钮
        JButton statusButton = new JButton("更改状态");
        statusButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = jobTable.getSelectedRow();
                if (selectedRow != -1) {
                    int jobId = (int) tableModel.getValueAt(selectedRow, 0);
                    Job job = jobDao.findById(jobId);
                    if (job != null) {
                        int newStatus = job.getStatus() == 0 ? 1 : 0;
                        int result = jobDao.updateStatus(jobId, newStatus);
                        if (result > 0) {
                            JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                                "状态已更新", "提示", JOptionPane.INFORMATION_MESSAGE);
                            loadJobData();
                        } else {
                            JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                                "更新失败", "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyJobPanel.this, 
                        "请选择要更改状态的岗位", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(statusButton);
        
        // 刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadJobData();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载岗位数据
        loadJobData();
    }
    
    /**
     * 加载岗位数据
     */
    private void loadJobData() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取岗位列表
        List<Job> jobs = jobDao.findByCompanyId(company.getId());
        
        // 添加数据到表格
        for (Job job : jobs) {
            Object[] rowData = {
                job.getId(),
                job.getTitle(),
                job.getLocation(),
                job.getSalary(),
                dateFormat.format(job.getPublishDate()),
                job.getDeadline() != null ? dateFormat.format(job.getDeadline()) : "无",
                job.getStatus() == 0 ? "招聘中" : "已结束"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 显示岗位对话框
     */
    private void showJobDialog(Job job) {
        // 创建对话框
        JDialog dialog = new JDialog();
        dialog.setTitle(job == null ? "添加岗位" : "编辑岗位");
        dialog.setModal(true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 岗位名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("岗位名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1;
        JTextField titleField = new JTextField(job != null ? job.getTitle() : "", 20);
        formPanel.add(titleField, gbc);
        
        // 工作地点
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("工作地点:"), gbc);
        
        gbc.gridx = 1;
        JTextField locationField = new JTextField(job != null ? job.getLocation() : "", 20);
        formPanel.add(locationField, gbc);
        
        // 薪资
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("薪资:"), gbc);
        
        gbc.gridx = 1;
        JTextField salaryField = new JTextField(job != null ? job.getSalary() : "", 20);
        formPanel.add(salaryField, gbc);
        
        // 截止日期
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("截止日期:"), gbc);
        
        gbc.gridx = 1;
        JTextField deadlineField = new JTextField(
            job != null && job.getDeadline() != null ? 
            dateFormat.format(job.getDeadline()) : "", 20);
        formPanel.add(deadlineField, gbc);
        formPanel.add(new JLabel("(格式: yyyy-MM-dd)"), gbc);
        
        // 岗位描述
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("岗位描述:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea descriptionArea = new JTextArea(job != null ? job.getDescription() : "", 5, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 岗位要求
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("岗位要求:"), gbc);
        
        gbc.gridx = 1;
        JTextArea requirementsArea = new JTextArea(job != null ? job.getRequirements() : "", 5, 20);
        requirementsArea.setLineWrap(true);
        formPanel.add(new JScrollPane(requirementsArea), gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("保存");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 验证表单
                if (titleField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入岗位名称", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 创建或更新岗位对象
                Job jobToSave = job != null ? job : new Job();
                jobToSave.setCompanyId(company.getId());
                jobToSave.setTitle(titleField.getText().trim());
                jobToSave.setLocation(locationField.getText().trim());
                jobToSave.setSalary(salaryField.getText().trim());
                jobToSave.setDescription(descriptionArea.getText().trim());
                jobToSave.setRequirements(requirementsArea.getText().trim());
                
                // 设置截止日期
                try {
                    if (!deadlineField.getText().trim().isEmpty()) {
                        jobToSave.setDeadline(dateFormat.parse(deadlineField.getText().trim()));
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "日期格式错误，请使用yyyy-MM-dd格式", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 如果是新岗位，设置创建时间和状态
                if (job == null) {
                    jobToSave.setPublishDate(new Date());
                    jobToSave.setStatus(0); // 招聘中
                }
                
                // 保存岗位
                int result;
                if (job == null) {
                    result = jobDao.add(jobToSave);
                } else {
                    result = jobDao.update(jobToSave);
                }
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadJobData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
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
} 