package view.company;

import dao.CompanyDao;
import dao.impl.CompanyDaoImpl;
import entity.Company;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 企业信息管理面板
 */
public class CompanyInfoPanel extends JPanel {
    private Company company;
    private CompanyDao companyDao = new CompanyDaoImpl();
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JTextField addressField;
    private JTextField contactField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField websiteField;
    private JButton editButton;
    private JButton saveButton;
    
    public CompanyInfoPanel(Company company) {
        this.company = company;
        setLayout(new BorderLayout());
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("企业信息");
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
        nameField = new JTextField(company.getName(), 20);
        nameField.setEditable(false);
        formPanel.add(nameField, gbc);
        
        // 企业简介
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("企业简介:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        descriptionArea = new JTextArea(company.getDescription(), 5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setEditable(false);
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // 企业地址
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weighty = 0;
        formPanel.add(new JLabel("企业地址:"), gbc);
        
        gbc.gridx = 1;
        addressField = new JTextField(company.getAddress(), 20);
        addressField.setEditable(false);
        formPanel.add(addressField, gbc);
        
        // 联系人
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("联系人:"), gbc);
        
        gbc.gridx = 1;
        contactField = new JTextField(company.getContact(), 20);
        contactField.setEditable(false);
        formPanel.add(contactField, gbc);
        
        // 联系电话
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("联系电话:"), gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField(company.getPhone(), 20);
        phoneField.setEditable(false);
        formPanel.add(phoneField, gbc);
        
        // 电子邮箱
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("电子邮箱:"), gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField(company.getEmail(), 20);
        emailField.setEditable(false);
        formPanel.add(emailField, gbc);
        
        // 企业网站
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(new JLabel("企业网站:"), gbc);
        
        gbc.gridx = 1;
        websiteField = new JTextField(company.getWebsite(), 20);
        websiteField.setEditable(false);
        formPanel.add(websiteField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        
        // 编辑按钮
        editButton = new JButton("编辑");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setEditable(true);
            }
        });
        buttonPanel.add(editButton);
        
        // 保存按钮
        saveButton = new JButton("保存");
        saveButton.setEnabled(false);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveInfo();
            }
        });
        buttonPanel.add(saveButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 设置表单是否可编辑
     */
    private void setEditable(boolean editable) {
        descriptionArea.setEditable(editable);
        addressField.setEditable(editable);
        contactField.setEditable(editable);
        phoneField.setEditable(editable);
        emailField.setEditable(editable);
        websiteField.setEditable(editable);
        
        editButton.setEnabled(!editable);
        saveButton.setEnabled(editable);
    }
    
    /**
     * 保存企业信息
     */
    private void saveInfo() {
        company.setDescription(descriptionArea.getText().trim());
        company.setAddress(addressField.getText().trim());
        company.setContact(contactField.getText().trim());
        company.setPhone(phoneField.getText().trim());
        company.setEmail(emailField.getText().trim());
        company.setWebsite(websiteField.getText().trim());
        
        int result = companyDao.update(company);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            setEditable(false);
        } else {
            JOptionPane.showMessageDialog(this, "保存失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
} 