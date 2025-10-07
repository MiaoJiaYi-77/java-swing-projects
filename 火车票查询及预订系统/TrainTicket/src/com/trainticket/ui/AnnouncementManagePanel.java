package com.trainticket.ui;

import com.trainticket.model.Announcement;
import com.trainticket.model.User;
import com.trainticket.service.AnnouncementService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AnnouncementManagePanel extends JPanel {
    private User currentUser;
    private AnnouncementService announcementService;
    private JTable announcementTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton deleteButton;
    private JButton viewButton;
    private JComboBox<String> statusFilter;

    public AnnouncementManagePanel(User user) {
        this.currentUser = user;
        this.announcementService = new AnnouncementService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadAnnouncements();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("公告管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addButton = new JButton("发布公告");
        deleteButton = new JButton("删除");
        viewButton = new JButton("查看详情");
        statusFilter = new JComboBox<>(new String[]{"全部公告", "活动公告", "已失效公告"});
        
        buttonPanel.add(new JLabel("筛选："));
        buttonPanel.add(statusFilter);
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"标题", "状态", "发布时间", "发布人"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        announcementTable = new JTable(tableModel);
        announcementTable.setFillsViewportHeight(true);
        announcementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        announcementTable.getColumnModel().getColumn(0).setPreferredWidth(300);
        announcementTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        announcementTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        announcementTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(announcementTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听器
        addButton.addActionListener(e -> showAddDialog());
        deleteButton.addActionListener(e -> deleteSelectedAnnouncement());
        viewButton.addActionListener(e -> viewAnnouncementDetails());
        statusFilter.addActionListener(e -> loadAnnouncements());
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "发布公告", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField titleField = new JTextField(40);
        JTextArea contentArea = new JTextArea(10, 40);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        
        // 添加标题输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("标题："), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        inputPanel.add(titleField, gbc);
        
        // 添加内容输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("内容："), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        inputPanel.add(contentScroll, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("发布");
        JButton cancelButton = new JButton("取消");

        confirmButton.addActionListener(e -> {
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入公告标题！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (contentArea.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入公告内容！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Announcement announcement = new Announcement(
                    titleField.getText().trim(),
                    contentArea.getText().trim(),
                    currentUser.getUserId()
                );
                
                announcementService.createAnnouncement(announcement);
                loadAnnouncements();
                dialog.dispose();
                
                JOptionPane.showMessageDialog(this,
                    "公告发布成功！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "发布失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteSelectedAnnouncement() {
        int selectedRow = announcementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "请选择要删除的公告！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除选中的公告吗？此操作不可恢复！",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Long announcementId = (Long) announcementTable.getValueAt(selectedRow, 4); // 隐藏列
                if (announcementService.deleteAnnouncement(announcementId)) {
                    loadAnnouncements();
                    JOptionPane.showMessageDialog(this,
                        "公告删除成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "删除失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewAnnouncementDetails() {
        int selectedRow = announcementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "请选择要查看的公告！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = (String) announcementTable.getValueAt(selectedRow, 0);
        String content = (String) announcementTable.getValueAt(selectedRow, 5); // 隐藏列
        
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
            "公告详情", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JScrollPane scrollPane = new JScrollPane(contentArea);
        
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        dialog.add(contentPanel);
        dialog.setVisible(true);
    }

    private void loadAnnouncements() {
        tableModel.setRowCount(0);
        try {
            List<Announcement> announcements;
            String filter = (String) statusFilter.getSelectedItem();
            if ("活动公告".equals(filter)) {
                announcements = announcementService.getActiveAnnouncements();
            } else {
                announcements = announcementService.getAllAnnouncements();
            }
            
            for (Announcement announcement : announcements) {
                if ("已失效公告".equals(filter) && "ACTIVE".equals(announcement.getStatus())) {
                    continue;
                }
                if ("活动公告".equals(filter) && !"ACTIVE".equals(announcement.getStatus())) {
                    continue;
                }
                
                String createdByUsername = announcement.getCreatedByUsername();
                if (createdByUsername == null || createdByUsername.isEmpty()) {
                    createdByUsername = "管理员";
                }
                
                Object[] row = {
                    announcement.getTitle(),
                    "ACTIVE".equals(announcement.getStatus()) ? "有效" : "已失效",
                    announcement.getCreatedAt(),
                    createdByUsername,
                    announcement.getAnnouncementId(), // 隐藏列
                    announcement.getContent() // 隐藏列
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载公告失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 