package com.example.eldercarecompanion;

public class MedicineReminder {
    public String id;
    public String medicineName;
    public String brand;
    public String form;
    public String disease;
    public String dose;
    public int numberOfDays;
    public String time; // HH:mm format
    public boolean reminderEnabled;

    public MedicineReminder() {
        // Default constructor required for Firebase
    }

    public MedicineReminder(String id, String medicineName, String brand, String form, String disease,
                            String dose, int numberOfDays, String time, boolean reminderEnabled) {
        this.id = id;
        this.medicineName = medicineName;
        this.brand = brand;
        this.form = form;
        this.disease = disease;
        this.dose = dose;
        this.numberOfDays = numberOfDays;
        this.time = time;
        this.reminderEnabled = reminderEnabled;
    }
}
