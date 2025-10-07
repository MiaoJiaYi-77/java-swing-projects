package com.trainticket.ui;

import com.trainticket.model.Train;
import com.trainticket.model.User;
import com.trainticket.service.TrainService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.math.BigDecimal;

public class TrainManagePanel extends JPanel {
    private User currentUser;
    private TrainService trainService;
    private JTable trainTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private SimpleDateFormat timeFormat;

    public TrainManagePanel(User user) {
        this.currentUser = user;
        this.trainService = new TrainService();
        this.timeFormat = new SimpleDateFormat("HH:mm:ss");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadTrains();
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("火车车次管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 搜索和按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("搜索");
        JButton addButton = new JButton("添加车次");
        JButton editButton = new JButton("编辑");
        JButton deleteButton = new JButton("删除");
        
        actionPanel.add(new JLabel("车次号："));
        actionPanel.add(searchField);
        actionPanel.add(searchButton);
        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        
        topPanel.add(actionPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"车次号", "出发站", "到达站", "发车时间", "到达时间", 
                              "票价", "总座位数", "剩余座位", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        trainTable = new JTable(tableModel);
        trainTable.setFillsViewportHeight(true);
        trainTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格列宽
        trainTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        trainTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        trainTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        trainTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        trainTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        trainTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        trainTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        trainTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        trainTable.getColumnModel().getColumn(8).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(trainTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听器
        searchButton.addActionListener(e -> searchTrains());
        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> editSelectedTrain());
        deleteButton.addActionListener(e -> deleteSelectedTrain());
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "添加车次", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField trainNumberField = new JTextField(20);
        JTextField departureCityField = new JTextField(20);
        JTextField arrivalCityField = new JTextField(20);
        JTextField departureTimeField = new JTextField("00:00:00", 20);
        JTextField arrivalTimeField = new JTextField("00:00:00", 20);
        JTextField priceField = new JTextField(20);
        JTextField totalSeatsField = new JTextField(20);
        
        // 添加输入字段
        addField(inputPanel, gbc, 0, "车次号：", trainNumberField);
        addField(inputPanel, gbc, 1, "出发站：", departureCityField);
        addField(inputPanel, gbc, 2, "到达站：", arrivalCityField);
        addField(inputPanel, gbc, 3, "发车时间：", departureTimeField);
        addField(inputPanel, gbc, 4, "到达时间：", arrivalTimeField);
        addField(inputPanel, gbc, 5, "票价：", priceField);
        addField(inputPanel, gbc, 6, "总座位数：", totalSeatsField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");

        confirmButton.addActionListener(e -> {
            if (!validateInputs(trainNumberField, departureCityField, arrivalCityField,
                              departureTimeField, arrivalTimeField, priceField, totalSeatsField)) {
                return;
            }

            try {
                Train train = new Train(
                    trainNumberField.getText().trim(),
                    1L, // TODO: 需要从数据库获取城市ID
                    2L, // TODO: 需要从数据库获取城市ID
                    Time.valueOf(departureTimeField.getText().trim()),
                    Time.valueOf(arrivalTimeField.getText().trim()),
                    new BigDecimal(priceField.getText().trim()),
                    Integer.parseInt(totalSeatsField.getText().trim())
                );
                
                if (trainService.addTrain(train) != null) {
                    loadTrains();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this,
                        "车次添加成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "车次号已存在！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "添加失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void editSelectedTrain() {
        int selectedRow = trainTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "请选择要编辑的车次！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Long trainId = (Long) trainTable.getValueAt(selectedRow, 9); // 隐藏列
            Train train = trainService.getTrainById(trainId);
            if (train == null) {
                JOptionPane.showMessageDialog(this,
                    "车次不存在！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            showEditDialog(train);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "获取车次信息失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditDialog(Train train) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "编辑车次", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField trainNumberField = new JTextField(train.getTrainNumber(), 20);
        JTextField departureCityField = new JTextField(train.getDepartureCityName(), 20);
        JTextField arrivalCityField = new JTextField(train.getArrivalCityName(), 20);
        JTextField departureTimeField = new JTextField(timeFormat.format(train.getDepartureTime()), 20);
        JTextField arrivalTimeField = new JTextField(timeFormat.format(train.getArrivalTime()), 20);
        JTextField priceField = new JTextField(train.getPrice().toString(), 20);
        JTextField totalSeatsField = new JTextField(String.valueOf(train.getTotalSeats()), 20);
        JTextField remainingSeatsField = new JTextField(String.valueOf(train.getRemainingSeats()), 20);
        
        // 添加输入字段
        addField(inputPanel, gbc, 0, "车次号：", trainNumberField);
        addField(inputPanel, gbc, 1, "出发站：", departureCityField);
        addField(inputPanel, gbc, 2, "到达站：", arrivalCityField);
        addField(inputPanel, gbc, 3, "发车时间：", departureTimeField);
        addField(inputPanel, gbc, 4, "到达时间：", arrivalTimeField);
        addField(inputPanel, gbc, 5, "票价：", priceField);
        addField(inputPanel, gbc, 6, "总座位数：", totalSeatsField);
        addField(inputPanel, gbc, 7, "剩余座位：", remainingSeatsField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");

        confirmButton.addActionListener(e -> {
            if (!validateInputs(trainNumberField, departureCityField, arrivalCityField,
                              departureTimeField, arrivalTimeField, priceField, totalSeatsField)) {
                return;
            }

            try {
                train.setTrainNumber(trainNumberField.getText().trim());
                // TODO: 需要从数据库获取城市ID
                train.setDepartureTime(Time.valueOf(departureTimeField.getText().trim()));
                train.setArrivalTime(Time.valueOf(arrivalTimeField.getText().trim()));
                train.setPrice(new BigDecimal(priceField.getText().trim()));
                train.setTotalSeats(Integer.parseInt(totalSeatsField.getText().trim()));
                train.setRemainingSeats(Integer.parseInt(remainingSeatsField.getText().trim()));
                
                if (trainService.updateTrain(train)) {
                    loadTrains();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this,
                        "车次信息更新成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "车次号已存在！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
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

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteSelectedTrain() {
        int selectedRow = trainTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "请选择要删除的车次！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除选中的车次吗？此操作不可恢复！",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Long trainId = (Long) trainTable.getValueAt(selectedRow, 9); // 隐藏列
                if (trainService.deleteTrain(trainId)) {
                    loadTrains();
                    JOptionPane.showMessageDialog(this,
                        "车次删除成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "删除失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchTrains() {
        String searchText = searchField.getText().trim();
        tableModel.setRowCount(0);
        
        try {
            List<Train> trains;
            if (searchText.isEmpty()) {
                trains = trainService.getAllTrains();
            } else {
                trains = trainService.searchTrains(searchText);
            }
            
            for (Train train : trains) {
                Object[] row = {
                    train.getTrainNumber(),
                    train.getDepartureCityName(),
                    train.getArrivalCityName(),
                    timeFormat.format(train.getDepartureTime()),
                    timeFormat.format(train.getArrivalTime()),
                    String.format("%.2f", train.getPrice()),
                    train.getTotalSeats(),
                    train.getRemainingSeats(),
                    train.getCreatedAt(),
                    train.getTrainId() // 隐藏列
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载车次数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTrains() {
        searchField.setText("");
        searchTrains();
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
    
    private boolean validateInputs(JTextField trainNumberField, JTextField departureCityField,
                                 JTextField arrivalCityField, JTextField departureTimeField,
                                 JTextField arrivalTimeField, JTextField priceField,
                                 JTextField totalSeatsField) {
        // 验证必填字段
        if (trainNumberField.getText().trim().isEmpty() ||
            departureCityField.getText().trim().isEmpty() ||
            arrivalCityField.getText().trim().isEmpty() ||
            departureTimeField.getText().trim().isEmpty() ||
            arrivalTimeField.getText().trim().isEmpty() ||
            priceField.getText().trim().isEmpty() ||
            totalSeatsField.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this,
                "所有字段都必须填写！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证时间格式
        try {
            Time.valueOf(departureTimeField.getText().trim());
            Time.valueOf(arrivalTimeField.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                "时间格式无效！请使用HH:mm:ss格式",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证数字字段
        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException("票价必须大于0");
            }
            
            int totalSeats = Integer.parseInt(totalSeatsField.getText().trim());
            if (totalSeats <= 0) {
                throw new NumberFormatException("座位数必须大于0");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "请输入有效的数字！\n" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
} 