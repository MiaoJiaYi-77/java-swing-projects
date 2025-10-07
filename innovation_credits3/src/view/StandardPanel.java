package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.DatabaseConnection;

public class StandardPanel extends JPanel {
    private JTable standardTable;
    private DefaultTableModel tableModel;
    private JTextArea descriptionArea;

    public StandardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 创建标题
        JLabel titleLabel = new JLabel("创新学分认证标准", SwingConstants.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // 创建分割面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setBackground(Color.WHITE);

        // 创建表格面板
        createTablePanel(splitPane);

        // 创建详情面板
        createDetailPanel(splitPane);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // 加载认证标准数据
        loadStandardData();
    }

    private void createTablePanel(JSplitPane splitPane) {
        // 创建表格模型
        String[] columnNames = {"类别", "项目名称", "最高可获学分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        standardTable = new JTable(tableModel);
        standardTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        standardTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        standardTable.setRowHeight(25);
        standardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 添加选择监听器
        standardTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedStandardDetail();
            }
        });

        // 设置表格的滚动面板
        JScrollPane scrollPane = new JScrollPane(standardTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // 创建表格标题面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        
        JLabel tableTitle = new JLabel("认证标准列表");
        tableTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        splitPane.setTopComponent(tablePanel);
    }

    private void createDetailPanel(JSplitPane splitPane) {
        JPanel detailPanel = new JPanel(new BorderLayout(10, 10));
        detailPanel.setBackground(Color.WHITE);
        
        // 创建详情标题
        JLabel detailTitle = new JLabel("认证标准详情");
        detailTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
        detailTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        detailPanel.add(detailTitle, BorderLayout.NORTH);

        // 创建详情文本区域
        descriptionArea = new JTextArea();
        descriptionArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        detailPanel.add(descScrollPane, BorderLayout.CENTER);

        splitPane.setBottomComponent(detailPanel);
    }

    private void loadStandardData() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT category, item_name, max_credits FROM credit_standards ORDER BY category, item_name";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("category"),
                    rs.getString("item_name"),
                    rs.getDouble("max_credits")
                };
                tableModel.addRow(row);
            }

            // 如果有数据，默认选中第一行
            if (standardTable.getRowCount() > 0) {
                standardTable.setRowSelectionInterval(0, 0);
                showSelectedStandardDetail();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载认证标准失败：" + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelectedStandardDetail() {
        int selectedRow = standardTable.getSelectedRow();
        if (selectedRow == -1) {
            descriptionArea.setText("");
            return;
        }

        String category = tableModel.getValueAt(selectedRow, 0).toString();
        String itemName = tableModel.getValueAt(selectedRow, 1).toString();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT description FROM credit_standards WHERE category = ? AND item_name = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, category);
            pstmt.setString(2, itemName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String description = rs.getString("description");
                descriptionArea.setText(description != null ? description : "暂无详细说明");
                descriptionArea.setCaretPosition(0); // 滚动到顶部
            } else {
                descriptionArea.setText("暂无详细说明");
            }
        } catch (Exception e) {
            e.printStackTrace();
            descriptionArea.setText("加载详情失败：" + e.getMessage());
        }
    }
} 