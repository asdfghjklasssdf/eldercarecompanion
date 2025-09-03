package com.example.eldercarecompanion;

public class CaregiverReminder {
    public String id;
    public String task; // ✅ Add this line
    public String time;
    public boolean enabled;

    public CaregiverReminder() {
        // Required for Firebase
    }

    public CaregiverReminder(String id, String task, String time, boolean enabled) {
        this.id = id;
        this.task = task;
        this.time = time;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
