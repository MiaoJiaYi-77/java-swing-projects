// CooAbsent.java
package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class CooAbsent extends JPanel {
    private JTable table;
    private AbsentsTableModel tableModel;

    public CooAbsent() {
        setLayout(new BorderLayout());

        AbsentDAO absentDAO = new AbsentDAO();
        List<Absent> absents = absentDAO.getAbsents();
        tableModel = new AbsentsTableModel(absents);
        table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel panel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton editButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);

        add(panel, BorderLayout.SOUTH);

            addButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    String sno = JOptionPane.showInputDialog("学号");
                    String sname = JOptionPane.showInputDialog("姓名");
                    String dno = JOptionPane.showInputDialog("寝室号");
                    String atimeStr = JOptionPane.showInputDialog("缺寝时间 (yyyy-MM-dd)");
                    String areason = JOptionPane.showInputDialog("缺寝原因");

                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    try {
                        Date atime = dateFormat.parse(atimeStr);
                        Absent absent = new Absent(sno, sname, dno, atime, areason);
                        if (absentDAO.addAbsent(absent)) {
                            loadAbsents();
                            JOptionPane.showMessageDialog(null, "添加成功");
                        } else {
                            JOptionPane.showMessageDialog(null, "添加失败");
                        }
                    } catch (ParseException parseException) {
                        JOptionPane.showMessageDialog(null, "日期格式错误");
                    }
                }
            });

            editButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow >= 0) {
                        String sno = (String) tableModel.getValueAt(selectedRow, 0);
                        String sname = JOptionPane.showInputDialog("新姓名");
                        String dno = JOptionPane.showInputDialog("新寝室号");
                        String atimeStr = JOptionPane.showInputDialog("新缺寝时间 (yyyy-MM-dd)");
                        String areason = JOptionPane.showInputDialog("新缺寝原因");

                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        try {
                            Date atime = dateFormat.parse(atimeStr);
                            Absent absent = new Absent(sno, sname, dno, atime, areason);
                            if (absentDAO.updateAbsent(absent)) {
                                loadAbsents();
                                JOptionPane.showMessageDialog(null, "修改成功");
                            } else {
                                JOptionPane.showMessageDialog(null, "修改失败");
                            }
                        } catch (ParseException parseException) {
                            JOptionPane.showMessageDialog(null, "日期格式错误");
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "请选择要修改的行");
                    }
                }
            });

            deleteButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow >= 0) {
                        String sno = (String) tableModel.getValueAt(selectedRow, 0);
                        if (absentDAO.deleteAbsent(sno)) {
                            loadAbsents();
                            JOptionPane.showMessageDialog(null, "删除成功");
                        } else {
                            JOptionPane.showMessageDialog(null, "删除失败");
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "请选择要删除的行");
                    }
                }
            });

    }

    private void loadAbsents() {
        AbsentDAO absentDAO = new AbsentDAO();
        List<Absent> absents = absentDAO.getAbsents();
        tableModel.setAbsents(absents);
        tableModel.fireTableDataChanged();
    }
}
