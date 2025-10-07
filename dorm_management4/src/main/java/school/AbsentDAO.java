package school;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class AbsentDAO {
    private Connection connection;

    public AbsentDAO() {
        connection = new GetConnection().getConnection();
    }

    public boolean addAbsent(Absent absent) {
        String sql = "INSERT INTO absent (Sno, Sname, Dno, Atime, Areason) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, absent.getSno());
            ps.setString(2, absent.getSname());
            ps.setString(3, absent.getDno());
            ps.setDate(4, new Date(absent.getAtime().getTime()));
            ps.setString(5, absent.getAreason());
            ps.executeUpdate();
            System.out.println("添加成功: " + absent.getSno());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Absent> getAbsents() {
        List<Absent> list = new ArrayList<>();
        String sql = "SELECT * FROM absent";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Absent absent = new Absent();
                absent.setSno(rs.getString("Sno"));
                absent.setSname(rs.getString("Sname"));
                absent.setDno(rs.getString("Dno"));
                absent.setAtime(rs.getDate("Atime"));
                absent.setAreason(rs.getString("Areason"));
                list.add(absent);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateAbsent(Absent absent) {
        String sql = "UPDATE absent SET Sname = ?, Dno = ?, Atime = ?, Areason = ? WHERE Sno = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, absent.getSname());
            ps.setString(2, absent.getDno());
            ps.setDate(3, new Date(absent.getAtime().getTime()));
            ps.setString(4, absent.getAreason());
            ps.setString(5, absent.getSno());
            ps.executeUpdate();
            System.out.println("修改成功: " + absent.getSno());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAbsent(String sno) {
        String sql = "DELETE FROM absent WHERE Sno = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, sno);
            ps.executeUpdate();
            System.out.println("删除成功: " + sno);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
