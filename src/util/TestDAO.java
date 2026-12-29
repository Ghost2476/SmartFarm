package util;

import dao.ParcelDAO;
import model.Parcel;

public class TestDAO {
    public static void main(String[] args) {
        try {
            ParcelDAO dao = new ParcelDAO();

            System.out.println("--- ALL ---");
            for (Parcel p : dao.findAll()) System.out.println(p);

            System.out.println("--- BELOW THRESHOLD ---");
            for (Parcel p : dao.findBelowThreshold()) System.out.println(p);

            System.out.println("--- SEARCH 'olive' ---");
            for (Parcel p : dao.search("olive", 0)) System.out.println(p);

            System.out.println("--- ADD / UPDATE / DELETE ---");
            Parcel t = new Parcel(0, "P-TEST", "Test parcel", 100, 1, 1, 50, 30);
            System.out.println("add: " + dao.add(t));
            t.setMoisture(20);
            System.out.println("update: " + dao.update(t));
            System.out.println("found: " + dao.findByCode("P-TEST"));
            System.out.println("delete: " + dao.delete("P-TEST"));
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            DatabaseManager.closeConnection();
        }
    }
}