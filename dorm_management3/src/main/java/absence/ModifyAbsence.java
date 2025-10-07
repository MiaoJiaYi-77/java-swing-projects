package absence;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ModifyAbsence extends JFrame implements ActionListener {

    private JPanel panel;
    private JLabel recordIdLabel, studentIdLabel, absenceDateLabel;
    private JTextField recordIdTextField, studentIdTextField, absenceDateTextField;
    private JButton updateButton;

    public ModifyAbsence() {
        setTitle("修改缺勤记录");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new BorderLayout()); // 设置为边界布局
        setContentPane(panel);

        // 创建一个面板用于存放上部的标签和文本框
        JPanel topPanel = new JPanel(new GridLayout(3, 2));

        recordIdLabel = new JLabel("记录ID:");
        topPanel.add(recordIdLabel);
        recordIdTextField = new JTextField();
        topPanel.add(recordIdTextField);

        studentIdLabel = new JLabel("学生ID:");
        topPanel.add(studentIdLabel);
        studentIdTextField = new JTextField();
        topPanel.add(studentIdTextField);

        absenceDateLabel = new JLabel("缺勤日期:");
        topPanel.add(absenceDateLabel);
        absenceDateTextField = new JTextField();
        topPanel.add(absenceDateTextField);

        // 将topPanel添加到边界布局的上方
        panel.add(topPanel, BorderLayout.NORTH);

        // 创建一个面板用于存放修改按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        updateButton = new JButton("修改");
        updateButton.addActionListener(this);
        buttonPanel.add(updateButton);

        // 将buttonPanel添加到边界布局的中央
        panel.add(buttonPanel, BorderLayout.CENTER);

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
