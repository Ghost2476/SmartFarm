package model;

public class Parcel {
    private int id;
    private String code;
    private String name;
    private double areaM2;
    private int cropId;
    private int valveId;
    private int moisture;       // current moisture, percent
    private int minMoisture;    // alert threshold, percent
    private String cropName;    // filled by the JOIN
    private String valveCode;   // filled by the JOIN

    public Parcel(int id, String code, String name, double areaM2,
                  int cropId, int valveId, int moisture, int minMoisture) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.areaM2 = areaM2;
        this.cropId = cropId;
        this.valveId = valveId;
        this.moisture = moisture;
        this.minMoisture = minMoisture;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public double getAreaM2() { return areaM2; }
    public int getCropId() { return cropId; }
    public int getValveId() { return valveId; }
    public int getMoisture() { return moisture; }
    public int getMinMoisture() { return minMoisture; }
    public String getCropName() { return cropName; }
    public String getValveCode() { return valveCode; }

    public void setId(int value) { id = value; }
    public void setCode(String value) { code = value; }
    public void setName(String value) { name = value; }
    public void setAreaM2(double value) { areaM2 = value; }
    public void setCropId(int value) { cropId = value; }
    public void setValveId(int value) { valveId = value; }
    public void setMoisture(int value) { moisture = value; }
    public void setMinMoisture(int value) { minMoisture = value; }
    public void setCropName(String value) { cropName = value; }
    public void setValveCode(String value) { valveCode = value; }

    // Business helper: should this parcel be irrigated?
    public boolean isBelowThreshold() {
        return moisture < minMoisture;
    }

    @Override
    public String toString() {
        return code + " | " + name + " | " + cropName + " | " + valveCode
             + " | " + areaM2 + " m2 | moisture " + moisture + "% (min " + minMoisture + "%)";
    }
}