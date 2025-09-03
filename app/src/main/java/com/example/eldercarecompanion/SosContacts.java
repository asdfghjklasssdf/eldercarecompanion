package com.example.eldercarecompanion;

public class SosContacts {
    public Contact primary;
    public Contact secondary;
    public Contact doctor;
    public Contact emergency;

    public SosContacts() { }

    public SosContacts(Contact primary, Contact secondary, Contact doctor, Contact emergency) {
        this.primary = primary;
        this.secondary = secondary;
        this.doctor = doctor;
        this.emergency = emergency;
    }

    public static class Contact {
        public String relation;
        public String number;

        public Contact() { }

        public Contact(String relation, String number) {
            this.relation = relation;
            this.number = number;
        }
    }
}
