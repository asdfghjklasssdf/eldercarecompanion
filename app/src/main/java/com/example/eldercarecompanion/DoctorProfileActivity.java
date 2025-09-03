package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DoctorProfileActivity extends AppCompatActivity {

    EditText etPhone, etEmail, etAddress, etHospital, etNotes;
    Spinner spinnerSpecialization, spinnerDisease;
    Button btnSave;

    String phone;

    String[] specializations = {"General", "Cardiologist", "Dermatologist", "Neurologist", "Psychiatrist"};
    String[] diseases = {"Diabetes", "Hypertension", "Asthma", "Depression", "Heart Disease"};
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
        setContentView(R.layout.activity_doctor_profile);

        // Get passed phone number
        phone = getIntent().getStringExtra("phoneNumber");
        if (phone == null || phone.isEmpty()) {
            Toast.makeText(this, "Doctor phone number missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // UI elements
        etPhone = findViewById(R.id.etDoctorPhone);
        etEmail = findViewById(R.id.etDoctorEmail);
        etAddress = findViewById(R.id.etDoctorAddress);
        etHospital = findViewById(R.id.etDoctorHospital);
        etNotes = findViewById(R.id.etDoctorNotes);
        spinnerSpecialization = findViewById(R.id.spinnerDoctorSpecialization);
        spinnerDisease = findViewById(R.id.spinnerDoctorDisease);
        btnSave = findViewById(R.id.btnSaveDoctor);

        // Set up spinners
        ArrayAdapter<String> specializationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, specializations);
        ArrayAdapter<String> diseaseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, diseases);
        spinnerSpecialization.setAdapter(specializationAdapter);
        spinnerDisease.setAdapter(diseaseAdapter);

        btnSave.setOnClickListener(v -> saveDoctorDetails());
    }

    private void saveDoctorDetails() {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("username").child(phone);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(DoctorProfileActivity.this, "Doctor not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String firstName = snapshot.child("firstName").getValue(String.class);
                String lastName = snapshot.child("lastName").getValue(String.class);
                String doctorPhone = snapshot.child("phone").getValue(String.class);  // ✅ Auto-fetched phone
                String fullName = ((firstName != null) ? firstName : "") + " " + ((lastName != null) ? lastName : "");

                Map<String, Object> doctorDetails = new HashMap<>();
                doctorDetails.put("name", fullName.trim());
                doctorDetails.put("phone", doctorPhone != null ? doctorPhone : phone);  // fallback to passed phone
                doctorDetails.put("specialization", spinnerSpecialization.getSelectedItem().toString());
                doctorDetails.put("disease", spinnerDisease.getSelectedItem().toString());
                doctorDetails.put("email", etEmail.getText().toString().trim());
                doctorDetails.put("address", etAddress.getText().toString().trim());
                doctorDetails.put("hospital", etHospital.getText().toString().trim());
                doctorDetails.put("notes", etNotes.getText().toString().trim());

                FirebaseDatabase.getInstance().getReference("username")
                        .child(phone)
                        .child("details")
                        .setValue(doctorDetails)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(DoctorProfileActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(DoctorProfileActivity.this, "Failed to save profile", Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DoctorProfileActivity.this, "Database error", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
