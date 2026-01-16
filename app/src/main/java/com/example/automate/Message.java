package com.example.automate;

import android.graphics.Bitmap;
public class Message {
    public static String SENT_BY_ME = "me";
    public static String SENT_BY_BOT = "bot";

    public static String SENT_BY_LOADING = "loading";

    String message;
    String sentBy;
    String time;
    Bitmap image;

    public Message(String message, String sentBy, String time) {
        this.message = message;
        this.sentBy = sentBy;
        this.time = time;
        this.image = null;
    }

    public Message(String message, String sentBy, String time, Bitmap image) {
        this.message = message;
        this.sentBy = sentBy;
        this.time = time;
        this.image = image;
    }

    public String getMessage() {return message;}

    public String getSentBy() {return sentBy;}

    public String getTime() {return time;}

    public Bitmap getImage() {return image;}
}