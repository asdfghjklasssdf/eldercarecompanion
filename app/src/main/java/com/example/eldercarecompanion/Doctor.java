package com.example.eldercarecompanion;

public class Doctor {
    public String name, specialization, disease, phone, email, address, hospital, notes;

    public Doctor() {}  // Required for Firebase

    public Doctor(String name, String specialization, String disease, String phone,
                  String email, String address, String hospital, String notes) {
        this.name = name;
        this.specialization = specialization;
        this.disease = disease;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.hospital = hospital;
        this.notes = notes;
    }
}
