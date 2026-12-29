package util;

import java.sql.Timestamp;

import dao.IrrigationEventDAO;
import dao.WaterTankDAO;
import model.IrrigationEvent;
import model.WaterTank;

public class TestIrrigation {

    static void attempt(String label, IrrigationEvent ev) {
        try {
            new IrrigationEventDAO().addIrrigation(ev);
            System.out.println(label + " -> OK, saved");
        } catch (IrrigationException e) {
            System.out.println(label + " -> BUSINESS RULE: " + e.getMessage());
        } catch (java.sql.SQLException e) {
            System.out.println(label + " -> SQL ERROR: " + e.getMessage());
        }
    }

    static void showTanks() throws java.sql.SQLException {
        for (WaterTank t : new WaterTankDAO().findAll()) System.out.println("   " + t);
    }

    public static void main(String[] args) {
        try {
            System.out.println("Tanks before:");
            showTanks();

            // Parcel 1 (valve V-01, TANK-A): valid
            attempt("1 valid",
                new IrrigationEvent(0, 1, 0, Timestamp.valueOf("2026-12-29 06:00:00"),
                                    Timestamp.valueOf("2026-12-29 06:30:00"), 200));

            // Parcel 2 (valve V-02): overlaps the existing 07:00-07:45 event on 27 Dec
            attempt("2 overlap",
                new IrrigationEvent(0, 2, 0, Timestamp.valueOf("2026-12-27 07:30:00"),
                                    Timestamp.valueOf("2026-12-27 08:00:00"), 100));

            // Parcel 4 (valve V-03, TANK-B has 400 L): asks for 500 L
            attempt("3 not enough water",
                new IrrigationEvent(0, 4, 0, Timestamp.valueOf("2026-12-29 06:00:00"),
                                    Timestamp.valueOf("2026-12-29 06:30:00"), 500));

            // End before start
            attempt("4 bad times",
                new IrrigationEvent(0, 1, 0, Timestamp.valueOf("2026-12-29 09:00:00"),
                                    Timestamp.valueOf("2026-12-29 08:00:00"), 50));

            System.out.println("Tanks after:");
            showTanks();
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            DatabaseManager.closeConnection();
        }
    }
}