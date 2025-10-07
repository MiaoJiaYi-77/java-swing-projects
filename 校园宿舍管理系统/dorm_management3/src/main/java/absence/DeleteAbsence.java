package absence;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteAbsence extends JFrame {

    private JPanel panel;
    private JLabel recordIdLabel;
    private JTextField recordIdTextField;
    private JButton deleteButton;

    public DeleteAbsence() {
        setTitle("删除缺勤记录");
        setSize(400, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new BorderLayout()); // 设置为边界布局
        setContentPane(panel);

        // 创建一个面板用于存放顶部的标签和文本框
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        recordIdLabel = new JLabel("记录ID:");
        topPanel.add(recordIdLabel);
        recordIdTextField = new JTextField(20);
        topPanel.add(recordIdTextField);

        // 将topPanel添加到边界布局的中央
        panel.add(topPanel, BorderLayout.CENTER);

        // 创建一个面板用于存放删除按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        deleteButton = new JButton("删除");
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
        buttonPanel.add(deleteButton);

        // 将buttonPanel添加到边界布局的南部
        panel.add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DeleteAbsence());
    }
}
