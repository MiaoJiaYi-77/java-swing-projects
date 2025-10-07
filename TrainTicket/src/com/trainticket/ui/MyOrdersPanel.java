package com.trainticket.ui;

import com.trainticket.model.Order;
import com.trainticket.model.User;
import com.trainticket.service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Date;

public class MyOrdersPanel extends JPanel {
    private User currentUser;
    private OrderService orderService;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;
    private JComboBox<String> statusFilter;

    public MyOrdersPanel(User user) {
        this.currentUser = user;
        this.orderService = new OrderService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadOrders();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("我的订单");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 过滤器面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusFilter = new JComboBox<>(new String[]{"全部", "待使用", "已使用", "已取消"});
        filterPanel.add(new JLabel("订单状态："));
        filterPanel.add(statusFilter);
        
        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"订单号", "车次", "乘客", "出发地", "目的地", 
                              "出发时间", "到达时间", "金额", "状态", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        orderTable = new JTable(tableModel);
        orderTable.setFillsViewportHeight(true);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(8).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(9).setPreferredWidth(80);
        
        // 添加退票按钮到表格
        orderTable.getColumnModel().getColumn(9).setCellRenderer(new ButtonRenderer());
        orderTable.getColumnModel().getColumn(9).setCellEditor(
            new ButtonEditor(new JCheckBox(), this::cancelOrder));
        
        JScrollPane scrollPane = new JScrollPane(orderTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加状态过滤器监听器
        statusFilter.addActionListener(e -> loadOrders());
    }

    public void loadOrders() {
        tableModel.setRowCount(0);
        
        try {
            List<Order> orders = orderService.getOrdersByUserId(currentUser.getUserId());
            String selectedStatus = (String) statusFilter.getSelectedItem();
            
            for (Order order : orders) {
                if (selectedStatus.equals("全部") || 
                    getStatusText(order.getStatus()).equals(selectedStatus)) {
                    
                    Object[] row = {
                        order.getOrderNumber(),
                        order.getTrainNumber(),
                        order.getPassengerName(),
                        order.getDepartureCity(),
                        order.getArrivalCity(),
                        dateFormat.format(order.getDepartureTime()),
                        dateFormat.format(order.getArrivalTime()),
                        String.format("%.2f", order.getAmount()),
                        getStatusText(order.getStatus()),
                        order.getStatus().equals("PENDING") ? "退票" : "",
                        order.getOrderId() // 隐藏列
                    };
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载订单数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelOrder(int row) {
        if (!"退票".equals(tableModel.getValueAt(row, 9))) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要退票吗？退票后金额将退还到您的账户。",
            "确认退票",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Long orderId = (Long) tableModel.getValueAt(row, 10); // 隐藏列
                if (orderService.cancelOrder(orderId, currentUser.getUserId())) {
                    loadOrders();
                    JOptionPane.showMessageDialog(this,
                        "退票成功！金额已退还到您的账户。",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING": return "待使用";
            case "COMPLETED": return "已使用";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }

    // 按钮渲染器
    class ButtonRenderer implements TableCellRenderer {
        private final JButton button;

        public ButtonRenderer() {
            button = new JButton();
            button.setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                button.setForeground(table.getSelectionForeground());
                button.setBackground(table.getSelectionBackground());
            } else {
                button.setForeground(table.getForeground());
                button.setBackground(UIManager.getColor("Button.background"));
            }
            button.setText((value == null) ? "" : value.toString());
            return button;
        }
    }
    
    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private String label;
        private boolean isPushed;
        private final DeleteCallback callback;
        private int currentRow;
        
        public ButtonEditor(JCheckBox checkBox, DeleteCallback callback) {
            super(checkBox);
            this.callback = callback;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            currentRow = row;
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed && "退票".equals(label)) {
                callback.onDelete(currentRow);
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
    
    @FunctionalInterface
    private interface DeleteCallback {
        void onDelete(int row);
    }
} 