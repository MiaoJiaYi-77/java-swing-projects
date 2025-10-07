package view;

import entity.Internship;
import utils.InternshipManager;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class InternshipPublishView extends JFrame {
    private final Integer companyId;
    private final String companyName;
    
    private JTextField positionField;
    private JTextArea requirementsArea;
    private JTextField quotaField;
    private JTextField deadlineField;
    private JButton publishButton;
    private JButton cancelButton;
    
    public InternshipPublishView(Integer companyId, String companyName) {
        this.companyId = companyId;
        this.companyName = companyName;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("发布实习职位");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 企业名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("企业名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel companyNameLabel = new JLabel(companyName);
        mainPanel.add(companyNameLabel, gbc);
        
        // 职位名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("职位名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        positionField = new JTextField(20);
        mainPanel.add(positionField, gbc);
        
        // 招聘要求
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("招聘要求:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        requirementsArea = new JTextArea(5, 20);
        requirementsArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(requirementsArea);
        mainPanel.add(scrollPane, gbc);
        
        // 招聘人数
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("招聘人数:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        quotaField = new JTextField(10);
        mainPanel.add(quotaField, gbc);
        
        // 截止日期
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("截止日期 (yyyy-MM-dd):"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        deadlineField = new JTextField(10);
        mainPanel.add(deadlineField, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        publishButton = new JButton("发布");
        cancelButton = new JButton("取消");
        buttonPanel.add(publishButton);
        buttonPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加事件监听
        setupListeners();
    }
    
    private void setupListeners() {
        // 发布按钮事件
        publishButton.addActionListener(e -> {
            if (validateInputs()) {
                try {
                    // 获取输入数据
                    String position = positionField.getText().trim();
                    String requirements = requirementsArea.getText().trim();
                    int quota = Integer.parseInt(quotaField.getText().trim());
                    
                    // 解析日期
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    Date deadline = dateFormat.parse(deadlineField.getText().trim());
                    
                    // 创建实习职位对象
                    Internship internship = new Internship(companyId, position, requirements, quota, new Date(), deadline, "开放");
                    
                    // 保存到数据库
                    boolean success = InternshipManager.publishInternship(internship);
                    
                    if (success) {
                        JOptionPane.showMessageDialog(this, "实习职位发布成功！");
                        dispose(); // 关闭窗口
                    } else {
                        JOptionPane.showMessageDialog(this, "发布失败，请稍后重试！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(this, "日期格式错误，请使用 yyyy-MM-dd 格式！", "错误", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "招聘人数必须是整数！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(e -> dispose());
    }
    
    private boolean validateInputs() {
        // 验证职位名称
        if (positionField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入职位名称！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证招聘要求
        if (requirementsArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入招聘要求！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证招聘人数
        try {
            int quota = Integer.parseInt(quotaField.getText().trim());
            if (quota <= 0) {
                JOptionPane.showMessageDialog(this, "招聘人数必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "招聘人数必须是整数！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 验证截止日期
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            dateFormat.setLenient(false);
            Date deadline = dateFormat.parse(deadlineField.getText().trim());
            
            // 检查截止日期是否在当前日期之后
            if (deadline.before(new Date())) {
                JOptionPane.showMessageDialog(this, "截止日期必须在当前日期之后！", "错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "日期格式错误，请使用 yyyy-MM-dd 格式！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    public static void main(String[] args) {
        // 测试用例
        SwingUtilities.invokeLater(() -> {
            InternshipPublishView view = new InternshipPublishView(1, "测试企业");
            view.setVisible(true);
        });
    }
}