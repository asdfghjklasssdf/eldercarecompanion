package com.example.eldercarecompanion;

public class HealthUser {
    public String phone;
    public float glucose, bmi, bp, cholesterol, age;
    public float weight, sleep, activity;
    public String diet, familyHistory;

    public HealthUser() {
        // required for Firebase
    }

    public HealthUser(String phone, float glucose, float bmi, float bp, float cholesterol,
                      float age, float weight, float sleep, float activity,
                      String diet, String familyHistory) {
        this.phone = phone;
        this.glucose = glucose;
        this.bmi = bmi;
        this.bp = bp;
        this.cholesterol = cholesterol;
        this.age = age;
        this.weight = weight;
        this.sleep = sleep;
        this.activity = activity;
        this.diet = diet;
        this.familyHistory = familyHistory;
    }
}
