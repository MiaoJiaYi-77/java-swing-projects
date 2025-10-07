package com.trainticket.ui;

import com.trainticket.model.Train;
import com.trainticket.model.User;
import com.trainticket.model.Passenger;
import com.trainticket.model.Order;
import com.trainticket.service.TrainService;
import com.trainticket.service.UserService;
import com.trainticket.service.OrderService;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.math.BigDecimal;

public class TicketSearchPanel extends JPanel {
    private User currentUser;
    private TrainService trainService;
    private UserService userService;
    private JTable ticketTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> departureCityBox;
    private JComboBox<String> arrivalCityBox;
    private JSpinner dateSpinner;
    private SimpleDateFormat timeFormat;
    private SimpleDateFormat dateFormat;
    private JLabel resultCountLabel;
    private JComboBox<String> sortBox;
    private Timer refreshTimer;
    private List<Train> trains;

    public TicketSearchPanel(User user) {
        this.currentUser = user;
        this.trainService = new TrainService();
        this.userService = new UserService();
        this.timeFormat = new SimpleDateFormat("HH:mm:ss");
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadTrains();
        startAutoRefresh();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("火车票查询");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        
        // 搜索条件面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 0, 10, 0)
        ));
        
        // 出发城市
        departureCityBox = new JComboBox<>(new String[]{"全部", "北京", "上海", "广州", "深圳", "成都", "武汉", "杭州", "南京", "西安"});
        departureCityBox.setPreferredSize(new Dimension(120, 30));
        customizeComboBox(departureCityBox);
        
        /*// 交换按钮
        JButton switchButton = createStyledButton("⇌", new Dimension(40, 30));
        switchButton.addActionListener(e -> switchCities());*/
        
        // 到达城市
        arrivalCityBox = new JComboBox<>(new String[]{"全部", "北京", "上海", "广州", "深圳", "成都", "武汉", "杭州", "南京", "西安"});
        arrivalCityBox.setPreferredSize(new Dimension(120, 30));
        customizeComboBox(arrivalCityBox);
        
        // 日期选择器
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateModel.setCalendarField(Calendar.DATE);
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date());
        dateSpinner.setPreferredSize(new Dimension(120, 30));
        customizeSpinner(dateSpinner);
        
        // 排序选项
        sortBox = new JComboBox<>(new String[]{"默认排序", "按发车时间", "按票价", "按余票"});
        sortBox.setPreferredSize(new Dimension(120, 30));
        customizeComboBox(sortBox);
        sortBox.addActionListener(e -> applySorting());
        
        // 搜索按钮
        JButton searchButton = createStyledButton("查询", new Dimension(80, 30));
        searchButton.addActionListener(e -> searchTickets());
        
        // 添加组件到搜索面板
        searchPanel.add(new JLabel("出发城市："));
        searchPanel.add(departureCityBox);
        //searchPanel.add(switchButton);
        searchPanel.add(new JLabel("到达城市："));
        searchPanel.add(arrivalCityBox);
        searchPanel.add(new JLabel("出发日期："));
        searchPanel.add(dateSpinner);
        searchPanel.add(new JLabel("排序："));
        searchPanel.add(sortBox);
        searchPanel.add(searchButton);
        
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        // 创建结果统计标签
        resultCountLabel = new JLabel("找到 0 个符合条件的车次");
        resultCountLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        resultCountLabel.setForeground(new Color(102, 102, 102));
        topPanel.add(resultCountLabel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"车次", "出发站", "到达站", "发车时间", "到达时间", 
                              "票价(元)", "剩余座位", "状态", "操作", "trainId"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // 只允许编辑操作列
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 5) return Double.class; // 票价列使用数字格式
                if (column == 9) return Long.class;   // trainId列使用Long类型
                return super.getColumnClass(column);
            }
        };
        
        ticketTable = new JTable(tableModel);
        ticketTable.setFillsViewportHeight(true);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.setRowHeight(35);
        ticketTable.setShowGrid(true);
        ticketTable.setGridColor(new Color(230, 230, 230));
        
        // 隐藏trainId列
        ticketTable.getColumnModel().getColumn(9).setMinWidth(0);
        ticketTable.getColumnModel().getColumn(9).setMaxWidth(0);
        ticketTable.getColumnModel().getColumn(9).setWidth(0);
        
        // 添加表格点击事件处理
        ticketTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = ticketTable.rowAtPoint(evt.getPoint());
                int col = ticketTable.columnAtPoint(evt.getPoint());
                if (row >= 0 && col == 8) { // 操作列
                    String status = (String) tableModel.getValueAt(row, 7);
                    if (status.equals("有票")) {
                        handleTicketBooking(row);
                    } else {
                        handleWaitingList(row);
                    }
                }
            }
        });
        
        // 设置表格样式
        customizeTable();
        
        JScrollPane scrollPane = new JScrollPane(ticketTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void customizeTable() {
        // 设置表头样式
        ticketTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        ticketTable.getTableHeader().setBackground(new Color(240, 240, 240));
        ticketTable.getTableHeader().setForeground(new Color(51, 51, 51));
        ((DefaultTableCellRenderer)ticketTable.getTableHeader().getDefaultRenderer())
            .setHorizontalAlignment(JLabel.CENTER);
        
        // 设置单元格样式
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 250, 250));
                }
                return c;
            }
        };
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        // 应用单元格渲染器
        for (int i = 0; i < ticketTable.getColumnCount(); i++) {
            ticketTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // 设置列宽
        ticketTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        ticketTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        ticketTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        ticketTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        ticketTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        ticketTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        ticketTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        ticketTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        ticketTable.getColumnModel().getColumn(8).setPreferredWidth(100);
    }

    private JButton createStyledButton(String text, Dimension size) {
        JButton button = new JButton(text);
        button.setPreferredSize(size);
        button.setBackground(new Color(65, 105, 225));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
                button.setForeground(Color.BLACK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(65, 105, 225));
                button.setForeground(Color.BLACK);
            }
        });
        
        return button;
    }

    private void customizeComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    }

    private void customizeSpinner(JSpinner spinner) {
        spinner.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        ((JSpinner.DefaultEditor)spinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
        ((JSpinner.DefaultEditor)spinner.getEditor()).getTextField().setFont(new Font("微软雅黑", Font.PLAIN, 12));
    }

    private void applySorting() {
        if (tableModel.getRowCount() == 0) return;
        
        String selected = (String)sortBox.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        
        switch(selected) {
            case "按发车时间":
                sorter.setComparator(3, (o1, o2) -> ((String)o1).compareTo((String)o2));
                break;
            case "按票价":
                sorter.setComparator(5, (o1, o2) -> ((Double)o1).compareTo((Double)o2));
                break;
            case "按余票":
                sorter.setComparator(6, (o1, o2) -> ((Integer)o1).compareTo((Integer)o2));
                break;
            default:
                sorter = null;
                break;
        }
        
        ticketTable.setRowSorter(sorter);
    }

    private void startAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        
        refreshTimer = new Timer(30000, e -> {
            searchTickets();
            resultCountLabel.setText(resultCountLabel.getText() + " (自动刷新)");
        });
        refreshTimer.start();
    }

    private void switchCities() {
        int departureIndex = departureCityBox.getSelectedIndex();
        int arrivalIndex = arrivalCityBox.getSelectedIndex();
        departureCityBox.setSelectedIndex(arrivalIndex);
        arrivalCityBox.setSelectedIndex(departureIndex);
    }

    public void loadTrains() {
        try {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            trains = trainService.getAllTrains();
            searchTickets(); // 初始加载时执行一次搜索
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载列车数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
            trains = new ArrayList<>();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void searchTickets() {
        String departureCity = (String) departureCityBox.getSelectedItem();
        String arrivalCity = (String) arrivalCityBox.getSelectedItem();
        java.util.Date utilDate = (java.util.Date) dateSpinner.getValue();
        java.sql.Date travelDate = new java.sql.Date(utilDate.getTime());
        
        if (departureCity.equals(arrivalCity) && !departureCity.equals("全部")) {
            JOptionPane.showMessageDialog(this,
                "出发城市和到达城市不能相同！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (travelDate == null) {
            JOptionPane.showMessageDialog(this,
                "请选择出发日期！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 检查日期是否有效（不能选择过去的日期）
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        Calendar selected = Calendar.getInstance();
        selected.setTime(travelDate);
        selected.set(Calendar.HOUR_OF_DAY, 0);
        selected.set(Calendar.MINUTE, 0);
        selected.set(Calendar.SECOND, 0);
        selected.set(Calendar.MILLISECOND, 0);
        
        if (selected.before(today)) {
            JOptionPane.showMessageDialog(this,
                "不能选择过去的日期！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 显示加载提示
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        resultCountLabel.setText("正在搜索...");
        tableModel.setRowCount(0);
        
        try {
            List<Train> trains = trainService.searchTrainsByDate(departureCity, arrivalCity, travelDate);
            int count = 0;
            
            for (Train train : trains) {
                String status = train.getRemainingSeats() > 0 ? "有票" : "售罄";
                String buttonText = train.getRemainingSeats() > 0 ? "预订" : "候补";
                
                Object[] row = {
                    train.getTrainNumber(),
                    train.getDepartureCityName(),
                    train.getArrivalCityName(),
                    timeFormat.format(train.getDepartureTime()),
                    timeFormat.format(train.getArrivalTime()),
                    train.getPrice().doubleValue(),
                    train.getRemainingSeats(),
                    status,
                    buttonText,
                    train.getTrainId()  // 添加trainId到隐藏列
                };
                tableModel.addRow(row);
                count++;
            }
            
            resultCountLabel.setText(String.format("找到 %d 个符合条件的车次", count));
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this,
                    "没有找到符合条件的车次！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "搜索车次失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void handleTicketBooking(int row) {
        try {
            // 获取选中的车次信息
            String trainNumber = (String) tableModel.getValueAt(row, 0);
            String departureCity = (String) tableModel.getValueAt(row, 1);
            String arrivalCity = (String) tableModel.getValueAt(row, 2);
            String departureTime = (String) tableModel.getValueAt(row, 3);
            Double price = (Double) tableModel.getValueAt(row, 5);
            Long trainId = (Long) tableModel.getValueAt(row, 9); // 隐藏列
            java.util.Date utilDate = (java.util.Date) dateSpinner.getValue();
            java.sql.Date travelDate = new java.sql.Date(utilDate.getTime());
            
            // 检查用户余额
            if (currentUser.getBalance().doubleValue() < price) {
                JOptionPane.showMessageDialog(this,
                    "账户余额不足，请先充值！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 获取用户的乘客列表
            List<Passenger> passengers = userService.getPassengersByUserId(currentUser.getUserId());
            if (passengers.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(this,
                    "您还没有添加乘客信息，是否现在添加？",
                    "提示",
                    JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    openPassengerManagePanel();
                }
                return;
            }

            // 创建乘客选择对话框
            Passenger selectedPassenger = showPassengerSelectionDialog(passengers);
            if (selectedPassenger == null) {
                return; // 用户取消选择
            }

            // 确认订票
            int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确认为乘客 %s 预订以下车票？\n\n" +
                            "车次：%s\n" +
                            "出发：%s\n" +
                            "到达：%s\n" +
                            "时间：%s\n" +
                            "日期：%s\n" +
                            "票价：%.2f 元\n\n" +
                            "订票成功后将自动扣除账户余额。",
                            selectedPassenger.getName(),
                            trainNumber,
                            departureCity,
                            arrivalCity,
                            departureTime,
                            dateFormat.format(travelDate),
                            price),
                "确认订票",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // 获取或创建车次日程
                Long scheduleId = trainService.getScheduleId(trainId, travelDate);
                if (scheduleId == null) {
                    // 如果日程不存在，创建新的日程
                    Train train = trainService.getTrainById(trainId);
                    scheduleId = trainService.createSchedule(trainId, travelDate, train.getRemainingSeats());
                    if (scheduleId == null) {
                        throw new SQLException("创建车次日程失败");
                    }
                }
                
                // 创建订单
                OrderService orderService = new OrderService();
                Order order = orderService.createOrder(
                    currentUser.getUserId(),
                    trainId,
                    scheduleId,
                    selectedPassenger.getPassengerId(),
                    BigDecimal.valueOf(price)
                );
                
                if (order != null) {
                    // 更新用户余额显示
                    currentUser.setBalance(currentUser.getBalance().subtract(BigDecimal.valueOf(price)));
                    
                    JOptionPane.showMessageDialog(this,
                        String.format("订票成功！\n\n" +
                                    "订单号：%s\n" +
                                    "支付金额：%.2f 元\n" +
                                    "账户余额：%.2f 元\n\n" +
                                    "请在我的订单中查看详情。",
                                    order.getOrderNumber(),
                                    price,
                                    currentUser.getBalance().doubleValue()),
                        "订票成功",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // 刷新车票列表
                    loadTrains();
                    // 刷新主窗口的用户信息、订单、余额等
                    Window window = SwingUtilities.getWindowAncestor(this);
                    if (window instanceof UserMainFrame) {
                        ((UserMainFrame) window).refreshUserInfoAndPanels();
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "订票失败，请稍后重试！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "订票失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleWaitingList(int row) {
        String trainNumber = (String) tableModel.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this,
            "该车次目前已售罄，是否加入候补名单？\n" +
            "有票时将通过系统消息通知您。",
            "加入候补",
            JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            // TODO: 实现候补逻辑
            JOptionPane.showMessageDialog(this,
                "已成功加入候补名单！",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Passenger showPassengerSelectionDialog(List<Passenger> passengers) {
        JComboBox<String> passengerBox = new JComboBox<>();
        for (Passenger p : passengers) {
            passengerBox.addItem(p.getName() + " - " + p.getIdCardNumber());
        }

        int result = JOptionPane.showConfirmDialog(this,
            new Object[] {"请选择乘车人：", passengerBox},
            "选择乘车人",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int selectedIndex = passengerBox.getSelectedIndex();
            return passengers.get(selectedIndex);
        }
        return null;
    }

    private void openPassengerManagePanel() {
        Container parent = this.getParent();
        if (parent != null && parent.getLayout() instanceof CardLayout) {
            CardLayout layout = (CardLayout) parent.getLayout();
            layout.show(parent, "passengerManage");
        }
    }

    // 刷新列车数据
    public void refreshTrains() {
        loadTrains();
    }
} 