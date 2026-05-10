package com.example.myapplication.model;

public class Booking {
    private int id;
    private int spaceId;
    private int clientId;
    private int providerId;
    private String spaceName;
    private String clientName;
    private String status; // "pending", "confirmed", "completed"
    private String date;
    private String startTime;
    private String endDate;
    private String endTime;
    private String description;

    public Booking(int id, int spaceId, int clientId, int providerId, String spaceName, String clientName, String status, String date, String startTime, String endTime, String description) {
        this.id = id;
        this.spaceId = spaceId;
        this.clientId = clientId;
        this.providerId = providerId;
        this.spaceName = spaceName;
        this.clientName = clientName;
        this.status = status;
        this.date = date;
        this.startTime = startTime;
        this.endDate = date; // Default to same date
        this.endTime = endTime;
        this.description = description;
    }

    // Getters
    public int getId() { return id; }
    public int getSpaceId() { return spaceId; }
    public int getClientId() { return clientId; }
    public int getProviderId() { return providerId; }
    public String getSpaceName() { return spaceName; }
    public String getClientName() { return clientName; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndDate() { return endDate; }
    public String getEndTime() { return endTime; }
    public String getDescription() { return description; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setDate(String date) { this.date = date; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
