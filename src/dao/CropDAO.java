package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Crop;
import util.DatabaseManager;

public class CropDAO {

    public boolean add(Crop c) throws SQLException {
        String sql = "INSERT INTO crop (name, daily_need_l) VALUES (?, ?)";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, c.getName());
            pstmt.setInt(2, c.getDailyNeedL());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Crop> findAll() throws SQLException {
        String sql = "SELECT * FROM crop ORDER BY name";
        List<Crop> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Crop(rs.getInt("id"), rs.getString("name"),
                                  rs.getInt("daily_need_l")));
            }
        }
        return list;
    }

    public List<Crop> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM crop WHERE name LIKE ? ORDER BY name";
        List<Crop> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Crop(rs.getInt("id"), rs.getString("name"),
                                      rs.getInt("daily_need_l")));
                }
            }
        }
        return list;
    }

    public boolean update(Crop c) throws SQLException {
        String sql = "UPDATE crop SET name = ?, daily_need_l = ? WHERE id = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, c.getName());
            pstmt.setInt(2, c.getDailyNeedL());
            pstmt.setInt(3, c.getId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crop WHERE id = ?";
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }
}