package com.example.eldercarecompanion;

public class Comment {
    public String text;
    public String senderPhone;
    public long timestamp;

    public Comment() {
    }

    public Comment(String text, String senderPhone, long timestamp) {
        this.text = text;
        this.senderPhone = senderPhone;
        this.timestamp = timestamp;
    }
}