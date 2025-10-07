package school;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildingDAO {
    private Connection connection;

    public BuildingDAO() {
        connection = new GetConnection().getConnection();
    }

    public boolean addBuilding(Building building) {
        String sql = "INSERT INTO building (bname, floors, manager, capacity) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, building.getBname());
            ps.setString(2, building.getFloors());
            ps.setString(3, building.getManager());
            ps.setString(4, building.getCapacity());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBuilding(Building building) {
        String sql = "UPDATE building SET floors = ?, manager = ?, capacity = ? WHERE bname = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, building.getFloors());
            ps.setString(2, building.getManager());
            ps.setString(3, building.getCapacity());
            ps.setString(4, building.getBname());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteBuilding(String bname) {
        String sql = "DELETE FROM building WHERE bname = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, bname);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Building> getBuildings() {
        List<Building> buildings = new ArrayList<>();
        String sql = "SELECT * FROM building";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Building building = new Building(rs.getString("bname"),
                        rs.getString("floors"),
                        rs.getString("manager"),
                        rs.getString("capacity"));
                buildings.add(building);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return buildings;
    }
}
