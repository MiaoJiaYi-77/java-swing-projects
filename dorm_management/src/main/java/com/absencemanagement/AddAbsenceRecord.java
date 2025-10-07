package com.absencemanagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddAbsenceRecord extends JFrame {

    // 定义界面组件
    private JPanel mainPanel;
    private JLabel studentIdLabel;
    private JTextField studentIdTextField;
    private JLabel absenceDateLabel;
    private JTextField absenceDateTextField;
    private JButton addButton;

    public AddAbsenceRecord() {
        setTitle("添加缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // 关闭当前窗口而不是整个应用程序
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(new GridLayout(3, 2));

        studentIdLabel = new JLabel("学生ID:");
        mainPanel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        mainPanel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期（YYYY-MM-DD）:");
        mainPanel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        mainPanel.add(absenceDateTextField);

        addButton = new JButton("添加");
        mainPanel.add(addButton);

        // 添加按钮点击事件监听器
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 获取输入的学生ID和缺勤日期
                int studentId = Integer.parseInt(studentIdTextField.getText());
                String absenceDate = absenceDateTextField.getText();

                // 创建AbsenceRecord对象
                AbsenceRecord record = new AbsenceRecord();
                record.setStudentId(studentId);
                record.setAbsenceDate(absenceDate);

                // 调用DAO层方法添加缺勤记录
                AbsenceRecordDAO absenceRecordDAO = new AbsenceRecordDAO();
                if (absenceRecordDAO.addAbsenceRecord(studentId, absenceDate)) {
                    JOptionPane.showMessageDialog(null, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    // 清空文本框
                    studentIdTextField.setText("");
                    absenceDateTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

