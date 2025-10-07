package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class CooDorm extends JPanel {
    private DormDAO dormDAO;
    private JTable dormsTable;
    private DormsTableModel tableModel;

    public CooDorm() {
        setLayout(new BorderLayout());
        dormDAO = new DormDAO();
        tableModel = new DormsTableModel();
        dormsTable = new JTable(tableModel);

        loadDorms();

        add(new JScrollPane(dormsTable), BorderLayout.CENTER);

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
                Dorm dorm = new Dorm(JOptionPane.showInputDialog("寝室号"), JOptionPane.showInputDialog("寝室主管"),
                        JOptionPane.showInputDialog("寝室电话"), JOptionPane.showInputDialog("寝室容量"));
                if (dormDAO.addDorm(dorm)) {
                    loadDorms();
                } else {
                    JOptionPane.showMessageDialog(null, "添加失败");
                }
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = dormsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String dno = (String) tableModel.getValueAt(selectedRow, 0);
                    Dorm dorm = new Dorm(dno, JOptionPane.showInputDialog("新寝室主管"),
                            JOptionPane.showInputDialog("新寝室电话"), JOptionPane.showInputDialog("新寝室容量"));
                    if (dormDAO.updateDorm(dorm)) {
                        loadDorms();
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
                int selectedRow = dormsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String dno = (String) tableModel.getValueAt(selectedRow, 0);
                    if (dormDAO.deleteDorm(dno)) {
                        loadDorms();
                    } else {
                        JOptionPane.showMessageDialog(null, "删除失败");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "请选择要删除的行");
                }
            }
        });
    }

    private void loadDorms() {
        ArrayList<Dorm> dormsList = dormDAO.getAllDorms();
        tableModel.setDorms(dormsList);
    }
}
