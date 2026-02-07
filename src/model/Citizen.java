package model;

public class Citizen {
    private final String citizenId;
    private final int age;
    private final String healthStatus;     // normal / risk
    private final String registeredDate;   // yyyy-mm-dd
    private final String type;             // general / risk / VIP
    private boolean assigned;

    public Citizen(String citizenId, int age, String healthStatus, String registeredDate, String type, boolean assigned) {
        this.citizenId = citizenId;
        this.age = age;
        this.healthStatus = healthStatus;
        this.registeredDate = registeredDate;
        this.type = type;
        this.assigned = assigned;
    }

    public String getCitizenId() { return citizenId; }
    public int getAge() { return age; }
    public String getHealthStatus() { return healthStatus; }
    public String getRegisteredDate() { return registeredDate; }
    public String getType() { return type; }

    public boolean isAssigned() { return assigned; }
    public void setAssigned(boolean assigned) { this.assigned = assigned; }

    // Business rule: children and elderly first
    public boolean isPriorityAge() {
        return age < 12 || age >= 60;
    }

    public boolean isHealthRisk() {
        return "risk".equalsIgnoreCase(healthStatus);
    }

    public String normalizedType() {
        if ("vip".equalsIgnoreCase(type)) return "VIP";
        if ("risk".equalsIgnoreCase(type)) return "risk";
        return "general";
    }
}
