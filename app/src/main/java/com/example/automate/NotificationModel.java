package com.example.automate;

public class NotificationModel {
    private String id;
    private String message;
    private String title;
    private long timestamp;

    public NotificationModel() { }

    public NotificationModel(String id, String message, String title, long timestamp) {
        this.id = id;
        this.message = message;
        this.title = title;
        this.timestamp = timestamp;
    }

    public String getId() {return id;}
    public String getMessage() {return message;}
    public String getTitle() {return title;}
    public long getTimestamp() {return timestamp;}
}