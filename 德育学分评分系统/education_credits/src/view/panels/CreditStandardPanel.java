package view.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import utils.DatabaseConnection;

public class CreditStandardPanel extends JPanel {
    private JTable standardTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> categoryCombo;
    private JComboBox<String> scoreTypeCombo;
    
    public CreditStandardPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadStandardData();
    }
    
    private void initComponents() {
        // 创建顶部过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // 类别过滤
        filterPanel.add(new JLabel("类别："));
        String[] categories = {"全部", "基础分", "加分项", "扣分项"};
        categoryCombo = new JComboBox<>(categories);
        filterPanel.add(categoryCombo);
        
        // 分数类型过滤
        filterPanel.add(new JLabel("分数类型："));
        String[] scoreTypes = {"全部", "base", "bonus", "deduction"};
        scoreTypeCombo = new JComboBox<>(scoreTypes);
        filterPanel.add(scoreTypeCombo);
        
        // 搜索按钮
        JButton searchButton = new JButton("搜索");
        filterPanel.add(searchButton);
        
        // 创建表格
        String[] columnNames = {"ID", "类别", "项目名称", "分数类型", "最小分值", "最大分值", "描述"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4 || columnIndex == 5) {
                    return Double.class;
                }
                return String.class;
            }
        };
        
        standardTable = new JTable(tableModel);
        standardTable.setAutoCreateRowSorter(true);
        
        // 设置表格列宽
        standardTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        standardTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        standardTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        standardTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        standardTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        standardTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        standardTable.getColumnModel().getColumn(6).setPreferredWidth(300);
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(standardTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        // 添加到主面板
        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // 添加事件监听器
        searchButton.addActionListener(e -> loadStandardData());
        categoryCombo.addActionListener(e -> loadStandardData());
        scoreTypeCombo.addActionListener(e -> loadStandardData());
    }
    
    private void loadStandardData() {
        tableModel.setRowCount(0);
        String selectedCategory = (String) categoryCombo.getSelectedItem();
        String selectedScoreType = (String) scoreTypeCombo.getSelectedItem();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT id, category, item_name, score_type, min_score, max_score, description ");
            sqlBuilder.append("FROM credit_standards WHERE 1=1 ");
            
            if (!"全部".equals(selectedCategory)) {
                sqlBuilder.append("AND category = ? ");
            }
            if (!"全部".equals(selectedScoreType)) {
                sqlBuilder.append("AND score_type = ? ");
            }
            
            sqlBuilder.append("ORDER BY category, score_type, item_name");
            
            PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString());
            
            int paramIndex = 1;
            if (!"全部".equals(selectedCategory)) {
                pstmt.setString(paramIndex++, selectedCategory);
            }
            if (!"全部".equals(selectedScoreType)) {
                pstmt.setString(paramIndex, selectedScoreType);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("category"),
                    rs.getString("item_name"),
                    rs.getString("score_type"),
                    rs.getDouble("min_score"),
                    rs.getDouble("max_score"),
                    rs.getString("description")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "加载评分标准失败：" + e.getMessage());
        }
    }
    
    // 获取选中的评分标准ID
    public Integer getSelectedStandardId() {
        int selectedRow = standardTable.getSelectedRow();
        if (selectedRow != -1) {
            selectedRow = standardTable.convertRowIndexToModel(selectedRow);
            return (Integer) tableModel.getValueAt(selectedRow, 0);
        }
        return null;
    }
} 