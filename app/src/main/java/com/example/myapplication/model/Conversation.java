package com.example.myapplication.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Conversation {
    private int userId;
    private String userName;
    private String profilePicUrl;
    private String lastMessage;
    private long lastTimestamp;
    private int unreadCount;

    public Conversation(int userId, String userName, String profilePicUrl, String lastMessage, long lastTimestamp, int unreadCount) {
        this.userId = userId;
        this.userName = userName;
        this.profilePicUrl = profilePicUrl;
        this.lastMessage = lastMessage;
        this.lastTimestamp = lastTimestamp;
        this.unreadCount = unreadCount;
    }

    // Getters
    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getProfilePicUrl() { return profilePicUrl; }
    public String getLastMessage() { return lastMessage; }
    public long getLastTimestamp() { return lastTimestamp; }
    public String getLastTimestampFormatted() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(new Date(lastTimestamp));
    }
    public int getUnreadCount() { return unreadCount; }
}
