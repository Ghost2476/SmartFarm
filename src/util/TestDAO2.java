package util;

import dao.CropDAO;
import dao.ValveDAO;
import dao.WaterTankDAO;
import model.Crop;
import model.Valve;
import model.WaterTank;

public class TestDAO2 {
    public static void main(String[] args) {
        try {
            System.out.println("--- CROPS ---");
            for (Crop c : new CropDAO().findAll()) System.out.println(c);

            System.out.println("--- TANKS ---");
            for (WaterTank t : new WaterTankDAO().findAll()) System.out.println(t);

            System.out.println("--- VALVES ---");
            for (Valve v : new ValveDAO().findAll()) System.out.println(v);

            System.out.println("--- DUPLICATE TEST (must fail) ---");
            try {
                new CropDAO().add(new Crop(0, "Tomato", 10));
            } catch (java.sql.SQLException e) {
                System.out.println("Expected SQL error: " + e.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            DatabaseManager.closeConnection();
        }
    }
}