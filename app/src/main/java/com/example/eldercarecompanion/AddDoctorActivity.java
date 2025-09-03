package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Locale;

public class AddDoctorActivity extends AppCompatActivity {

    EditText etName, etPhone, etEmail, etAddress, etHospital, etNotes;
    Spinner spinnerSpecialization, spinnerDisease;
    Button btnSave;
    DatabaseReference dbRef;
    private String Phone;
    @Override
    public void attachBaseContext(Context base) {
        SharedPreferences prefs = base.getSharedPreferences("Settings", MODE_PRIVATE);
        String lang = prefs.getString("App_Lang", "en"); // default English

        Locale newLocale = new Locale(lang);
        Locale.setDefault(newLocale);

        Configuration config = base.getResources().getConfiguration();
        config.setLocale(newLocale);

        Context newContext = base.createConfigurationContext(config);
        super.attachBaseContext(newContext);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_doctor);

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etName = findViewById(R.id.etDoctorName);
        spinnerSpecialization = findViewById(R.id.spinnerDoctorSpecialization);
        spinnerDisease = findViewById(R.id.spinnerDoctorDisease);
        etPhone = findViewById(R.id.etDoctorPhone);
        etEmail = findViewById(R.id.etDoctorEmail);
        etAddress = findViewById(R.id.etDoctorAddress);
        etHospital = findViewById(R.id.etDoctorHospital);
        etNotes = findViewById(R.id.etDoctorNotes);
        btnSave = findViewById(R.id.btnSaveDoctor);

        dbRef = FirebaseDatabase.getInstance("https://eldercarecompanion-default-rtdb.firebaseio.com/")
                .getReference("username").child(Phone).child("doctors");

        // Specializations
        String[] specializations = {
                "Select Specialization", "Cardiologist", "Dermatologist", "Neurologist",
                "Orthopedic", "Pediatrician", "ENT Specialist", "General Physician",
                "Psychiatrist", "Gynecologist", "Oncologist"
        };

        ArrayAdapter<String> specializationAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, specializations);
        specializationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialization.setAdapter(specializationAdapter);

        // Diseases
        String[] diseases = {
                "Select Disease", "Diabetes", "Hypertension", "Heart Disease",
                "Asthma", "Arthritis", "Migraine", "Thyroid Disorder",
                "Allergies", "Depression", "Cancer"
        };

        ArrayAdapter<String> diseaseAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, diseases);
        diseaseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDisease.setAdapter(diseaseAdapter);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String specialization = spinnerSpecialization.getSelectedItem().toString();
            String disease = spinnerDisease.getSelectedItem().toString();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String hospital = etHospital.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            if (name.isEmpty() || specialization.equals("Select Specialization") || disease.equals("Select Disease") ||
                    phone.isEmpty() || email.isEmpty() || address.isEmpty() ||
                    hospital.isEmpty() || notes.isEmpty()) {
                Toast.makeText(this, "Please fill all fields properly", Toast.LENGTH_SHORT).show();
                return;
            }

            Doctor newDoctor = new Doctor(name, specialization, disease, phone, email, address, hospital, notes);
            dbRef.push().setValue(newDoctor).addOnSuccessListener(unused -> {
                Toast.makeText(this, "Doctor added successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        });
    }
}
