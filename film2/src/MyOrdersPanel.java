import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class MyOrdersPanel extends JPanel {
    private OrderService orderService;
    private ScreeningService screeningService;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilterComboBox;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private User currentUser;
    
    public MyOrdersPanel(User user) {
        this.currentUser = user;
        orderService = new OrderService();
        screeningService = new ScreeningService();
        initComponents();
        loadOrderData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部过滤和按钮面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        
        // 过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusFilterComboBox = new JComboBox<>(new String[]{"全部", "待支付", "已支付", "已取消"});
        JButton filterButton = new JButton("筛选");
        filterPanel.add(new JLabel("状态："));
        filterPanel.add(statusFilterComboBox);
        filterPanel.add(filterButton);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton buyTicketButton = new JButton("购买影票");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(buyTicketButton);
        buttonPanel.add(refreshButton);
        
        topPanel.add(filterPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // 创建表格
        String[] columnNames = {"ID", "电影", "影厅", "座位", "开始时间", "金额", "状态", "创建时间"};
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
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(7).setPreferredWidth(150);
        
        // 添加表格右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem cancelItem = new JMenuItem("取消订单");
        JMenuItem payItem = new JMenuItem("支付订单");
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
                        String status = (String) orderTable.getValueAt(row, 6);
                        cancelItem.setEnabled(!status.equals("已取消"));
                        payItem.setEnabled(status.equals("待支付"));
                        
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        
        // 添加按钮事件监听
        buyTicketButton.addActionListener(e -> showBuyTicketDialog());
        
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
                payOrder(orderId);
            }
        });
        
        refreshButton.addActionListener(e -> loadOrderData());
        filterButton.addActionListener(e -> filterOrders());
        
        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(orderTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadOrderData() {
        try {
            List<Order> orders = orderService.getOrdersByUser(currentUser.getId());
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
    
    private void payOrder(int orderId) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "确定要支付这个订单吗？",
            "支付确认",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                orderService.updateOrderStatus(orderId, Order.OrderStatus.PAID);
                loadOrderData();
                JOptionPane.showMessageDialog(this, "支付成功！");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "支付失败：" + e.getMessage());
            }
        }
    }
    
    private void filterOrders() {
        String statusFilter = (String) statusFilterComboBox.getSelectedItem();
        
        try {
            List<Order> orders = orderService.getOrdersByUser(currentUser.getId());
            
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
            JOptionPane.showMessageDialog(this, "筛选失败：" + e.getMessage());
        }
    }
    
    public void showBuyTicketDialog() {
        try {
            // 获取所有放映计划
            List<Screening> screenings = screeningService.getAllScreenings();
            
            if (screenings.isEmpty()) {
                JOptionPane.showMessageDialog(this, "当前没有可用的放映计划");
                return;
            }
            
            // 创建对话框
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "购买影票", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(this);
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            // 创建下拉框
            JComboBox<String> screeningComboBox = new JComboBox<>();
            for (Screening screening : screenings) {
                String displayText = String.format("%s - %s - %s",
                    screening.getMovieTitle(),
                    screening.getHallName(),
                    dateTimeFormat.format(screening.getStartTime())
                );
                screeningComboBox.addItem(displayText);
            }
            
            // 创建座位输入框
            JTextField seatField = new JTextField(10);
            JLabel priceLabel = new JLabel();
            
            // 更新价格标签
            updatePriceLabel(priceLabel, screenings.get(0), currentUser);
            
            // 添加选择事件
            screeningComboBox.addActionListener(e -> {
                int selectedIndex = screeningComboBox.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < screenings.size()) {
                    updatePriceLabel(priceLabel, screenings.get(selectedIndex), currentUser);
                }
            });
            
            // 添加组件到面板
            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("选择场次："), gbc);
            gbc.gridx = 1;
            panel.add(screeningComboBox, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("座位号："), gbc);
            gbc.gridx = 1;
            panel.add(seatField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("价格："), gbc);
            gbc.gridx = 1;
            panel.add(priceLabel, gbc);
            
            // 添加按钮
            JPanel buttonPanel = new JPanel();
            JButton buyButton = new JButton("购买");
            JButton cancelButton = new JButton("取消");
            buttonPanel.add(buyButton);
            buttonPanel.add(cancelButton);
            
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.gridwidth = 2;
            panel.add(buttonPanel, gbc);
            
            // 添加按钮事件
            buyButton.addActionListener(e -> {
                try {
                    int selectedIndex = screeningComboBox.getSelectedIndex();
                    String seatNumber = seatField.getText().trim();
                    
                    if (selectedIndex < 0 || seatNumber.isEmpty()) {
                        throw new IllegalArgumentException("请选择场次并输入座位号");
                    }
                    
                    Screening selectedScreening = screenings.get(selectedIndex);
                    
                    // 检查座位是否可用
                    if (!orderService.isSeatAvailable(selectedScreening.getId(), seatNumber)) {
                        throw new IllegalArgumentException("该座位已被占用");
                    }
                    
                    // 创建订单
                    Order order = new Order();
                    order.setUserId(currentUser.getId());
                    order.setScreeningId(selectedScreening.getId());
                    order.setSeatNumber(seatNumber);
                    
                    // 根据用户类型设置价格
                    if (currentUser.getUserType() == User.UserType.VIP) {
                        order.setAmount(selectedScreening.getVipPrice());
                    } else {
                        order.setAmount(selectedScreening.getPrice());
                    }
                    
                    order.setStatus(Order.OrderStatus.PENDING);
                    
                    // 保存订单
                    if (orderService.createOrder(order, currentUser)) {
                        dialog.dispose();
                        loadOrderData();
                        JOptionPane.showMessageDialog(this, "订单创建成功，请及时支付！");
                    } else {
                        JOptionPane.showMessageDialog(this, "订单创建失败！");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "购票失败：" + ex.getMessage());
                }
            });
            
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.add(panel);
            dialog.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载放映计划失败：" + e.getMessage());
        }
    }
    
    private void updatePriceLabel(JLabel priceLabel, Screening screening, User user) {
        if (user.getUserType() == User.UserType.VIP) {
            priceLabel.setText(screening.getVipPrice() + " (VIP价格)");
        } else {
            priceLabel.setText(screening.getPrice().toString());
        }
    }
} 