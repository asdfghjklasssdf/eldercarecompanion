package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class SosContactsActivity extends AppCompatActivity {

    private EditText etPrimaryRelation, etPrimaryNumber,
            etSecondaryRelation, etSecondaryNumber,
            etDoctorRelation, etDoctorNumber,
            etEmergencyRelation, etEmergencyNumber;
    private Button btnSaveSos;

    private String Phone;  // ✅ dynamically received from intent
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
        setContentView(R.layout.activity_sos_contacts);

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        // Initialize views
        etPrimaryRelation = findViewById(R.id.etPrimaryRelation);
        etPrimaryNumber = findViewById(R.id.etPrimaryNumber);

        etSecondaryRelation = findViewById(R.id.etSecondaryRelation);
        etSecondaryNumber = findViewById(R.id.etSecondaryNumber);

        etDoctorRelation = findViewById(R.id.etDoctorRelation);
        etDoctorNumber = findViewById(R.id.etDoctorNumber);

        etEmergencyRelation = findViewById(R.id.etEmergencyRelation);
        etEmergencyNumber = findViewById(R.id.etEmergencyNumber);

        btnSaveSos = findViewById(R.id.btnSaveSos);

        loadSosContacts();

        btnSaveSos.setOnClickListener(v -> saveSosContacts());
    }

    private void loadSosContacts() {
        DatabaseReference sosRef = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("sosContacts");

        sosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    SosContacts.Contact primary = snapshot.child("primary").getValue(SosContacts.Contact.class);
                    SosContacts.Contact secondary = snapshot.child("secondary").getValue(SosContacts.Contact.class);
                    SosContacts.Contact doctor = snapshot.child("doctor").getValue(SosContacts.Contact.class);
                    SosContacts.Contact emergency = snapshot.child("emergency").getValue(SosContacts.Contact.class);

                    if (primary != null) {
                        etPrimaryRelation.setText(primary.relation);
                        etPrimaryNumber.setText(primary.number);
                    }
                    if (secondary != null) {
                        etSecondaryRelation.setText(secondary.relation);
                        etSecondaryNumber.setText(secondary.number);
                    }
                    if (doctor != null) {
                        etDoctorRelation.setText(doctor.relation);
                        etDoctorNumber.setText(doctor.number);
                    }
                    if (emergency != null) {
                        etEmergencyRelation.setText(emergency.relation);
                        etEmergencyNumber.setText(emergency.number);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SosContactsActivity.this, "Failed to load SOS contacts.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveSosContacts() {
        // Get input values
        String primaryRel = etPrimaryRelation.getText().toString().trim();
        String primaryNum = etPrimaryNumber.getText().toString().trim();

        String secondaryRel = etSecondaryRelation.getText().toString().trim();
        String secondaryNum = etSecondaryNumber.getText().toString().trim();

        String doctorRel = etDoctorRelation.getText().toString().trim();
        String doctorNum = etDoctorNumber.getText().toString().trim();

        String emergencyRel = etEmergencyRelation.getText().toString().trim();
        String emergencyNum = etEmergencyNumber.getText().toString().trim();

        // Simple validation (you can add regex for phone number)
        if (TextUtils.isEmpty(primaryRel) || TextUtils.isEmpty(primaryNum) ||
                TextUtils.isEmpty(secondaryRel) || TextUtils.isEmpty(secondaryNum) ||
                TextUtils.isEmpty(doctorRel) || TextUtils.isEmpty(doctorNum) ||
                TextUtils.isEmpty(emergencyRel) || TextUtils.isEmpty(emergencyNum)) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create contact objects
        SosContacts.Contact primary = new SosContacts.Contact(primaryRel, primaryNum);
        SosContacts.Contact secondary = new SosContacts.Contact(secondaryRel, secondaryNum);
        SosContacts.Contact doctor = new SosContacts.Contact(doctorRel, doctorNum);
        SosContacts.Contact emergency = new SosContacts.Contact(emergencyRel, emergencyNum);

        // Create SosContacts object
        SosContacts sosContacts = new SosContacts(primary, secondary, doctor, emergency);

        // Save to Firebase
        DatabaseReference sosRef = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("sosContacts");

        sosRef.setValue(sosContacts).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(SosContactsActivity.this, "SOS Contacts saved successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(SosContactsActivity.this, "Failed to save SOS Contacts", Toast.LENGTH_SHORT).show();
            }
        });
    }
}