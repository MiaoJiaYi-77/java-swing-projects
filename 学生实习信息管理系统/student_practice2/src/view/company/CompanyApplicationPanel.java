package view.company;

import dao.ApplicationDao;
import dao.impl.ApplicationDaoImpl;
import entity.Application;
import entity.Company;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 企业应聘管理面板
 */
public class CompanyApplicationPanel extends JPanel {
    private Company company;
    private ApplicationDao applicationDao = new ApplicationDaoImpl();
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public CompanyApplicationPanel(Company company) {
        this.company = company;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("应聘管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        String[] columnNames = {"ID", "学生姓名", "应聘岗位", "申请时间", "状态", "企业评分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };
        
        // 创建表格并设置属性
        applicationTable = new JTable(tableModel);
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applicationTable.getTableHeader().setReorderingAllowed(false);
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        add(tablePanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 查看详情按钮
        JButton viewButton = new JButton("查看详情");
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = applicationTable.getSelectedRow();
                if (selectedRow != -1) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    Application application = applicationDao.findById(applicationId);
                    if (application != null) {
                        showApplicationDetailDialog(application);
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyApplicationPanel.this, 
                        "请选择要查看的申请", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(viewButton);
        
        // 处理申请按钮
        JButton processButton = new JButton("处理申请");
        processButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = applicationTable.getSelectedRow();
                if (selectedRow != -1) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    Application application = applicationDao.findById(applicationId);
                    if (application != null) {
                        if (application.getStatus() == 0) { // 待处理状态
                            showProcessDialog(application);
                        } else {
                            JOptionPane.showMessageDialog(CompanyApplicationPanel.this, 
                                "该申请已处理", "提示", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyApplicationPanel.this, 
                        "请选择要处理的申请", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(processButton);
        
        // 评分按钮
        JButton scoreButton = new JButton("评分");
        scoreButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = applicationTable.getSelectedRow();
                if (selectedRow != -1) {
                    int applicationId = (int) tableModel.getValueAt(selectedRow, 0);
                    Application application = applicationDao.findById(applicationId);
                    if (application != null) {
                        if (application.getStatus() == 1) { // 已通过状态
                            showScoreDialog(application);
                        } else {
                            JOptionPane.showMessageDialog(CompanyApplicationPanel.this, 
                                "只能对已通过的申请进行评分", "提示", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(CompanyApplicationPanel.this, 
                        "请选择要评分的申请", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        buttonPanel.add(scoreButton);
        
        // 刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadApplicationData();
            }
        });
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 加载应聘数据
        loadApplicationData();
    }
    
    /**
     * 加载应聘数据
     */
    private void loadApplicationData() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取应聘列表
        List<Application> applications = applicationDao.findByCompanyId(company.getId());
        
        // 添加数据到表格
        for (Application application : applications) {
            Object[] rowData = {
                application.getId(),
                application.getStudentName(),
                application.getJobTitle(),
                dateFormat.format(application.getApplyDate()),
                getStatusText(application.getStatus()),
                application.getScore() != null ? application.getScore() : "未评分"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(int status) {
        switch (status) {
            case 0: return "待处理";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "未知";
        }
    }
    
    /**
     * 显示申请详情对话框
     */
    private void showApplicationDetailDialog(Application application) {
        JDialog dialog = new JDialog();
        dialog.setTitle("申请详情");
        dialog.setModal(true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 学生姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("学生姓名:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getStudentName()), gbc);
        
        // 应聘岗位
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("应聘岗位:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getJobTitle()), gbc);
        
        // 申请时间
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("申请时间:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(dateFormat.format(application.getApplyDate())), gbc);
        
        // 状态
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("状态:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(getStatusText(application.getStatus())), gbc);
        
        // 反馈
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("反馈:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getFeedback() != null ? application.getFeedback() : "无"), gbc);
        
        // 评分
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("评分:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getScore() != null ? application.getScore().toString() : "未评分"), gbc);
        
        // 评语
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("评语:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getComment() != null ? application.getComment() : "无"), gbc);
        
        // 评分时间
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("评分时间:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getScoreTime() != null ? dateFormat.format(application.getScoreTime()) : "未评分"), gbc);
        
        // 关闭按钮
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(closeButton, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    /**
     * 显示处理申请对话框
     */
    private void showProcessDialog(Application application) {
        JDialog dialog = new JDialog();
        dialog.setTitle("处理申请");
        dialog.setModal(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学生姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("学生姓名:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getStudentName()), gbc);
        
        // 应聘岗位
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("应聘岗位:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getJobTitle()), gbc);
        
        // 处理结果
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("处理结果:"), gbc);
        
        gbc.gridx = 1;
        JComboBox<String> resultComboBox = new JComboBox<>(new String[]{"通过", "拒绝"});
        panel.add(resultComboBox, gbc);
        
        // 反馈
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("反馈:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea feedbackArea = new JTextArea(5, 20);
        feedbackArea.setLineWrap(true);
        panel.add(new JScrollPane(feedbackArea), gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 确定按钮
        JButton confirmButton = new JButton("确定");
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int status = resultComboBox.getSelectedIndex() == 0 ? 1 : 2; // 1-通过，2-拒绝
                String feedback = feedbackArea.getText().trim();
                
                int result = applicationDao.updateStatus(application.getId(), status, feedback);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "处理成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadApplicationData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "处理失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(confirmButton);
        
        // 取消按钮
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        // 添加按钮面板
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    /**
     * 显示评分对话框
     */
    private void showScoreDialog(Application application) {
        JDialog dialog = new JDialog();
        dialog.setTitle("评分");
        dialog.setModal(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 学生姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("学生姓名:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getStudentName()), gbc);
        
        // 应聘岗位
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("应聘岗位:"), gbc);
        
        gbc.gridx = 1;
        panel.add(new JLabel(application.getJobTitle()), gbc);
        
        // 评分
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("评分(0-100):"), gbc);
        
        gbc.gridx = 1;
        SpinnerNumberModel scoreModel = new SpinnerNumberModel(
            application.getScore() != null ? application.getScore() : 80, 
            0, 100, 1);
        JSpinner scoreSpinner = new JSpinner(scoreModel);
        panel.add(scoreSpinner, gbc);
        
        // 评语
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("评语:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea commentArea = new JTextArea(
            application.getComment() != null ? application.getComment() : "", 
            5, 20);
        commentArea.setLineWrap(true);
        panel.add(new JScrollPane(commentArea), gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 确定按钮
        JButton confirmButton = new JButton("确定");
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                double score = (double) scoreSpinner.getValue();
                String comment = commentArea.getText().trim();
                
                int result = applicationDao.updateScore(application.getId(), score, comment);
                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "评分成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadApplicationData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "评分失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPanel.add(confirmButton);
        
        // 取消按钮
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        buttonPanel.add(cancelButton);
        
        // 添加按钮面板
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
} 