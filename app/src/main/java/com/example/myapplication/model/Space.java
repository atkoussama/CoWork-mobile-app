package com.example.myapplication.model;

public class Space {
    private int id;
    private String name;
    private String type;
    private String price;
    private String location;
    private String imageUrl;
    private String description;
    private int maxPersons;
    private int userId;

    public Space(String name, String type, String price, String location) {
        this.name = name;
        this.type = type;
        this.price = price;
        this.location = location;
    }

    public Space(int id, String name, String type, String price, String location, String description, int maxPersons, int userId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.price = price;
        this.location = location;
        this.description = description;
        this.maxPersons = maxPersons;
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getMaxPersons() { return maxPersons; }
    public void setMaxPersons(int maxPersons) { this.maxPersons = maxPersons; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}
