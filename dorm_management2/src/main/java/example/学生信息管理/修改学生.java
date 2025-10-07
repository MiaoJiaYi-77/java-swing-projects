package example.学生信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 修改学生 extends JFrame implements ActionListener {
    private JPanel panel;
    private JTextField studentIdField, nameField, genderField, ageField, contactField;
    private JButton updateButton;

    public 修改学生() {
        setTitle("修改学生");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        JLabel studentIdLabel = new JLabel("学号:");
        panel.add(studentIdLabel);
        studentIdField = new JTextField();
        panel.add(studentIdField);

        JLabel nameLabel = new JLabel("姓名:");
        panel.add(nameLabel);
        nameField = new JTextField();
        panel.add(nameField);

        JLabel genderLabel = new JLabel("性别:");
        panel.add(genderLabel);
        genderField = new JTextField();
        panel.add(genderField);

        JLabel ageLabel = new JLabel("年龄:");
        panel.add(ageLabel);
        ageField = new JTextField();
        panel.add(ageField);

        JLabel contactLabel = new JLabel("联系方式:");
        panel.add(contactLabel);
        contactField = new JTextField();
        panel.add(contactField);

        updateButton = new JButton("修改");
        updateButton.addActionListener(this);
        panel.add(updateButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == updateButton) {
            Student student = new Student();
            student.setStudentId(studentIdField.getText());
            student.setName(nameField.getText());
            student.setGender(genderField.getText());
            student.setAge(Integer.parseInt(ageField.getText()));
            student.setContact(contactField.getText());

            StudentDatabase dao = new StudentDatabase();
            if (dao.updateStudent(student)) {
                JOptionPane.showMessageDialog(this, "学生信息修改成功!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "学生信息修改失败!");
            }
        }
    }

    private void clearFields() {
        studentIdField.setText("");
        nameField.setText("");
        genderField.setText("");
        ageField.setText("");
        contactField.setText("");
    }

}
