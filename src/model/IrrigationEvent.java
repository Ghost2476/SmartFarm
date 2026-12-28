package model;

import java.sql.Timestamp;

public class IrrigationEvent {
    private int id;
    private int parcelId;
    private int valveId;
    private Timestamp startTime;
    private Timestamp endTime;
    private int waterUsedL;
    private String parcelCode;  // filled by the JOIN
    private String valveCode;   // filled by the JOIN

    public IrrigationEvent(int id, int parcelId, int valveId,
                           Timestamp startTime, Timestamp endTime, int waterUsedL) {
        this.id = id;
        this.parcelId = parcelId;
        this.valveId = valveId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.waterUsedL = waterUsedL;
    }

    public int getId() { return id; }
    public int getParcelId() { return parcelId; }
    public int getValveId() { return valveId; }
    public Timestamp getStartTime() { return startTime; }
    public Timestamp getEndTime() { return endTime; }
    public int getWaterUsedL() { return waterUsedL; }
    public String getParcelCode() { return parcelCode; }
    public String getValveCode() { return valveCode; }

    public void setId(int value) { id = value; }
    public void setParcelId(int value) { parcelId = value; }
    public void setValveId(int value) { valveId = value; }
    public void setStartTime(Timestamp value) { startTime = value; }
    public void setEndTime(Timestamp value) { endTime = value; }
    public void setWaterUsedL(int value) { waterUsedL = value; }
    public void setParcelCode(String value) { parcelCode = value; }
    public void setValveCode(String value) { valveCode = value; }

    @Override
    public String toString() {
        return parcelCode + " | " + valveCode + " | " + startTime + " -> "
             + endTime + " | " + waterUsedL + " L";
    }
}