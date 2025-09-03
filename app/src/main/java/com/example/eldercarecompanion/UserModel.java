package com.example.eldercarecompanion;

public class UserModel {
    public String name;
    public String phone;
    public String role;
    public boolean isActive;
    public boolean blocked;
    public String availability;

    public UserModel() {}

    public UserModel(String name, String phone, String role, boolean isActive, boolean blocked, String availability) {
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.isActive = isActive;
        this.blocked = blocked;
        this.availability = availability;
    }
}
