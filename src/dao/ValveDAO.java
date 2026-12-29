package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Valve;
import util.DatabaseManager;

public class ValveDAO {

    private static final String SELECT_JOIN =
        "SELECT v.*, t.code AS tank_code "
      + "FROM valve v JOIN water_tank t ON v.tank_id = t.id ";

    private Valve map(ResultSet rs) throws SQLException {
        Valve v = new Valve(rs.getInt("id"), rs.getString("code"), rs.getInt("tank_id"));
        v.setTankCode(rs.getString("tank_code"));
        return v;
    }

    public boolean add(Valve v) throws SQLException {
        String sql = "INSERT INTO valve (code, tank_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, v.getCode());
            pstmt.setInt(2, v.getTankId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public Valve findByCode(String code) throws SQLException {
        String sql = SELECT_JOIN + "WHERE v.code = ?";
        Valve result = null;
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

    public List<Valve> findAll() throws SQLException {
        String sql = SELECT_JOIN + "ORDER BY v.code";
        List<Valve> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(Valve v) throws SQLException {
        String sql = "UPDATE valve SET tank_id = ? WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, v.getTankId());
            pstmt.setString(2, v.getCode());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean delete(String code) throws SQLException {
        String sql = "DELETE FROM valve WHERE code = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, code);
            return pstmt.executeUpdate() > 0;
        }
    }
}