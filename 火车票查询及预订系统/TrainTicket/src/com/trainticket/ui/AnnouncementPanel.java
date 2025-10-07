package com.trainticket.ui;

import com.trainticket.model.Announcement;
import com.trainticket.model.User;
import com.trainticket.service.AnnouncementService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class AnnouncementPanel extends JPanel {
    private User currentUser;
    private AnnouncementService announcementService;
    private JTable announcementTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;
    private JTextArea contentArea;
    private List<Announcement> announcements;

    public AnnouncementPanel(User user) {
        this.currentUser = user;
        this.announcementService = new AnnouncementService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadAnnouncements();
    }

    private void initComponents() {
        // 创建分割面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);

        // 左侧面板 - 公告列表
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        
        // 标题
        JLabel titleLabel = new JLabel("公告列表", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        leftPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"标题", "发布时间", "发布人"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        announcementTable = new JTable(tableModel);
        announcementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        announcementTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        announcementTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        announcementTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        // 添加选择监听器
        announcementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedAnnouncement();
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(announcementTable);
        leftPanel.add(tableScrollPane, BorderLayout.CENTER);

        // 右侧面板 - 公告详情
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        
        JLabel detailLabel = new JLabel("公告详情", SwingConstants.CENTER);
        detailLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        rightPanel.add(detailLabel, BorderLayout.NORTH);

        contentArea = new JTextArea();
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        rightPanel.add(contentScrollPane, BorderLayout.CENTER);

        // 添加到分割面板
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        // 添加到主面板
        add(splitPane, BorderLayout.CENTER);
    }

    private void showSelectedAnnouncement() {
        int selectedRow = announcementTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < announcements.size()) {
            Announcement announcement = announcements.get(selectedRow);
            contentArea.setText(announcement.getContent());
            contentArea.setCaretPosition(0);
        } else {
            contentArea.setText("");
        }
    }

    private void loadAnnouncements() {
        try {
            // 清空表格数据
            tableModel.setRowCount(0);
            
            // 获取公告列表
            announcements = announcementService.getActiveAnnouncements();
            
            // 添加数据到表格
            for (Announcement announcement : announcements) {
                Object[] row = {
                    announcement.getTitle(),
                    announcement.getCreatedAt(),
                    announcement.getCreatedByUsername()
                };
                tableModel.addRow(row);
            }

            // 如果有数据，默认选中第一行
            if (tableModel.getRowCount() > 0) {
                announcementTable.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载公告失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 