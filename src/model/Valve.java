package model;

public class Valve {
    private int id;
    private String code;
    private int tankId;
    private String tankCode;    // filled by the JOIN

    public Valve(int id, String code, int tankId) {
        this.id = id;
        this.code = code;
        this.tankId = tankId;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public int getTankId() { return tankId; }
    public String getTankCode() { return tankCode; }

    public void setId(int value) { id = value; }
    public void setCode(String value) { code = value; }
    public void setTankId(int value) { tankId = value; }
    public void setTankCode(String value) { tankCode = value; }

    @Override
    public String toString() {
        return code + " -> " + tankCode;
    }
}