package com.example.eldercarecompanion;

public class LifeNote {
    public String id;
    public String title;
    public String content;
    public long timestamp;

    public LifeNote() {
        // Firebase default constructor
    }

    public LifeNote(String id, String title, String content, long timestamp) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.timestamp = timestamp;
    }
}