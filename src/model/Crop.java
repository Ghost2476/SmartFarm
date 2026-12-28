package model;

public class Crop {
    private int id;
    private String name;
    private int dailyNeedL;     // liters per day for this crop

    public Crop(int id, String name, int dailyNeedL) {
        this.id = id;
        this.name = name;
        this.dailyNeedL = dailyNeedL;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getDailyNeedL() { return dailyNeedL; }

    public void setId(int value) { id = value; }
    public void setName(String value) { name = value; }
    public void setDailyNeedL(int value) { dailyNeedL = value; }

    @Override
    public String toString() {
        return name + " (" + dailyNeedL + " L/day)";
    }
}