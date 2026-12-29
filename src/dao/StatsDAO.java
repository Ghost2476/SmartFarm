package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DatabaseManager;

public class StatsDAO {

    // Runs a query that returns one number (the SQL is fixed, no user input)
    private int scalar(String sql) throws SQLException {
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int countParcels() throws SQLException {
        return scalar("SELECT COUNT(*) FROM parcel");
    }

    public int countCrops() throws SQLException {
        return scalar("SELECT COUNT(*) FROM crop");
    }

    public int countTanks() throws SQLException {
        return scalar("SELECT COUNT(*) FROM water_tank");
    }

    public int countValves() throws SQLException {
        return scalar("SELECT COUNT(*) FROM valve");
    }

    public int countEvents() throws SQLException {
        return scalar("SELECT COUNT(*) FROM irrigation_event");
    }

    public int totalWaterUsed() throws SQLException {
        return scalar("SELECT COALESCE(SUM(water_used_l), 0) FROM irrigation_event");
    }

    // Statistic 1: water used per crop (3 tables joined + aggregate)
    public List<String> waterByCrop() throws SQLException {
        String sql = "SELECT c.name, SUM(e.water_used_l) AS total, COUNT(*) AS nb "
                   + "FROM irrigation_event e "
                   + "JOIN parcel p ON e.parcel_id = p.id "
                   + "JOIN crop c ON p.crop_id = c.id "
                   + "GROUP BY c.name ORDER BY total DESC";
        List<String> lines = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lines.add(rs.getString("name") + " : " + rs.getInt("total")
                        + " L in " + rs.getInt("nb") + " irrigation(s)");
            }
        }
        return lines;
    }

    // Statistic 2: water used per parcel
    public List<String> waterByParcel() throws SQLException {
        String sql = "SELECT p.code, p.name, SUM(e.water_used_l) AS total, COUNT(*) AS nb "
                   + "FROM irrigation_event e "
                   + "JOIN parcel p ON e.parcel_id = p.id "
                   + "GROUP BY p.code, p.name ORDER BY total DESC";
        List<String> lines = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lines.add(rs.getString("code") + " (" + rs.getString("name") + ") : "
                        + rs.getInt("total") + " L in " + rs.getInt("nb") + " irrigation(s)");
            }
        }
        return lines;
    }
        // Water per crop, as table rows: { crop, total liters, number of irrigations }
    public List<Object[]> waterByCropRows() throws SQLException {
        String sql = "SELECT c.name, SUM(e.water_used_l) AS total, COUNT(*) AS nb "
                   + "FROM irrigation_event e "
                   + "JOIN parcel p ON e.parcel_id = p.id "
                   + "JOIN crop c ON p.crop_id = c.id "
                   + "GROUP BY c.name ORDER BY total DESC";
        List<Object[]> rows = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] { rs.getString("name"),
                                        rs.getInt("total"), rs.getInt("nb") });
            }
        }
        return rows;
    }

    // Water per parcel, as table rows: { code, name, total liters, number }
    public List<Object[]> waterByParcelRows() throws SQLException {
        String sql = "SELECT p.code, p.name, SUM(e.water_used_l) AS total, COUNT(*) AS nb "
                   + "FROM irrigation_event e "
                   + "JOIN parcel p ON e.parcel_id = p.id "
                   + "GROUP BY p.code, p.name ORDER BY total DESC";
        List<Object[]> rows = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] { rs.getString("code"), rs.getString("name"),
                                        rs.getInt("total"), rs.getInt("nb") });
            }
        }
        return rows;
    }
}