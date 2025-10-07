package example.学生信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class 增加学生 extends JFrame implements ActionListener {
    private JPanel panel;
    private JTextField nameField, studentIdField, genderField, ageField, contactField;
    private JButton addButton;

    public 增加学生() {
        setTitle("添加学生");
        setSize(300, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        JLabel nameLabel = new JLabel("姓名:");
        panel.add(nameLabel);
        nameField = new JTextField();
        panel.add(nameField);

        JLabel studentIdLabel = new JLabel("学号:");
        panel.add(studentIdLabel);
        studentIdField = new JTextField();
        panel.add(studentIdField);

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

        addButton = new JButton("添加");
        addButton.addActionListener(this);
        panel.add(addButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            Student student = new Student();
            student.setName(nameField.getText());
            student.setStudentId(studentIdField.getText());
            student.setGender(genderField.getText());
            student.setAge(Integer.parseInt(ageField.getText()));
            student.setContact(contactField.getText());

            StudentDatabase dao = new StudentDatabase();
            if (dao.addStudent(student)) {
                JOptionPane.showMessageDialog(this, "学生添加成功!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "学生添加失败!");
            }
        }
    }

    private void clearFields() {
        nameField.setText("");
        studentIdField.setText("");
        genderField.setText("");
        ageField.setText("");
        contactField.setText("");
    }

}
