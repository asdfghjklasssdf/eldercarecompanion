package com.example.eldercarecompanion;

public class User {
    public String firstName, lastName, email, password, phone, age, gender, diseases, birthDate, role;

    public User() {}

    public User(String firstName, String lastName, String email, String password, String phone,
                String age, String gender, String diseases, String birthDate, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.age = age;
        this.gender = gender;
        this.diseases = diseases;
        this.birthDate = birthDate;
        this.role = role;
    }
}
