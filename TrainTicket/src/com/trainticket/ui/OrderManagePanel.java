package com.trainticket.ui;

import com.trainticket.model.Order;
import com.trainticket.model.User;
import com.trainticket.service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class OrderManagePanel extends JPanel {
    private User currentUser;
    private OrderService orderService;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JTextField searchField;
    private SimpleDateFormat dateFormat;
    private JLabel refreshStatusLabel;

    public OrderManagePanel(User user) {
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
        JLabel titleLabel = new JLabel("订单管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 搜索和过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        statusFilter = new JComboBox<>(new String[]{
            "全部", "待支付", "已付款", "已取消", "已确认", "已完成"
        });
        JButton refreshButton = new JButton("刷新");
        
        filterPanel.add(new JLabel("搜索："));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(new JLabel("状态："));
        filterPanel.add(statusFilter);
        filterPanel.add(refreshButton);
        
        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 添加刷新状态标签
        refreshStatusLabel = new JLabel("");
        refreshStatusLabel.setForeground(Color.GRAY);
        add(refreshStatusLabel, BorderLayout.SOUTH);

        // 创建表格
        String[] columnNames = {"订单号", "乘客", "车次", "出发站", "到达站", 
                              "出发时间", "到达时间", "票价", "状态", "下单时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 10; // 只允许编辑操作列
            }
        };
        
        orderTable = new JTable(tableModel);
        orderTable.setFillsViewportHeight(true);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setRowHeight(30);
        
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
        orderTable.getColumnModel().getColumn(9).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(10).setPreferredWidth(100);
        
        // 设置表格渲染器
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < orderTable.getColumnCount() - 1; i++) {
            orderTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // 设置操作列的渲染器和编辑器
        orderTable.getColumnModel().getColumn(10).setCellRenderer(new ButtonRenderer());
        orderTable.getColumnModel().getColumn(10).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(orderTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听器
        searchButton.addActionListener(e -> searchOrders());
        statusFilter.addActionListener(e -> searchOrders());
        refreshButton.addActionListener(e -> {
            loadOrders();
            refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
        });
    }

    private void searchOrders() {
        String searchText = searchField.getText().trim();
        String selectedStatus = (String) statusFilter.getSelectedItem();
        
        try {
            String statusCode = "全部".equals(selectedStatus) ? null : convertStatusToCode(selectedStatus);
            List<Order> orders = orderService.searchOrders(searchText, statusCode);
            updateTableModel(orders);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载订单数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadOrders() {
        searchField.setText("");
        statusFilter.setSelectedItem("全部");
        searchOrders();
        refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
    }

    private void updateTableModel(List<Order> orders) {
        tableModel.setRowCount(0);
        
        for (Order order : orders) {
            Object[] row = {
                order.getOrderNumber(),
                order.getPassengerName(),
                order.getTrainNumber(),
                order.getDepartureCity(),
                order.getArrivalCity(),
                dateFormat.format(order.getDepartureTime()),
                dateFormat.format(order.getArrivalTime()),
                String.format("%.2f", order.getAmount()),
                getStatusText(order.getStatus()),
                dateFormat.format(order.getCreatedAt()),
                "管理"
            };
            tableModel.addRow(row);
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case OrderService.STATUS_PENDING: return "待支付";
            case OrderService.STATUS_PAID: return "已付款";
            case OrderService.STATUS_CANCELLED: return "已取消";
            case OrderService.STATUS_CONFIRMED: return "已确认";
            case OrderService.STATUS_COMPLETED: return "已完成";
            default: return status;
        }
    }

    private void showOrderManageDialog(int row) {
        String orderNumber = (String) tableModel.getValueAt(row, 0);
        String currentStatus = (String) tableModel.getValueAt(row, 8);
        
        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                   "订单管理", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 状态选择
        formPanel.add(new JLabel("订单状态："), gbc);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{
            "待支付", "已付款", "已取消", "已确认", "已完成"
        });
        statusBox.setSelectedItem(currentStatus);
        gbc.gridx = 1;
        formPanel.add(statusBox, gbc);
        
        // 备注输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("管理备注："), gbc);
        JTextArea remarkArea = new JTextArea(4, 20);
        remarkArea.setLineWrap(true);
        remarkArea.setWrapStyleWord(true);
        JScrollPane remarkScroll = new JScrollPane(remarkArea);
        gbc.gridx = 1;
        formPanel.add(remarkScroll, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");
        
        confirmButton.addActionListener(e -> {
            try {
                String newStatus = (String) statusBox.getSelectedItem();
                String statusCode = convertStatusToCode(newStatus);
                String remark = remarkArea.getText().trim();
                
                if (orderService.updateOrderStatus(getOrderIdByOrderNumber(orderNumber), statusCode, remark)) {
                    JOptionPane.showMessageDialog(dialog,
                        "订单状态更新成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadOrders();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "更新失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private Long getOrderIdByOrderNumber(String orderNumber) throws SQLException {
        return orderService.getOrderIdByOrderNumber(orderNumber);
    }

    // 按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = orderTable.getSelectedRow();
                if (row != -1) {
                    showOrderManageDialog(row);
                }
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

    // 将中文状态转换为状态码
    private String convertStatusToCode(String statusText) {
        switch (statusText) {
            case "待支付": return OrderService.STATUS_PENDING;
            case "已付款": return OrderService.STATUS_PAID;
            case "已取消": return OrderService.STATUS_CANCELLED;
            case "已确认": return OrderService.STATUS_CONFIRMED;
            case "已完成": return OrderService.STATUS_COMPLETED;
            default: return statusText;
        }
    }
} 