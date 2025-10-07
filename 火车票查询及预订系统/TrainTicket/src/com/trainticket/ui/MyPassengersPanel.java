package com.trainticket.ui;

import com.trainticket.model.User;
import com.trainticket.model.Passenger;
import com.trainticket.service.PassengerService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class MyPassengersPanel extends JPanel {
    private User currentUser;
    private PassengerService passengerService;
    private JTable passengerTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;
    private PassengerManagePanel passengerManagePanel;

    public MyPassengersPanel(User user) {
        this.currentUser = user;
        this.passengerService = new PassengerService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.passengerManagePanel = new PassengerManagePanel(user);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadPassengerData();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("我的乘客");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加乘客");
        JButton deleteButton = new JButton("删除");
        JButton viewButton = new JButton("查看详情");
        
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"姓名", "身份证号", "添加时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        passengerTable = new JTable(tableModel);
        passengerTable.setFillsViewportHeight(true);
        passengerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        passengerTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        passengerTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        passengerTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        passengerTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(passengerTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听器
        addButton.addActionListener(e -> {
            passengerManagePanel.showAddDialog();
            loadPassengerData(); // 刷新数据
        });
        
        deleteButton.addActionListener(e -> deleteSelectedPassenger());
        viewButton.addActionListener(e -> viewPassengerDetails());
    }

    private void deleteSelectedPassenger() {
        int selectedRow = passengerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "请选择要删除的乘客！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除选中的乘客吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Long passengerId = (Long) tableModel.getValueAt(selectedRow, 4); // 隐藏列
                if (passengerService.deletePassenger(passengerId)) {
                    loadPassengerData();
                    JOptionPane.showMessageDialog(this,
                        "乘客删除成功！",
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

    private void viewPassengerDetails() {
        int selectedRow = passengerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "请选择要查看的乘客！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = (String) tableModel.getValueAt(selectedRow, 0);
        String idCard = (String) tableModel.getValueAt(selectedRow, 1);
        Long passengerId = (Long) tableModel.getValueAt(selectedRow, 4);
        
        try {
            Passenger passenger = passengerService.getPassengerById(passengerId);
            if (passenger != null) {
                showPassengerDetailsDialog(passenger);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "获取乘客信息失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPassengerDetailsDialog(Passenger passenger) {
        JDialog detailDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
                "乘客详情", true);
        detailDialog.setSize(400, 500);
        detailDialog.setLocationRelativeTo(this);
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.add(new JLabel("姓名："));
        infoPanel.add(new JLabel(passenger.getName()));
        infoPanel.add(new JLabel("身份证号："));
        infoPanel.add(new JLabel(passenger.getIdCardNumber()));
        infoPanel.add(new JLabel("添加时间："));
        infoPanel.add(new JLabel(dateFormat.format(passenger.getCreatedAt())));
        infoPanel.add(new JLabel("最后更新："));
        infoPanel.add(new JLabel(dateFormat.format(passenger.getUpdatedAt())));
        
        // 身份证照片面板
        JPanel photoPanel = new JPanel(new BorderLayout());
        photoPanel.setBorder(BorderFactory.createTitledBorder("身份证照片"));
        
        if (passenger.getIdCardPhoto() != null) {
            ImageIcon icon = new ImageIcon(passenger.getIdCardPhoto());
            Image image = icon.getImage().getScaledInstance(300, 200, Image.SCALE_SMOOTH);
            JLabel photoLabel = new JLabel(new ImageIcon(image));
            photoPanel.add(photoLabel, BorderLayout.CENTER);
        } else {
            photoPanel.add(new JLabel("暂无照片"), BorderLayout.CENTER);
        }
        
        contentPanel.add(infoPanel, BorderLayout.NORTH);
        contentPanel.add(photoPanel, BorderLayout.CENTER);
        
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> detailDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        detailDialog.add(contentPanel);
        detailDialog.setVisible(true);
    }

    private void loadPassengerData() {
        tableModel.setRowCount(0);
        
        try {
            List<Passenger> passengers = passengerService.getPassengersByUserId(currentUser.getUserId());
            for (Passenger passenger : passengers) {
                Object[] row = {
                    passenger.getName(),
                    passenger.getIdCardNumber(),
                    dateFormat.format(passenger.getCreatedAt()),
                    "删除",
                    passenger.getPassengerId() // 隐藏列
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载乘客数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 