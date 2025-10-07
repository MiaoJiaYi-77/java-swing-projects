package example.学生缺寝管理;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 删除缺寝 extends JFrame {

    private JPanel panel;
    private JLabel recordIdLabel;
    private JTextField recordIdTextField;
    private JButton deleteButton;

    public 删除缺寝() {
        setTitle("删除缺勤记录");
        setSize(400, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        panel = new JPanel();
        setContentPane(panel);
        panel.setLayout(new GridLayout(2, 2));

        recordIdLabel = new JLabel("记录ID:");
        panel.add(recordIdLabel);
        recordIdTextField = new JTextField();
        panel.add(recordIdTextField);

        deleteButton = new JButton("删除");
        panel.add(deleteButton);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int recordId = Integer.parseInt(recordIdTextField.getText());

                AbsenceDatabase absenceDatabase = new AbsenceDatabase();
                if (absenceDatabase.deleteAbsenceRecord(recordId)) {
                    JOptionPane.showMessageDialog(null, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    recordIdTextField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}

