import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class OrderManagePanel extends JPanel {
    private OrderService orderService;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilterComboBox;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public OrderManagePanel() {
        orderService = new OrderService();
        initComponents();
        loadOrderData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部搜索和按钮面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        
        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        statusFilterComboBox = new JComboBox<>(new String[]{"全部", "待支付", "已支付", "已取消"});
        searchPanel.add(new JLabel("用户名："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("状态："));
        searchPanel.add(statusFilterComboBox);
        searchPanel.add(searchButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(refreshButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "用户名", "电影", "影厅", "座位", "开始时间", "金额", "状态", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(tableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(8).setPreferredWidth(150);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem cancelItem = new JMenuItem("取消订单");
        JMenuItem payItem = new JMenuItem("标记为已支付");
        popupMenu.add(cancelItem);
        popupMenu.add(payItem);
        
        orderTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = orderTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        orderTable.setRowSelectionInterval(row, row);
                        
                        // 根据订单状态启用/禁用菜单项
                        String status = (String) orderTable.getValueAt(row, 7);
                        cancelItem.setEnabled(!status.equals("已取消") && !status.equals("已支付"));
                        payItem.setEnabled(status.equals("待支付"));
                        
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        cancelItem.addActionListener(e -> {
            int selectedRow = orderTable.getSelectedRow();
            if (selectedRow >= 0) {
                int orderId = (int) orderTable.getValueAt(selectedRow, 0);
                cancelOrder(orderId);
            }
        });
        
        payItem.addActionListener(e -> {
            int selectedRow = orderTable.getSelectedRow();
            if (selectedRow >= 0) {
                int orderId = (int) orderTable.getValueAt(selectedRow, 0);
                updateOrderStatus(orderId, Order.OrderStatus.PAID);
            }
        });
        
        refreshButton.addActionListener(e -> loadOrderData());
        searchButton.addActionListener(e -> searchOrders());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(orderTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadOrderData() {
        try {
            List<Order> orders = orderService.getAllOrders();
            updateTableData(orders);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载订单数据失败：" + e.getMessage());
        }
    }
    
    private void updateTableData(List<Order> orders) {
        tableModel.setRowCount(0);
        for (Order order : orders) {
            Object[] rowData = {
                order.getId(),
                order.getUsername(),
                order.getMovieTitle(),
                order.getHallName(),
                order.getSeatNumber(),
                dateTimeFormat.format(order.getStartTime()),
                order.getAmount(),
                order.getStatus().getDescription(),
                dateTimeFormat.format(order.getCreateTime())
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void cancelOrder(int orderId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要取消这个订单吗？",
            "取消确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                orderService.cancelOrder(orderId);
                loadOrderData();
                JOptionPane.showMessageDialog(this, "订单已取消！");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "取消订单失败：" + e.getMessage());
            }
        }
    }
    
    private void updateOrderStatus(int orderId, Order.OrderStatus status) {
        try {
            orderService.updateOrderStatus(orderId, status);
            loadOrderData();
            JOptionPane.showMessageDialog(this, "订单状态已更新！");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "更新订单状态失败：" + e.getMessage());
        }
    }
    
    private void searchOrders() {
        String username = searchField.getText().trim();
        String statusFilter = (String) statusFilterComboBox.getSelectedItem();
        
        try {
            List<Order> orders = orderService.getAllOrders();
            
            // 根据用户名过滤
            if (!username.isEmpty()) {
                orders.removeIf(order -> 
                    !order.getUsername().toLowerCase().contains(username.toLowerCase())
                );
            }
            
            // 根据状态过滤
            if (!"全部".equals(statusFilter)) {
                Order.OrderStatus status = null;
                switch (statusFilter) {
                    case "待支付":
                        status = Order.OrderStatus.PENDING;
                        break;
                    case "已支付":
                        status = Order.OrderStatus.PAID;
                        break;
                    case "已取消":
                        status = Order.OrderStatus.CANCELLED;
                        break;
                }
                
                if (status != null) {
                    Order.OrderStatus finalStatus = status;
                    orders.removeIf(order -> order.getStatus() != finalStatus);
                }
            }
            
            updateTableData(orders);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索失败：" + e.getMessage());
        }
    }
} 