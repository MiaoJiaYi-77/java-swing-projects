package ui.event;

import entity.Event;
import utils.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EventDialog extends JDialog {
    private JTextField nameField;
    private JComboBox<String> typeComboBox;
    private JComboBox<String> genderComboBox;
    private JTextArea descriptionArea;
    private JTextField dateField;
    private JTextField locationField;
    private JSpinner maxParticipantsSpinner;
    private JTextField recordHolderField;
    private JTextField recordField;
    private JComboBox<String> statusComboBox;
    
    private JButton confirmButton;
    private JButton cancelButton;
    
    private Event event;
    private boolean confirmed = false;
    private boolean isNewEvent;
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public EventDialog(Window owner, Event event, boolean isNewEvent) {
        super(owner, isNewEvent ? "添加项目" : "编辑项目", ModalityType.APPLICATION_MODAL);
        this.event = event;
        this.isNewEvent = isNewEvent;
        
        initComponents();
        setupLayout();
        bindData();
        
        setSize(500, 600);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void initComponents() {
        // 初始化各个输入控件
        nameField = new JTextField(20);
        
        String[] types = {"田赛", "径赛"};
        typeComboBox = new JComboBox<>(types);
        
        String[] genders = {"男子", "女子"};
        genderComboBox = new JComboBox<>(genders);
        
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        dateField = new JTextField(10);
        locationField = new JTextField(20);
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(10, 1, 100, 1);
        maxParticipantsSpinner = new JSpinner(spinnerModel);
        
        recordHolderField = new JTextField(20);
        recordField = new JTextField(10);
        
        String[] statuses = {"未开始", "报名中", "已结束"};
        statusComboBox = new JComboBox<>(statuses);
        
        // 初始化按钮
        confirmButton = new JButton("确定");
        cancelButton = new JButton("取消");
        
        // 添加按钮事件
        confirmButton.addActionListener(e -> {
            if (validateInput()) {
                updateEventFromForm();
                confirmed = true;
                dispose();
            }
        });
        
        cancelButton.addActionListener(e -> dispose());
    }

    private void setupLayout() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        
        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 添加表单项
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("项目名称:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("项目类型:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(typeComboBox, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("性别:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(genderComboBox, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("项目描述:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("比赛日期:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(dateField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("比赛地点:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(locationField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("人数上限:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(maxParticipantsSpinner, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 7;
        formPanel.add(new JLabel("记录保持者:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(recordHolderField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("记录:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(recordField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 9;
        formPanel.add(new JLabel("状态:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(statusComboBox, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        // 添加到内容面板
        contentPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 设置对话框内容
        setContentPane(contentPanel);
    }

    private void bindData() {
        if (!isNewEvent) {
            nameField.setText(event.getName());
            typeComboBox.setSelectedItem(event.getType());
            genderComboBox.setSelectedItem(event.getGender());
            descriptionArea.setText(event.getDescription());
            
            if (event.getEventDate() != null) {
                dateField.setText(dateFormat.format(event.getEventDate()));
            }
            
            locationField.setText(event.getLocation());
            maxParticipantsSpinner.setValue(event.getMaxParticipants());
            recordHolderField.setText(event.getRecordHolder());
            recordField.setText(event.getRecord());
            statusComboBox.setSelectedItem(event.getStatus());
        } else {
            // 设置默认值
            typeComboBox.setSelectedIndex(0);
            genderComboBox.setSelectedIndex(0);
            statusComboBox.setSelectedIndex(0);
            maxParticipantsSpinner.setValue(10);
        }
    }

    private boolean validateInput() {
        // 验证项目名称不能为空
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "项目名称不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }
        
        // 验证日期格式
        if (!dateField.getText().trim().isEmpty()) {
            try {
                dateFormat.parse(dateField.getText().trim());
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "日期格式不正确，请使用yyyy-MM-dd格式！", "输入错误", JOptionPane.ERROR_MESSAGE);
                dateField.requestFocus();
                return false;
            }
        }
        
        return true;
    }

    private void updateEventFromForm() {
        event.setName(nameField.getText().trim());
        event.setType((String) typeComboBox.getSelectedItem());
        event.setGender((String) genderComboBox.getSelectedItem());
        event.setDescription(descriptionArea.getText().trim());
        
        try {
            if (!dateField.getText().trim().isEmpty()) {
                event.setEventDate(dateFormat.parse(dateField.getText().trim()));
            }
        } catch (ParseException e) {
            // 这里不会发生，因为已经在validateInput中验证过了
        }
        
        event.setLocation(locationField.getText().trim());
        event.setMaxParticipants((int) maxParticipantsSpinner.getValue());
        event.setRecordHolder(recordHolderField.getText().trim());
        event.setRecord(recordField.getText().trim());
        event.setStatus((String) statusComboBox.getSelectedItem());
    }

    public boolean isConfirmed() {
        return confirmed;
    }
} 