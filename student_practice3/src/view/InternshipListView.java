package view;

import entity.Internship;
import utils.InternshipManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class InternshipListView extends JFrame {
    private final Integer studentId;
    private JTable internshipTable;
    private DefaultTableModel tableModel;
    private JButton viewDetailButton;
    private JButton applyButton;
    private JButton refreshButton;
    
    public InternshipListView(Integer studentId) {
        this.studentId = studentId;
        initComponents();
        loadInternships();
    }
    
    private void initComponents() {
        setTitle("实习职位列表");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 创建表格模型
        String[] columnNames = {"ID", "职位名称", "企业名称", "招聘人数", "发布日期", "截止日期"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        
        // 创建表格
        internshipTable = new JTable(tableModel);
        internshipTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(internshipTable);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        viewDetailButton = new JButton("查看详情");
        applyButton = new JButton("申请职位");
        refreshButton = new JButton("刷新列表");
        
        buttonPanel.add(viewDetailButton);
        buttonPanel.add(applyButton);
        buttonPanel.add(refreshButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 查看详情按钮事件
        viewDetailButton.addActionListener(e -> {
            int selectedRow = internshipTable.getSelectedRow();
            if (selectedRow >= 0) {
                int internshipId = (int) tableModel.getValueAt(selectedRow, 0);
                showInternshipDetail(internshipId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 申请职位按钮事件
        applyButton.addActionListener(e -> {
            int selectedRow = internshipTable.getSelectedRow();
            if (selectedRow >= 0) {
                int internshipId = (int) tableModel.getValueAt(selectedRow, 0);
                applyForInternship(internshipId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择一个职位！", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 刷新列表按钮事件
        refreshButton.addActionListener(e -> loadInternships());
    }
    
    private void loadInternships() {
        // 清空表格
        tableModel.setRowCount(0);
        
        // 获取所有开放的实习职位
        List<Internship> internships = InternshipManager.getAllOpenInternships();
        
        // 格式化日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // 添加数据到表格
        for (Internship internship : internships) {
            Object[] rowData = {
                internship.getId(),
                internship.getPosition(),
                internship.getCompanyName(),
                internship.getQuota(),
                dateFormat.format(internship.getPostDate()),
                dateFormat.format(internship.getDeadline())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showInternshipDetail(int internshipId) {
        // 获取职位详情
        Internship internship = InternshipManager.getInternshipById(internshipId);
        
        if (internship != null) {
            // 创建详情对话框
            JDialog detailDialog = new JDialog(this, "职位详情", true);
            detailDialog.setSize(500, 400);
            detailDialog.setLayout(new BorderLayout(10, 10));
            
            // 详情面板
            JPanel detailPanel = new JPanel();
            detailPanel.setLayout(new GridLayout(6, 2, 10, 10));
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            detailPanel.add(new JLabel("职位名称:"));
            detailPanel.add(new JLabel(internship.getPosition()));
            
            detailPanel.add(new JLabel("企业名称:"));
            detailPanel.add(new JLabel(internship.getCompanyName()));
            
            detailPanel.add(new JLabel("招聘人数:"));
            detailPanel.add(new JLabel(String.valueOf(internship.getQuota())));
            
            detailPanel.add(new JLabel("发布日期:"));
            detailPanel.add(new JLabel(dateFormat.format(internship.getPostDate())));
            
            detailPanel.add(new JLabel("截止日期:"));
            detailPanel.add(new JLabel(dateFormat.format(internship.getDeadline())));
            
            // 招聘要求
            JPanel requirementsPanel = new JPanel(new BorderLayout());
            requirementsPanel.add(new JLabel("招聘要求:"), BorderLayout.NORTH);
            
            JTextArea requirementsArea = new JTextArea(internship.getRequirements());
            requirementsArea.setEditable(false);
            requirementsArea.setLineWrap(true);
            requirementsArea.setWrapStyleWord(true);
            JScrollPane requirementsScrollPane = new JScrollPane(requirementsArea);
            requirementsPanel.add(requirementsScrollPane, BorderLayout.CENTER);
            
            // 按钮面板
            JPanel buttonPanel = new JPanel();
            JButton applyButton = new JButton("申请该职位");
            JButton closeButton = new JButton("关闭");
            buttonPanel.add(applyButton);
            buttonPanel.add(closeButton);
            
            // 添加到对话框
            detailDialog.add(detailPanel, BorderLayout.NORTH);
            detailDialog.add(requirementsPanel, BorderLayout.CENTER);
            detailDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            // 申请按钮事件
            applyButton.addActionListener(e -> {
                applyForInternship(internshipId);
                detailDialog.dispose();
            });
            
            // 关闭按钮事件
            closeButton.addActionListener(e -> detailDialog.dispose());
            
            // 显示对话框
            detailDialog.setLocationRelativeTo(this);
            detailDialog.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "获取职位详情失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void applyForInternship(int internshipId) {
        // 确认申请
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要申请该职位吗？",
            "确认申请",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 提交申请
            boolean success = InternshipManager.applyForInternship(studentId, internshipId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "申请成功！请等待企业审核。");
            } else {
                JOptionPane.showMessageDialog(this, "申请失败，可能您已经申请过该职位！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            InternshipListView view = new InternshipListView(1);
            view.setVisible(true);
        });
    }
}