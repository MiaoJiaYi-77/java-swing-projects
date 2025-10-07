package example.学生信息管理;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class 导出学生 extends JFrame implements ActionListener {
    private JPanel panel;
    private JButton exportButton;

    public 导出学生() {
        setTitle("导出学生信息");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(new BorderLayout());
        setContentPane(panel);

        exportButton = new JButton("导出");
        exportButton.addActionListener(this);
        panel.add(exportButton, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == exportButton) {
            JFileChooser fileChooser = new JFileChooser();
            int returnValue = fileChooser.showSaveDialog(null);
            if (returnValue == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getPath();
                exportStudents(filePath);
            }
        }
    }

    private void exportStudents(String filePath) {
        StudentDatabase dao = new StudentDatabase();
        List<Student> students = dao.getAllStudents();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Student student : students) {
                bw.write(student.getName() + "," + student.getStudentId() + "," + student.getGender() + "," + student.getAge() + "," + student.getContact());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "学生信息导出成功!");
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "学生信息导出失败!");
        }
    }

}
