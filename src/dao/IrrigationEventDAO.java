package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.IrrigationEvent;
import util.DatabaseManager;
import util.IrrigationException;

public class IrrigationEventDAO {

    private static final String SELECT_JOIN =
        "SELECT e.*, p.code AS parcel_code, v.code AS valve_code "
      + "FROM irrigation_event e "
      + "JOIN parcel p ON e.parcel_id = p.id "
      + "JOIN valve v ON e.valve_id = v.id ";

    private IrrigationEvent map(ResultSet rs) throws SQLException {
        IrrigationEvent e = new IrrigationEvent(
            rs.getInt("id"),
            rs.getInt("parcel_id"),
            rs.getInt("valve_id"),
            rs.getTimestamp("start_time"),
            rs.getTimestamp("end_time"),
            rs.getInt("water_used_l"));
        e.setParcelCode(rs.getString("parcel_code"));
        e.setValveCode(rs.getString("valve_code"));
        return e;
    }

    // ==================== CORE FEATURE: TRANSACTION + BUSINESS RULES ====================
    public void addIrrigation(IrrigationEvent ev) throws SQLException, IrrigationException {

        // Rules that need no database: check them first
        if (ev.getStartTime() == null || ev.getEndTime() == null) {
            throw new IrrigationException("Start and end times are required.");
        }
        if (!ev.getEndTime().after(ev.getStartTime())) {
            throw new IrrigationException("The end time must be after the start time.");
        }
        if (ev.getWaterUsedL() <= 0) {
            throw new IrrigationException("Water quantity must be positive.");
        }

        Connection cnx = DatabaseManager.getConnection();
        try {
            // 1. Start the transaction: nothing is saved until commit()
            cnx.setAutoCommit(false);

            // 2. Find the valve and tank of this parcel, lock the tank row
            int valveId;
            int tankId;
            int tankLevel;
            String tankCode;
            String lookup = "SELECT p.valve_id, v.tank_id, t.level_l, t.code "
                          + "FROM parcel p "
                          + "JOIN valve v ON p.valve_id = v.id "
                          + "JOIN water_tank t ON v.tank_id = t.id "
                          + "WHERE p.id = ? FOR UPDATE";
            try (PreparedStatement pstmt = cnx.prepareStatement(lookup)) {
                pstmt.setInt(1, ev.getParcelId());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new IrrigationException("Parcel not found.");
                    }
                    valveId = rs.getInt("valve_id");
                    tankId = rs.getInt("tank_id");
                    tankLevel = rs.getInt("level_l");
                    tankCode = rs.getString("code");
                }
            }
            ev.setValveId(valveId);

            // 3. RULE 1: no overlapping slot on the same valve
            // Two slots overlap when: existingStart < newEnd AND existingEnd > newStart
            String overlap = "SELECT COUNT(*) FROM irrigation_event "
                           + "WHERE valve_id = ? AND start_time < ? AND end_time > ?";
            try (PreparedStatement pstmt = cnx.prepareStatement(overlap)) {
                pstmt.setInt(1, valveId);
                pstmt.setTimestamp(2, ev.getEndTime());
                pstmt.setTimestamp(3, ev.getStartTime());
                try (ResultSet rs = pstmt.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new IrrigationException(
                            "This time slot overlaps another irrigation on the same valve.");
                    }
                }
            }

            // 4. RULE 2: the tank must hold enough water
            if (tankLevel < ev.getWaterUsedL()) {
                throw new IrrigationException("Not enough water in " + tankCode
                    + ": " + tankLevel + " L available, " + ev.getWaterUsedL() + " L requested.");
            }

            // 5. Insert the event
            String insert = "INSERT INTO irrigation_event "
                          + "(parcel_id, valve_id, start_time, end_time, water_used_l) "
                          + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = cnx.prepareStatement(insert)) {
                pstmt.setInt(1, ev.getParcelId());
                pstmt.setInt(2, valveId);
                pstmt.setTimestamp(3, ev.getStartTime());
                pstmt.setTimestamp(4, ev.getEndTime());
                pstmt.setInt(5, ev.getWaterUsedL());
                pstmt.executeUpdate();
            }

            // 6. Subtract the water from the tank
            String update = "UPDATE water_tank SET level_l = level_l - ? WHERE id = ?";
            try (PreparedStatement pstmt = cnx.prepareStatement(update)) {
                pstmt.setInt(1, ev.getWaterUsedL());
                pstmt.setInt(2, tankId);
                pstmt.executeUpdate();
            }

            // 7. Everything worked: save both changes together
            cnx.commit();

        } catch (SQLException | IrrigationException e) {
            // Something failed: cancel everything done since setAutoCommit(false)
            cnx.rollback();
            throw e;
        } finally {
            // Always restore the normal mode for the other DAOs
            cnx.setAutoCommit(true);
        }
    }

    // ==================== READS ====================
    public List<IrrigationEvent> findAll() throws SQLException {
        String sql = SELECT_JOIN + "ORDER BY e.start_time DESC";
        List<IrrigationEvent> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // Dashboard: the latest N events
    public List<IrrigationEvent> findRecent(int limit) throws SQLException {
        String sql = SELECT_JOIN + "ORDER BY e.start_time DESC LIMIT ?";
        List<IrrigationEvent> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    // Search by parcel code or name
    public List<IrrigationEvent> searchByParcel(String keyword) throws SQLException {
        String sql = SELECT_JOIN
            + "WHERE p.code LIKE ? OR p.name LIKE ? ORDER BY e.start_time DESC";
        List<IrrigationEvent> list = new ArrayList<>();
        try (PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            pstmt.setString(1, like);
            pstmt.setString(2, like);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }
}