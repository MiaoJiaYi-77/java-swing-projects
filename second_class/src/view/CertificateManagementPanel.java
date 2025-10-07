package view;

import model.Certificate;
import model.User;
import util.DatabaseUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.util.HashMap;
import java.util.Map;

public class CertificateManagementPanel extends JPanel {
    private JTable certTable;
    private DefaultTableModel tableModel;
    private User currentUser;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    static {
        STATUS_MAP.put("pending", "待审核");
        STATUS_MAP.put("approved", "已通过");
        STATUS_MAP.put("rejected", "已驳回");
    }

    public CertificateManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        initializeUI();
        loadCertificates();
    }

    private void initializeUI() {
        // 创建表格模型
        String[] columnNames = {"ID", "学号", "姓名", "证书名称", "学分", "状态", "申请时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        certTable = new JTable(tableModel);
        certTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        certTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        certTable.setRowHeight(30);
        certTable.setIntercellSpacing(new Dimension(10, 5));
        certTable.setShowGrid(true);
        certTable.setGridColor(new Color(230, 230, 230));
        
        // 设置表头样式
        JTableHeader header = certTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 12));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // 设置单元格居中对齐
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < certTable.getColumnCount(); i++) {
            certTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 创建工具栏
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolBar.setBackground(new Color(245, 245, 245));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton viewButton = createStyledButton("查看详情", new Color(65, 105, 225));
        JButton approveButton = createStyledButton("通过", new Color(46, 139, 87));
        JButton rejectButton = createStyledButton("驳回", new Color(220, 20, 60));
        JButton refreshButton = createStyledButton("刷新", new Color(100, 149, 237));

        toolBar.add(viewButton);
        toolBar.add(approveButton);
        toolBar.add(rejectButton);
        toolBar.add(refreshButton);

        // 添加按钮事件
        viewButton.addActionListener(e -> {
            int selectedRow = certTable.getSelectedRow();
            if (selectedRow != -1) {
                showCertificateDetails(selectedRow);
            } else {
                showWarningMessage("请先选择一个证书！");
            }
        });

        approveButton.addActionListener(e -> {
            int selectedRow = certTable.getSelectedRow();
            if (selectedRow != -1) {
                updateCertificateStatus(selectedRow, "approved");
            } else {
                showWarningMessage("请先选择一个证书！");
            }
        });

        rejectButton.addActionListener(e -> {
            int selectedRow = certTable.getSelectedRow();
            if (selectedRow != -1) {
                updateCertificateStatus(selectedRow, "rejected");
            } else {
                showWarningMessage("请先选择一个证书！");
            }
        });

        refreshButton.addActionListener(e -> loadCertificates());

        // 添加组件到面板
        add(toolBar, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(certTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(scrollPane, BorderLayout.CENTER);

        // 设置面板样式
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "警告",
                JOptionPane.WARNING_MESSAGE);
    }

    private void loadCertificates() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT c.*, u.name FROM certificates c " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "ORDER BY c.create_time DESC")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("cert_id"));
                row.add(rs.getString("user_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("title"));
                row.add(rs.getDouble("credit"));
                String status = rs.getString("status");
                row.add(STATUS_MAP.getOrDefault(status, status));
                row.add(dateFormat.format(rs.getTimestamp("create_time")));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载证书列表失败：" + e.getMessage());
        }
    }

    private void showCertificateDetails(int row) {
        int certId = (int) tableModel.getValueAt(row, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT c.*, u.name FROM certificates c " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.cert_id = ?")) {
            
            stmt.setInt(1, certId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder details = new StringBuilder();
                details.append("证书名称：").append(rs.getString("title")).append("\n\n");
                details.append("申请人：").append(rs.getString("name")).append(" (").append(rs.getString("user_id")).append(")\n\n");
                details.append("证书描述：").append(rs.getString("description")).append("\n\n");
                details.append("申请学分：").append(rs.getDouble("credit")).append("\n");
                details.append("申请时间：").append(dateFormat.format(rs.getTimestamp("create_time"))).append("\n");
                String status = rs.getString("status");
                details.append("当前状态：").append(STATUS_MAP.getOrDefault(status, status)).append("\n\n");
                
                String imagePath = rs.getString("image_path");
                if (imagePath != null && !imagePath.isEmpty()) {
                    details.append("证书图片路径：").append(imagePath);
                }

                JTextArea textArea = new JTextArea(details.toString());
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));

                JOptionPane.showMessageDialog(this, scrollPane, "证书详情",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载证书详情失败：" + e.getMessage());
        }
    }

    private void updateCertificateStatus(int row, String status) {
        int certId = (int) tableModel.getValueAt(row, 0);
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE certificates SET status = ? WHERE cert_id = ?")) {
            
            stmt.setString(1, status);
            stmt.setInt(2, certId);
            
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "证书状态更新成功！");
                loadCertificates();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新证书状态失败：" + e.getMessage());
        }
    }
} 