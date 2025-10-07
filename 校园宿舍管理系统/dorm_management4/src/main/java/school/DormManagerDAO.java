package school;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DormManagerDAO {
    private Connection connection;

    public DormManagerDAO() {
        connection = new GetConnection().getConnection();
    }

    public boolean addDormManager(DormManager dormManager) {
        String sql = "INSERT INTO dorm_manager (name, gender, phone) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, dormManager.getName());
            ps.setString(2, dormManager.getGender());
            ps.setString(3, dormManager.getPhone());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateDormManager(DormManager dormManager) {
        String sql = "UPDATE dorm_manager SET name = ?, gender = ?, phone = ? WHERE manager_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, dormManager.getName());
            ps.setString(2, dormManager.getGender());
            ps.setString(3, dormManager.getPhone());
            ps.setInt(4, dormManager.getManagerId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDormManager(int managerId) {
        String sql = "DELETE FROM dorm_manager WHERE manager_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DormManager> getAllDormManagers() {
        List<DormManager> dormManagers = new ArrayList<>();
        String sql = "SELECT * FROM dorm_manager";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                DormManager dormManager = new DormManager();
                dormManager.setManagerId(rs.getInt("manager_id"));
                dormManager.setName(rs.getString("name"));
                dormManager.setGender(rs.getString("gender"));
                dormManager.setPhone(rs.getString("phone"));
                dormManagers.add(dormManager);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dormManagers;
    }
}
