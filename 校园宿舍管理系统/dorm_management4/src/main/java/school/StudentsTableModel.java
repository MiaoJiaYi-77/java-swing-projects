package school;



import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;

public class StudentsTableModel extends AbstractTableModel {
    private ArrayList<Student> students;
    private String[] columnNames = {"学号", "姓名", "性别", "系别", "寝室号", "备注"};

    public StudentsTableModel() {
        students = new ArrayList<>();
    }

    public void setStudents(ArrayList<Student> students) {
        this.students = students;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return students.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student student = students.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return student.getSno();
            case 1:
                return student.getSname();
            case 2:
                return student.getSsex();
            case 3:
                return student.getSdept();
            case 4:
                return student.getDno();
            case 5:
                return student.getBbu();
        }
        return null;
    }
}

