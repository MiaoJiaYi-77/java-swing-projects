package school;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class CooStu extends JPanel {
    private StudentDAO studentDAO;
    private JTable studentsTable;
    private StudentsTableModel tableModel;

    public CooStu() {
        setLayout(new BorderLayout());
        studentDAO = new StudentDAO();
        tableModel = new StudentsTableModel();
        studentsTable = new JTable(tableModel);

        loadStudents();

        add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton editButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);

        add(panel, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Student student = new Student(JOptionPane.showInputDialog("学号"), JOptionPane.showInputDialog("姓名"),
                        JOptionPane.showInputDialog("性别"), JOptionPane.showInputDialog("系别"),
                        JOptionPane.showInputDialog("寝室号"), JOptionPane.showInputDialog("备注"));
                if (studentDAO.addStudent(student)) {
                    loadStudents();
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败");
                }
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = studentsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String sno = (String) tableModel.getValueAt(selectedRow, 0);
                    Student student = new Student(sno, JOptionPane.showInputDialog("新姓名"),
                            JOptionPane.showInputDialog("新性别"), JOptionPane.showInputDialog("新系别"),
                            JOptionPane.showInputDialog("新寝室号"), JOptionPane.showInputDialog("新备注"));
                    if (studentDAO.updateStudent(student)) {
                        loadStudents();
                    } else {
                        JOptionPane.showMessageDialog(null, "修改失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要修改的行");
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = studentsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String sno = (String) tableModel.getValueAt(selectedRow, 0);
                    if (studentDAO.deleteStudent(sno)) {
                        loadStudents();
                    } else {
                        JOptionPane.showMessageDialog(null, "删除失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的行");
                }
            }
        });
    }

    private void loadStudents() {
        ArrayList<Student> studentsList = studentDAO.getAllStudents();
        tableModel.setStudents(studentsList);
    }
}

