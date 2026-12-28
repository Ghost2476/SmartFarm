package model;

public class WaterTank {
    private int id;
    private String code;
    private int capacityL;
    private int levelL;

    public WaterTank(int id, String code, int capacityL, int levelL) {
        this.id = id;
        this.code = code;
        this.capacityL = capacityL;
        this.levelL = levelL;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public int getCapacityL() { return capacityL; }
    public int getLevelL() { return levelL; }

    public void setId(int value) { id = value; }
    public void setCode(String value) { code = value; }
    public void setCapacityL(int value) { capacityL = value; }
    public void setLevelL(int value) { levelL = value; }

    @Override
    public String toString() {
        return code + " | " + levelL + " / " + capacityL + " L";
    }
}