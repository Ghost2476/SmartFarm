package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.WaterTank;
import util.DatabaseManager;

public class WaterTankDAO {

    private WaterTank map(ResultSet rs) throws SQLException {
        return new WaterTank(rs.getInt("id"), rs.getString("code"),
                             rs.getInt("capacity_l"), rs.getInt("level_l"));
    }

    public boolean add(WaterTank t) throws SQLException {
        String sql = "INSERT INTO water_tank (code, capacity_l, level_l) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, t.getCode());
            pstmt.setInt(2, t.getCapacityL());
            pstmt.setInt(3, t.getLevelL());
            return pstmt.executeUpdate() > 0;
        }
    }

    public WaterTank findByCode(String code) throws SQLException {
        String sql = "SELECT * FROM water_tank WHERE code = ?";
        WaterTank result = null;
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, code);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result = map(rs);
                }
            }
        }
        return result;
    }

    public List<WaterTank> findAll() throws SQLException {
        String sql = "SELECT * FROM water_tank ORDER BY code";
        List<WaterTank> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(WaterTank t) throws SQLException {
        String sql = "UPDATE water_tank SET capacity_l = ?, level_l = ? WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, t.getCapacityL());
            pstmt.setInt(2, t.getLevelL());
            pstmt.setString(3, t.getCode());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean delete(String code) throws SQLException {
        String sql = "DELETE FROM water_tank WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, code);
            return pstmt.executeUpdate() > 0;
        }
    }
}