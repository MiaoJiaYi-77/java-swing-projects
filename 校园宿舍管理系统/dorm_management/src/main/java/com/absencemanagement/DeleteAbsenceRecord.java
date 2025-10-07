package com.absencemanagement;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteAbsenceRecord extends JFrame {

    // 定义界面组件
    private JPanel mainPanel;
    private JLabel recordIdLabel;
    private JTextField recordIdTextField;
    private JButton deleteButton;

    public DeleteAbsenceRecord() {
        setTitle("删除缺勤记录");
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

        deleteButton = new JButton("删除");
        mainPanel.add(deleteButton);

        // 删除按钮点击事件监听器
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 获取输入的记录ID
                int recordId = Integer.parseInt(recordIdTextField.getText());

                // 调用DAO层方法删除缺勤记录
                AbsenceRecordDAO absenceRecordDAO = new AbsenceRecordDAO();
                if (absenceRecordDAO.deleteAbsenceRecord(recordId)) {
                    JOptionPane.showMessageDialog(null, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    // 清空文本框
                    recordIdTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

