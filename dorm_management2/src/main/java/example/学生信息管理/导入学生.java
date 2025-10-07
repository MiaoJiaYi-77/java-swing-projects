package example.学生信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class 导入学生 extends JFrame implements ActionListener {
    private JPanel panel;
    private JButton importButton;

    public 导入学生() {
        setTitle("导入学生信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new BorderLayout());
        setContentPane(panel);

        importButton = new JButton("导入");
        importButton.addActionListener(this);
        panel.add(importButton, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == importButton) {
            JFileChooser fileChooser = new JFileChooser();
            int returnValue = fileChooser.showOpenDialog(null);
            if (returnValue == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getPath();
                importStudents(filePath);
            }
        }
    }

    private void importStudents(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            StudentDatabase dao = new StudentDatabase();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Student student = new Student();
                student.setName(data[0]);
                student.setStudentId(data[1]);
                student.setGender(data[2]);
                student.setAge(Integer.parseInt(data[3]));
                student.setContact(data[4]);
                dao.addStudent(student);
            }
            JOptionPane.showMessageDialog(this, "学生信息导入成功!");
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "学生信息导入失败!");
        }
    }

}
