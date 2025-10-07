package com.trainticket.ui;

import com.trainticket.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

public class UserProfilePanel extends JPanel {
    private User currentUser;
    private JLabel balanceLabel;
    private JLabel pointsLabel;
    private JButton rechargeButton;

    public UserProfilePanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // 创建顶部标题
        JLabel titleLabel = new JLabel("账户信息");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 用户基本信息
        addInfoField(infoPanel, gbc, 0, "用户名：", currentUser.getUsername());

        // 账户余额
        gbc.gridy = 1;
        gbc.gridx = 0;
        infoPanel.add(new JLabel("账户余额："), gbc);
        
        gbc.gridx = 1;
        balanceLabel = new JLabel(String.format("%.2f 元", currentUser.getBalance()));
        infoPanel.add(balanceLabel, gbc);
        
        gbc.gridx = 2;
        rechargeButton = new JButton("充值");
        infoPanel.add(rechargeButton, gbc);

        // 会员积分
        gbc.gridy = 2;
        gbc.gridx = 0;
        infoPanel.add(new JLabel("会员积分："), gbc);
        
        gbc.gridx = 1;
        pointsLabel = new JLabel(String.valueOf(currentUser.getPoints()));
        infoPanel.add(pointsLabel, gbc);

        add(infoPanel, BorderLayout.CENTER);

        // 添加充值按钮事件
        rechargeButton.addActionListener(e -> showRechargeDialog());
    }

    private void addInfoField(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(value), gbc);
    }

    private void showRechargeDialog() {
        String input = JOptionPane.showInputDialog(this,
                "请输入充值金额：",
                "账户充值",
                JOptionPane.PLAIN_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(input);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "请输入大于0的金额！",
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // TODO: 调用服务层方法进行充值
                BigDecimal amountToAdd = BigDecimal.valueOf(amount);
                currentUser.setBalance(currentUser.getBalance().add(amountToAdd));
                balanceLabel.setText(String.format("%.2f 元", currentUser.getBalance()));
                
                JOptionPane.showMessageDialog(this,
                        "充值成功！",
                        "提示",
                        JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "请输入有效的金额！",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateUserInfo() {
        // TODO: 从数据库重新加载用户信息
        balanceLabel.setText(String.format("%.2f 元", currentUser.getBalance()));
        pointsLabel.setText(String.valueOf(currentUser.getPoints()));
    }
} 