package com.absencemanagement;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UpdateAbsenceRecord extends JFrame {

    // 定义界面组件
    private JPanel mainPanel;
    private JLabel recordIdLabel;
    private JTextField recordIdTextField;
    private JLabel studentIdLabel;
    private JTextField studentIdTextField;
    private JLabel absenceDateLabel;
    private JTextField absenceDateTextField;
    private JButton updateButton;

    public UpdateAbsenceRecord() {
        setTitle("修改缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        mainPanel = new JPanel();
        setContentPane(mainPanel);
        mainPanel.setLayout(new GridLayout(4, 2));

        recordIdLabel = new JLabel("记录ID:");
        mainPanel.add(recordIdLabel);
        recordIdTextField = new JTextField();
        mainPanel.add(recordIdTextField);

        studentIdLabel = new JLabel("学生ID:");
        mainPanel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        mainPanel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期:");
        mainPanel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        mainPanel.add(absenceDateTextField);

        updateButton = new JButton("修改");
        mainPanel.add(updateButton);

        // 修改按钮点击事件监听器
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 获取输入的记录ID、学生ID和缺勤日期
                int recordId = Integer.parseInt(recordIdTextField.getText());
                int studentId = Integer.parseInt(studentIdTextField.getText());
                String absenceDate = absenceDateTextField.getText();

                // 创建AbsenceRecord对象
                AbsenceRecord record = new AbsenceRecord();
                record.setId(recordId);
                record.setStudentId(studentId);
                record.setAbsenceDate(absenceDate);

                // 调用DAO层方法更新缺勤记录
                AbsenceRecordDAO absenceRecordDAO = new AbsenceRecordDAO();
                if (absenceRecordDAO.updateAbsenceRecord(recordId, studentId, absenceDate)) {
                    JOptionPane.showMessageDialog(null, "修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    // 清空文本框
                    recordIdTextField.setText("");
                    studentIdTextField.setText("");
                    absenceDateTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

