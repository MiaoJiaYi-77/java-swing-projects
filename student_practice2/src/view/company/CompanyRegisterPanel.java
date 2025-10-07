package view.company;

import dao.CompanyDao;
import dao.impl.CompanyDaoImpl;
import entity.Company;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 企业注册面板
 */
public class CompanyRegisterPanel extends JPanel {
    private int userId;
    private CompanyDao companyDao = new CompanyDaoImpl();
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JTextField addressField;
    private JTextField contactField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField websiteField;
    private JButton registerButton;
    private JButton cancelButton;
    
    // 回调接口，用于通知注册结果
    private CompanyRegisterCallback callback;
    
    public interface CompanyRegisterCallback {
        void onRegisterSuccess(Company company);
        void onRegisterCancel();
    }
    
    public CompanyRegisterPanel(int userId, CompanyRegisterCallback callback) {
        this.userId = userId;
        this.callback = callback;
        
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("企业信息注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 企业名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("企业名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);
        
        // 企业简介
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("企业简介:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 企业地址
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weighty = 0;
        formPanel.add(new JLabel("企业地址:"), gbc);
        
        gbc.gridx = 1;
        addressField = new JTextField(20);
        formPanel.add(addressField, gbc);
        
        // 联系人
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("联系人:"), gbc);
        
        gbc.gridx = 1;
        contactField = new JTextField(20);
        formPanel.add(contactField, gbc);
        
        // 联系电话
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("联系电话:"), gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);
        
        // 电子邮箱
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("电子邮箱:"), gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);
        
        // 企业网站
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(new JLabel("企业网站:"), gbc);
        
        gbc.gridx = 1;
        websiteField = new JTextField(20);
        formPanel.add(websiteField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 注册按钮
        registerButton = new JButton("注册");
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerCompany();
            }
        });
        buttonPanel.add(registerButton);
        
        // 取消按钮
        cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (callback != null) {
                    callback.onRegisterCancel();
                }
            }
        });
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 注册企业
     */
    private void registerCompany() {
        // 验证表单
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入企业名称", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (contactField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入联系人", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入联系电话", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建企业对象
        Company company = new Company();
        company.setUserId(userId);
        company.setName(nameField.getText().trim());
        company.setDescription(descriptionArea.getText().trim());
        company.setAddress(addressField.getText().trim());
        company.setContact(contactField.getText().trim());
        company.setPhone(phoneField.getText().trim());
        company.setEmail(emailField.getText().trim());
        company.setWebsite(websiteField.getText().trim());
        
        // 保存企业信息
        int result = companyDao.add(company);
        if (result > 0) {
            company.setId(result);
            JOptionPane.showMessageDialog(this, "企业信息注册成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            
            if (callback != null) {
                callback.onRegisterSuccess(company);
            }
        } else {
            JOptionPane.showMessageDialog(this, "企业信息注册失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 