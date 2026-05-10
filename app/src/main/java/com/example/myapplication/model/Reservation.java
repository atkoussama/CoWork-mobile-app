package com.example.myapplication.model;

public class Reservation {
    private String id;
    private String clientId;
    private String spaceId;
    private String date;
    private String status; // pending, confirmed, cancelled

    public Reservation(String clientId, String spaceId, String date) {
        this.clientId = clientId;
        this.spaceId = spaceId;
        this.date = date;
        this.status = "pending";
    }

    // Getters and Setters
}
