package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Parcel;
import util.DatabaseManager;

public class ParcelDAO {

    // JOIN used by every read: parcel + crop + valve
    private static final String SELECT_JOIN =
        "SELECT p.*, c.name AS crop_name, v.code AS valve_code "
      + "FROM parcel p "
      + "JOIN crop c ON p.crop_id = c.id "
      + "JOIN valve v ON p.valve_id = v.id ";

    // Builds a Parcel object from the current row of the ResultSet
    private Parcel map(ResultSet rs) throws SQLException {
        Parcel p = new Parcel(
            rs.getInt("id"),
            rs.getString("code"),
            rs.getString("name"),
            rs.getDouble("area_m2"),
            rs.getInt("crop_id"),
            rs.getInt("valve_id"),
            rs.getInt("moisture"),
            rs.getInt("min_moisture"));
        p.setCropName(rs.getString("crop_name"));
        p.setValveCode(rs.getString("valve_code"));
        return p;
    }

    // ==================== ADD ====================
    public boolean add(Parcel p) throws SQLException {
        String sql = "INSERT INTO parcel (code, name, area_m2, crop_id, valve_id, "
                   + "moisture, min_moisture) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, p.getCode());
            pstmt.setString(2, p.getName());
            pstmt.setDouble(3, p.getAreaM2());
            pstmt.setInt(4, p.getCropId());
            pstmt.setInt(5, p.getValveId());
            pstmt.setInt(6, p.getMoisture());
            pstmt.setInt(7, p.getMinMoisture());
            return pstmt.executeUpdate() > 0;
        }
    }

    // ==================== FIND ONE ====================
    public Parcel findByCode(String code) throws SQLException {
        String sql = SELECT_JOIN + "WHERE p.code = ?";
        Parcel result = null;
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

    // ==================== FIND ALL ====================
    public List<Parcel> findAll() throws SQLException {
        String sql = SELECT_JOIN + "ORDER BY p.code";
        List<Parcel> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // ==================== SEARCH ====================
    // keyword matches code or name; cropId = 0 means "all crops"
    public List<Parcel> search(String keyword, int cropId) throws SQLException {
        String sql = SELECT_JOIN
            + "WHERE (p.code LIKE ? OR p.name LIKE ?) "
            + "AND (? = 0 OR p.crop_id = ?) ORDER BY p.code";
        List<Parcel> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            pstmt.setString(1, like);
            pstmt.setString(2, like);
            pstmt.setInt(3, cropId);
            pstmt.setInt(4, cropId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    // ==================== ALERTS (dashboard) ====================
    public List<Parcel> findBelowThreshold() throws SQLException {
        String sql = SELECT_JOIN + "WHERE p.moisture < p.min_moisture ORDER BY p.code";
        List<Parcel> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // ==================== UPDATE ====================
    public boolean update(Parcel p) throws SQLException {
        String sql = "UPDATE parcel SET name = ?, area_m2 = ?, crop_id = ?, valve_id = ?, "
                   + "moisture = ?, min_moisture = ? WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, p.getName());
            pstmt.setDouble(2, p.getAreaM2());
            pstmt.setInt(3, p.getCropId());
            pstmt.setInt(4, p.getValveId());
            pstmt.setInt(5, p.getMoisture());
            pstmt.setInt(6, p.getMinMoisture());
            pstmt.setString(7, p.getCode());       // WHERE condition
            return pstmt.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================
    public boolean delete(String code) throws SQLException {
        String sql = "DELETE FROM parcel WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, code);
            return pstmt.executeUpdate() > 0;
        }
    }
}