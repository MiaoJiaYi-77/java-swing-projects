package com.trainticket.ui;

import com.trainticket.model.User;
import com.trainticket.model.Passenger;
import com.trainticket.service.PassengerService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PassengerDialog extends JDialog {
    private User currentUser;
    private PassengerService passengerService;
    private JTextField nameField;
    private JTextField idCardField;
    private boolean confirmed;

    public PassengerDialog(Window owner, User user) {
        super(owner, "添加乘客", ModalityType.APPLICATION_MODAL);
        this.currentUser = user;
        this.passengerService = new PassengerService();
        this.confirmed = false;
        
        setSize(400, 300);
        setLocationRelativeTo(owner);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // 创建输入面板
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 添加标题
        JLabel titleLabel = new JLabel("添加乘客信息", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        inputPanel.add(titleLabel, gbc);
        
        // 添加姓名输入
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        inputPanel.add(new JLabel("姓名："), gbc);
        
        nameField = new JTextField(20);
        gbc.gridx = 1;
        inputPanel.add(nameField, gbc);
        
        // 添加身份证号输入
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(new JLabel("身份证号："), gbc);
        
        idCardField = new JTextField(20);
        gbc.gridx = 1;
        inputPanel.add(idCardField, gbc);
        
        // 添加提示信息
        JLabel noteLabel = new JLabel("<html><font color='gray'>注：请确保身份证号码正确，购票时需要核验</font></html>");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        inputPanel.add(noteLabel, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton confirmButton = new JButton("确认");
        JButton cancelButton = new JButton("取消");
        
        confirmButton.setPreferredSize(new Dimension(80, 30));
        cancelButton.setPreferredSize(new Dimension(80, 30));
        
        confirmButton.setBackground(new Color(65, 105, 225));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        
        confirmButton.addActionListener(e -> handleConfirm());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        // 添加到主面板
        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 设置默认按钮
        getRootPane().setDefaultButton(confirmButton);
    }

    private void handleConfirm() {
        String name = nameField.getText().trim();
        String idCard = idCardField.getText().trim();
        
        // 验证输入
        if (name.isEmpty() || idCard.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "请填写完整信息！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证身份证号格式
        if (!isValidIdCard(idCard)) {
            JOptionPane.showMessageDialog(this,
                "身份证号格式不正确！",
                "错误",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // 创建乘客对象
            Passenger passenger = new Passenger();
            passenger.setUserId(currentUser.getUserId());
            passenger.setName(name);
            passenger.setIdCardNumber(idCard);
            
            // 保存乘客信息
            Passenger savedPassenger = passengerService.addPassenger(passenger);
            if (savedPassenger != null) {
                confirmed = true;
                JOptionPane.showMessageDialog(this,
                    "乘客添加成功！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "该身份证号已存在！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "添加失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean isValidIdCard(String idCard) {
        // 简单的身份证号验证：18位数字，最后一位可能是X
        return idCard.matches("\\d{17}[0-9X]");
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
} 