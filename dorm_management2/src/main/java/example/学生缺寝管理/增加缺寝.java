package example.学生缺寝管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 增加缺寝 extends JFrame {

    // 定义界面组件
    private JPanel panel;
    private JLabel studentIdLabel;
    private JTextField studentIdTextField;
    private JLabel absenceDateLabel;
    private JTextField absenceDateTextField;
    private JButton addButton;

    public 增加缺寝() {
        setTitle("添加缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(new GridLayout(3, 2));

        studentIdLabel = new JLabel("学生ID:");
        panel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        panel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期（YYYY-MM-DD）:");
        panel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        panel.add(absenceDateTextField);

        addButton = new JButton("添加");
        panel.add(addButton);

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

