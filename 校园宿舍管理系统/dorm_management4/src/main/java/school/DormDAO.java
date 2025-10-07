package school;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DormDAO {
    private Connection con;

    public DormDAO() {
        con = new GetConnection().getConnection();
    }

    public ArrayList<Dorm> getAllDorms() {
        ArrayList<Dorm> dormList = new ArrayList<>();
        String sql = "SELECT * FROM dorm";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Dorm dorm = new Dorm(rs.getString("Dno"), rs.getString("Dpo"), rs.getString("Dphone"), rs.getString("Dcap"));
                dormList.add(dorm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dormList;
    }

    public boolean addDorm(Dorm dorm) {
        String sql = "INSERT INTO dorm (Dno, Dpo, Dphone, Dcap) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, dorm.getDno());
            ps.setString(2, dorm.getDpo());
            ps.setString(3, dorm.getDphone());
            ps.setString(4, dorm.getDcap());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateDorm(Dorm dorm) {
        String sql = "UPDATE dorm SET Dpo = ?, Dphone = ?, Dcap = ? WHERE Dno = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, dorm.getDpo());
            ps.setString(2, dorm.getDphone());
            ps.setString(3, dorm.getDcap());
            ps.setString(4, dorm.getDno());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteDorm(String dno) {
        String sql = "DELETE FROM dorm WHERE Dno = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, dno);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

