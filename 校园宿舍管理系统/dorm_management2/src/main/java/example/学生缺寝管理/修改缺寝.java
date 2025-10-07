package example.学生缺寝管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 修改缺寝 extends JFrame implements ActionListener {

    private JPanel panel;
    private JLabel recordIdLabel, studentIdLabel, absenceDateLabel;
    private JTextField recordIdTextField, studentIdTextField, absenceDateTextField;
    private JButton updateButton;

    public 修改缺寝() {
        setTitle("修改缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2));
        setContentPane(panel);

        recordIdLabel = new JLabel("记录ID:");
        panel.add(recordIdLabel);
        recordIdTextField = new JTextField();
        panel.add(recordIdTextField);

        studentIdLabel = new JLabel("学生ID:");
        panel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        panel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期:");
        panel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        panel.add(absenceDateTextField);

        updateButton = new JButton("修改");
        updateButton.addActionListener(this);
        panel.add(updateButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == updateButton) {
            int recordId = Integer.parseInt(recordIdTextField.getText());
            int studentId = Integer.parseInt(studentIdTextField.getText());
            String absenceDate = absenceDateTextField.getText();

            Absence record = new Absence();
            record.setId(recordId);
            record.setStudentId(studentId);
            record.setAbsenceDate(absenceDate);

            AbsenceDatabase absenceDatabase = new AbsenceDatabase();
            if (absenceDatabase.updateAbsenceRecord(recordId, studentId, absenceDate)) {
                JOptionPane.showMessageDialog(this, "修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

}
