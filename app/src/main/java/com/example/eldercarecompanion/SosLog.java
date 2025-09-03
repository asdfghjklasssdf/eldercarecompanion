package com.example.eldercarecompanion;

public class SosLog {
    public String patientPhone;
    public long timestamp;
    public String primary, secondary, doctor, emergency;

    public SosLog() {}

    public SosLog(String patientPhone, long timestamp, String primary, String secondary, String doctor, String emergency) {
        this.patientPhone = patientPhone;
        this.timestamp = timestamp;
        this.primary = primary;
        this.secondary = secondary;
        this.doctor = doctor;
        this.emergency = emergency;
    }
}
