package absence;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddAbsence extends JFrame {

    // 定义界面组件
    private JPanel panel;
    private JLabel studentIdLabel;
    private JTextField studentIdTextField;
    private JLabel absenceDateLabel;
    private JTextField absenceDateTextField;
    private JButton addButton;

    public AddAbsence() {
        setTitle("添加缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel(new BorderLayout());
        setContentPane(panel);

        // 上方面板用于放置标签和文本框
        JPanel inputPanel = new JPanel(new GridLayout(2, 2));
        studentIdLabel = new JLabel("学生ID:");
        inputPanel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        inputPanel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期（YYYY-MM-DD）:");
        inputPanel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        inputPanel.add(absenceDateTextField);

        panel.add(inputPanel, BorderLayout.CENTER);

        // 下方面板用于放置按钮
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加");
        buttonPanel.add(addButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int studentId = Integer.parseInt(studentIdTextField.getText());
                String absenceDate = absenceDateTextField.getText();

                Absence record = new Absence();
                record.setStudentId(studentId);
                record.setAbsenceDate(absenceDate);

                AbsenceDatabase absenceDatabase = new AbsenceDatabase();
                if (absenceDatabase.addAbsenceRecord(studentId, absenceDate)) {
                    JOptionPane.showMessageDialog(null, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);

                    studentIdTextField.setText("");
                    absenceDateTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

