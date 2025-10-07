package com.trainticket.ui;

import com.trainticket.model.Passenger;
import com.trainticket.model.User;
import com.trainticket.service.PassengerService;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PassengerManagePanel extends JPanel {
    private User currentUser;
    private PassengerService passengerService;
    private JTable passengerTable;
    private DefaultTableModel tableModel;
    private SimpleDateFormat dateFormat;
    private JLabel photoLabel;
    private String selectedPhotoPath;
    private JTextField searchField;
    private Timer autoRefreshTimer;
    private static final int REFRESH_INTERVAL = 10000; // 10秒刷新一次
    private JLabel refreshStatusLabel;

    public PassengerManagePanel(User user) {
        this.currentUser = user;
        this.passengerService = new PassengerService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        setupAutoRefresh();
        loadPassengers();
    }

    private void setupAutoRefresh() {
        if (autoRefreshTimer != null && autoRefreshTimer.isRunning()) {
            autoRefreshTimer.stop();
        }
        autoRefreshTimer = new Timer(REFRESH_INTERVAL, e -> loadPassengers());
        autoRefreshTimer.start();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (autoRefreshTimer != null && autoRefreshTimer.isRunning()) {
            autoRefreshTimer.stop();
        }
    }

    private void initComponents() {
        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel("乘客管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // 搜索和操作面板
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        JButton refreshButton = new JButton("刷新");
        JButton addButton = new JButton("添加乘客");
        
        controlPanel.add(new JLabel("搜索："));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);
        controlPanel.add(refreshButton);
        controlPanel.add(addButton);
        
        topPanel.add(controlPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"姓名", "身份证号", "所属用户", "添加时间", "操作", "passengerId"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // 只允许编辑操作列
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) { // passengerId列
                    return Long.class;
                }
                return String.class;
            }
        };
        
        passengerTable = new JTable(tableModel);
        passengerTable.setFillsViewportHeight(true);
        passengerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        passengerTable.setRowHeight(30);
        
        // 设置表格列宽和隐藏passengerId列
        passengerTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        passengerTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        passengerTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        passengerTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        passengerTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        passengerTable.getColumnModel().getColumn(5).setMinWidth(0);
        passengerTable.getColumnModel().getColumn(5).setMaxWidth(0);
        passengerTable.getColumnModel().getColumn(5).setWidth(0);
        
        // 设置操作列的渲染器
        passengerTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        passengerTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(passengerTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加事件监听器
        searchButton.addActionListener(e -> searchPassengers());
        refreshButton.addActionListener(e -> {
            loadPassengers();
            refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
        });
        addButton.addActionListener(e -> showAddDialog());

        // 添加刷新状态标签
        refreshStatusLabel = new JLabel("自动刷新已开启");
        refreshStatusLabel.setForeground(Color.GRAY);
        add(refreshStatusLabel, BorderLayout.SOUTH);
    }

    public void showAddDialog() {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "添加乘客", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField nameField = new JTextField(20);
        JTextField idCardField = new JTextField(20);
        
        // 添加输入字段
        addField(inputPanel, gbc, 0, "姓名：", nameField);
        addField(inputPanel, gbc, 1, "身份证号：", idCardField);
        
        // 添加照片预览区域
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(300, 200));
        photoLabel.setBorder(BorderFactory.createEtchedBorder());
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        inputPanel.add(photoLabel, gbc);
        
        // 添加上传按钮
        gbc.gridy = 3;
        JButton uploadButton = new JButton("上传身份证照片");
        inputPanel.add(uploadButton, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");

        // 上传按钮事件
        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png"));
            
            if (fileChooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                selectedPhotoPath = selectedFile.getAbsolutePath();
                
                // 显示预览图
                ImageIcon icon = new ImageIcon(selectedPhotoPath);
                Image image = icon.getImage().getScaledInstance(300, 200, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(image));
            }
        });

        // 确认按钮事件
        confirmButton.addActionListener(e -> {
            if (!validateInputs(nameField, idCardField)) {
                return;
            }
            
            if (selectedPhotoPath == null) {
                JOptionPane.showMessageDialog(dialog,
                    "请上传身份证照片！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 复制照片到应用目录
                String fileName = System.currentTimeMillis() + "_" + 
                                new File(selectedPhotoPath).getName();
                Path targetPath = Paths.get("static", "uploads", "id_cards", fileName);
                Files.createDirectories(targetPath.getParent());
                Files.copy(Paths.get(selectedPhotoPath), targetPath, 
                          StandardCopyOption.REPLACE_EXISTING);
                
                // 创建乘客对象
                Passenger passenger = new Passenger(
                    currentUser.getUserId(),
                    nameField.getText().trim(),
                    idCardField.getText().trim(),
                    "/uploads/id_cards/" + fileName
                );
                
                // 保存到数据库
                if (passengerService.addPassenger(passenger) != null) {
                    loadPassengers();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this,
                        "乘客添加成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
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

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private boolean validateInputs(JTextField nameField, JTextField idCardField) {
        String name = nameField.getText().trim();
        String idCard = idCardField.getText().trim();
        
        if (name.isEmpty() || idCard.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "所有字段都必须填写！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证身份证号格式（简单验证）
        if (!idCard.matches("^\\d{17}[0-9X]$")) {
            JOptionPane.showMessageDialog(this,
                "请输入有效的18位身份证号！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void searchPassengers() {
        String searchText = searchField.getText().trim().toLowerCase();
        if (searchText.isEmpty()) {
            loadPassengers();
            return;
        }

        try {
            List<Passenger> allPassengers = currentUser.isAdmin() ? 
                passengerService.getAllPassengers() : 
                passengerService.getPassengersByUserId(currentUser.getUserId());
            
            tableModel.setRowCount(0);
            for (Passenger passenger : allPassengers) {
                if (passenger.getName().toLowerCase().contains(searchText) ||
                    passenger.getIdCardNumber().toLowerCase().contains(searchText) ||
                    passenger.getUsername().toLowerCase().contains(searchText)) {
                    
                    addPassengerToTable(passenger);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "搜索乘客失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadPassengers() {
        tableModel.setRowCount(0);
        try {
            List<Passenger> passengers = currentUser.isAdmin() ? 
                passengerService.getAllPassengers() : 
                passengerService.getPassengersByUserId(currentUser.getUserId());
            
            for (Passenger passenger : passengers) {
                addPassengerToTable(passenger);
            }
            
            // 更新刷新状态
            if (refreshStatusLabel != null) {
                refreshStatusLabel.setText("最后刷新时间: " + dateFormat.format(new Date()));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "加载乘客数据失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addPassengerToTable(Passenger passenger) {
        Object[] row = {
            passenger.getName(),
            passenger.getIdCardNumber(),
            passenger.getUsername(),
            dateFormat.format(passenger.getCreatedAt()),
            "查看详情",
            passenger.getPassengerId() // 隐藏列
        };
        tableModel.addRow(row);
    }

    private void showPassengerDetails(int row) {
        try {
            // 获取选中行的passengerId
            Long passengerId = (Long) tableModel.getValueAt(row, 5);
            if (passengerId == null) {
                JOptionPane.showMessageDialog(this,
                    "无法获取乘客ID",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            Passenger passenger = passengerService.getPassengerById(passengerId);
            
            if (passenger == null) {
                JOptionPane.showMessageDialog(this,
                    "未找到乘客信息",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 创建详情对话框
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "乘客详情", true);
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(this);

            // 创建信息面板
            JPanel infoPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(5, 5, 5, 5);

            // 添加字段
            int fieldRow = 0;
            JLabel nameLabel = new JLabel(passenger.getName());
            JLabel idCardLabel = new JLabel(passenger.getIdCardNumber());
            JLabel usernameLabel = new JLabel(passenger.getUsername());
            JLabel createdAtLabel = new JLabel(dateFormat.format(passenger.getCreatedAt()));
            JLabel updatedAtLabel = new JLabel(dateFormat.format(passenger.getUpdatedAt()));
            
            addField(infoPanel, gbc, fieldRow++, "姓名：", nameLabel);
            addField(infoPanel, gbc, fieldRow++, "身份证号：", idCardLabel);
            addField(infoPanel, gbc, fieldRow++, "所属用户：", usernameLabel);
            addField(infoPanel, gbc, fieldRow++, "添加时间：", createdAtLabel);
            addField(infoPanel, gbc, fieldRow++, "最后更新：", updatedAtLabel);

            // 添加按钮
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton closeButton = new JButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);

            // 编辑按钮
            JButton editButton = new JButton("编辑");
            editButton.addActionListener(e -> {
                dialog.dispose();
                showEditPassengerDialog(passenger);
            });
            buttonPanel.add(editButton);

            // 如果是管理员，添加删除按钮
            if (currentUser.isAdmin()) {
                JButton deleteButton = new JButton("删除");
                deleteButton.addActionListener(e -> {
                    if (deletePassenger(passengerId)) {
                        dialog.dispose();
                        loadPassengers();
                    }
                });
                buttonPanel.add(deleteButton);
            }

            dialog.add(infoPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "获取乘客详情失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean deletePassenger(Long passengerId) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除这个乘客吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (passengerService.deletePassenger(passengerId)) {
                    JOptionPane.showMessageDialog(this,
                        "乘客删除成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                    return true;
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "删除失败：" + ex.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
        return false;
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
                int row = passengerTable.getSelectedRow();
                if (row != -1) {
                    showPassengerDetails(row);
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

    // 新增编辑弹窗方法
    private void showEditPassengerDialog(Passenger passenger) {
        JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "编辑乘客", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = new JTextField(passenger.getName(), 20);
        JTextField idCardField = new JTextField(passenger.getIdCardNumber(), 20);

        addField(inputPanel, gbc, 0, "姓名：", nameField);
        addField(inputPanel, gbc, 1, "身份证号：", idCardField);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel editPhotoLabel = new JLabel();
        editPhotoLabel.setPreferredSize(new Dimension(300, 200));
        editPhotoLabel.setBorder(BorderFactory.createEtchedBorder());
        editPhotoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        if (passenger.getIdCardPhoto() != null && !passenger.getIdCardPhoto().isEmpty()) {
            File photoFile = new File("static" + passenger.getIdCardPhoto());
            if (photoFile.exists()) {
                ImageIcon icon = new ImageIcon(photoFile.getAbsolutePath());
                Image image = icon.getImage().getScaledInstance(300, 200, Image.SCALE_SMOOTH);
                editPhotoLabel.setIcon(new ImageIcon(image));
            }
        }
        inputPanel.add(editPhotoLabel, gbc);

        gbc.gridy = 3;
        JButton uploadButton = new JButton("上传新身份证照片");
        inputPanel.add(uploadButton, gbc);

        final String[] newPhotoPath = {passenger.getIdCardPhoto()};
        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png"));
            if (fileChooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                newPhotoPath[0] = selectedFile.getAbsolutePath();
                ImageIcon icon = new ImageIcon(newPhotoPath[0]);
                Image image = icon.getImage().getScaledInstance(300, 200, Image.SCALE_SMOOTH);
                editPhotoLabel.setIcon(new ImageIcon(image));
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            if (!validateInputs(nameField, idCardField)) {
                return;
            }
            try {
                String fileName = null;
                String targetPathStr = newPhotoPath[0];
                if (!newPhotoPath[0].equals(passenger.getIdCardPhoto())) {
                    fileName = System.currentTimeMillis() + "_" + new File(newPhotoPath[0]).getName();
                    Path targetPath = Paths.get("static", "uploads", "id_cards", fileName);
                    Files.createDirectories(targetPath.getParent());
                    Files.copy(Paths.get(newPhotoPath[0]), targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    targetPathStr = "/uploads/id_cards/" + fileName;
                }
                passenger.setName(nameField.getText().trim());
                passenger.setIdCardNumber(idCardField.getText().trim());
                passenger.setIdCardPhoto(targetPathStr);
                if (passengerService.updatePassenger(passenger)) {
                    loadPassengers();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "乘客信息更新成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "更新失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
} 