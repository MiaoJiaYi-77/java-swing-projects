package view;

import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ActivityRankingDialog extends JDialog {
    private JTable rankingTable;
    private DefaultTableModel tableModel;
    private Color primaryColor = new Color(65, 105, 225);
    private Color successColor = new Color(46, 139, 87);
    private Color warningColor = new Color(255, 140, 0);
    private Color infoColor = new Color(100, 149, 237);

    public ActivityRankingDialog(JFrame parent) {
        super(parent, "学时排行榜", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        initializeUI();
        loadRanking();
    }

    private void initializeUI() {
        // 创建表格
        String[] columnNames = {"排名", "学号", "姓名", "总学分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rankingTable = new JTable(tableModel);
        rankingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        rankingTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        rankingTable.setRowHeight(30);
        rankingTable.setIntercellSpacing(new Dimension(10, 5));
        rankingTable.setShowGrid(true);
        rankingTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = rankingTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < rankingTable.getColumnCount(); i++) {
            rankingTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建按钮
        JButton refreshButton = createStyledButton("刷新", infoColor);
        toolBar.add(refreshButton);
        refreshButton.addActionListener(e -> loadRanking());

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        JButton closeButton = createStyledButton("关闭", warningColor);
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        // 设置内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 添加组件到内容面板
        contentPanel.add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(rankingTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加内容面板到对话框
        setContentPane(contentPanel);
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadRanking() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT u.user_id, u.name, " +
                     "COALESCE(act_credits, 0) + COALESCE(cert_credits, 0) as total_credits " +
                     "FROM users u " +
                     "LEFT JOIN ( " +
                     "    SELECT ar.user_id, SUM(a.credit) as act_credits " +
                     "    FROM activity_registrations ar " +
                     "    JOIN activities a ON ar.activity_id = a.activity_id " +
                     "    WHERE ar.status = 'completed' " +
                     "    GROUP BY ar.user_id " +
                     ") act ON u.user_id = act.user_id " +
                     "LEFT JOIN ( " +
                     "    SELECT user_id, SUM(credit) as cert_credits " +
                     "    FROM certificates " +
                     "    WHERE status = 'approved' " +
                     "    GROUP BY user_id " +
                     ") cert ON u.user_id = cert.user_id " +
                     "WHERE u.role = 'student' " +
                     "ORDER BY total_credits DESC LIMIT 10")) {
            ResultSet rs = stmt.executeQuery();
            int rank = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rank++);
                row.add(rs.getString("user_id"));
                row.add(rs.getString("name"));
                row.add(rs.getDouble("total_credits"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载排行榜失败：" + e.getMessage());
        }
    }
} 