package model;

public class Shelter {
    private final String shelterId;
    private final int capacityMax;
    private int current;
    private final String riskLevel; // low / medium / high

    public Shelter(String shelterId, int capacityMax, int current, String riskLevel) {
        this.shelterId = shelterId;
        this.capacityMax = capacityMax;
        this.current = current;
        this.riskLevel = riskLevel;
    }

    public String getShelterId() { return shelterId; }
    public int getCapacityMax() { return capacityMax; }
    public int getCurrent() { return current; }
    public String getRiskLevel() { return riskLevel; }

    public void setCurrent(int current) {   
        this.current = current;
    }

    public boolean hasSpace() {
        return current < capacityMax;
    }

    public void addOne() {
        if (!hasSpace()) throw new IllegalStateException("Shelter full: " + shelterId);
        current++;
    }
}
