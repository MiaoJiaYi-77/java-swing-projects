package school;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StudentDAO {
    private Connection con;

    public StudentDAO() {
        con = new GetConnection().getConnection();
    }

    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> studentList = new ArrayList<>();
        String sql = "SELECT * FROM student";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Student student = new Student(rs.getString("Sno"), rs.getString("Sname"), rs.getString("Ssex"),
                        rs.getString("Sdept"), rs.getString("Dno"), rs.getString("Bbu"));
                studentList.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return studentList;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO student (Sno, Sname, Ssex, Sdept, Dno, Bbu) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, student.getSno());
            ps.setString(2, student.getSname());
            ps.setString(3, student.getSsex());
            ps.setString(4, student.getSdept());
            ps.setString(5, student.getDno());
            ps.setString(6, student.getBbu());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE student SET Sname = ?, Ssex = ?, Sdept = ?, Dno = ?, Bbu = ? WHERE Sno = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, student.getSname());
            ps.setString(2, student.getSsex());
            ps.setString(3, student.getSdept());
            ps.setString(4, student.getDno());
            ps.setString(5, student.getBbu());
            ps.setString(6, student.getSno());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteStudent(String sno) {
        String sql = "DELETE FROM student WHERE Sno = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, sno);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

