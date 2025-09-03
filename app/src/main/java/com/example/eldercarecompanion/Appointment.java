package com.example.eldercarecompanion;

public class Appointment {
    public String name;
    public String doctor;
    public String date;
    public String time;
    public String phone;
    public boolean reminder;
    public String location;
    public String notes;
    public boolean emergency;
    public String status; // New

    public Appointment() {} // Required for Firebase

    public Appointment(String name, String doctor, String date, String time, String phone,
                       boolean reminder, String location, String notes, boolean emergency, String status) {
        this.name = name;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.phone = phone;
        this.reminder = reminder;
        this.location = location;
        this.notes = notes;
        this.emergency = emergency;
        this.status = status;
    }
}
