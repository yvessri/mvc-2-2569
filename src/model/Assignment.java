package model;

public class Assignment {
    private final String citizenId;
    private final String shelterId;
    private final String assignedDate;

    public Assignment(String citizenId, String shelterId, String assignedDate) {
        this.citizenId = citizenId;
        this.shelterId = shelterId;
        this.assignedDate = assignedDate;
    }

    public String getCitizenId() { return citizenId; }
    public String getShelterId() { return shelterId; }
    public String getAssignedDate() { return assignedDate; }
}
