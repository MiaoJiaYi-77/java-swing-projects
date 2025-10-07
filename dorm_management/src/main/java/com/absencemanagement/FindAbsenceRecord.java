package com.absencemanagement;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FindAbsenceRecord extends JFrame {

    // 定义界面组件
    private JPanel mainPanel;
    private JLabel recordIdLabel;
    private JTextField recordIdTextField;
    private JButton findButton;

    public FindAbsenceRecord() {
        setTitle("查找缺勤记录");
        setSize(400, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(new GridLayout(2, 2));

        recordIdLabel = new JLabel("记录ID:");
        mainPanel.add(recordIdLabel);
        recordIdTextField = new JTextField();
        mainPanel.add(recordIdTextField);

        findButton = new JButton("查找");
        mainPanel.add(findButton);


        // 查找按钮点击事件监听器
        findButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 获取输入的记录ID
                int recordId = Integer.parseInt(recordIdTextField.getText());

                // 调用DAO层方法查找缺勤记录
                AbsenceRecordDAO absenceRecordDAO = new AbsenceRecordDAO();
                AbsenceRecord record = absenceRecordDAO.findAbsenceRecord(recordId);
                if (record != null) {
                    JOptionPane.showMessageDialog(null, "查找成功！\n缺勤记录信息：" + record.toString(), "成功", JOptionPane.INFORMATION_MESSAGE);
                    // 清空文本框
                    recordIdTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "查找失败！\n未找到该记录", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

