package com.example.automate;

public class Message {
    public static String SENT_BY_ME = "me";
    public static String SENT_BY_BOT = "bot";

    public static String SENT_BY_LOADING = "loading";

    String message;
    String sentBy;
    String time;

    public Message(String message, String sentBy, String time) {
        this.message = message;
        this.sentBy = sentBy;
        this.time = time;
    }

    public String getMessage() {
        return message;
    }

    public String getSentBy() {
        return sentBy;
    }

    public String getTime() {
        return time;
    }
}