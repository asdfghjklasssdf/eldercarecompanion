package com.example.eldercarecompanion;
public class Message {
    public String messageId;
    public String text;
    public String imageUri;
    public String senderPhone;
    public long timestamp;

    public Message() {
        // Required empty constructor for Firebase
    }

    public Message(String text, String imageUri, String senderPhone, long timestamp) {
        this.text = text;
        this.imageUri = imageUri;
        this.senderPhone = senderPhone;
        this.timestamp = timestamp;
    }
}
