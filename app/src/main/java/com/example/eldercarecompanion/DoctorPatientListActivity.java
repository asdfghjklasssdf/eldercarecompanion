/*package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.util.*;

public class DoctorPatientListActivity extends AppCompatActivity {

    ListView patientListView;
    ArrayList<String> patientNames = new ArrayList<>();
    ArrayList<String> patientPhones = new ArrayList<>();
    ArrayAdapter<String> adapter;

    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("username");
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
        setContentView(R.layout.activity_doctor_patient_list);

        patientListView = findViewById(R.id.patientListView);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, patientNames);
        patientListView.setAdapter(adapter);

        fetchAllPatients();

        patientListView.setOnItemClickListener((parent, view, position, id) -> {
            String phone = patientPhones.get(position);
            Intent intent = new Intent(this, PatientProgressActivity.class);
            intent.putExtra("phoneNumber", phone);
            startActivity(intent);
        });
    }

    private void fetchAllPatients() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                patientNames.clear();
                patientPhones.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    String role = snap.child("role").getValue(String.class);
                    if ("Patient".equalsIgnoreCase(role)) {
                        String first = snap.child("firstName").getValue(String.class);
                        String last = snap.child("lastName").getValue(String.class);
                        String phone = snap.getKey();

                        patientNames.add(first + " " + last + "\n📞 " + phone);
                        patientPhones.add(phone);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}*/
package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
        import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

        import java.util.*;

public class DoctorPatientListActivity extends AppCompatActivity {

    ListView patientListView;
    ArrayList<String> patientNames = new ArrayList<>();
    ArrayList<String> patientPhones = new ArrayList<>();
    ArrayAdapter<String> adapter;

    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("username");

    @Override
    public void attachBaseContext(Context base) {
        SharedPreferences prefs = base.getSharedPreferences("Settings", MODE_PRIVATE);
        String lang = prefs.getString("App_Lang", "en");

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
        setContentView(R.layout.activity_doctor_patient_list);

        patientListView = findViewById(R.id.patientListView);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, patientNames);
        patientListView.setAdapter(adapter);

        fetchAllPatients();

        patientListView.setOnItemClickListener((parent, view, position, id) -> {
            String phone = patientPhones.get(position);
            Intent intent = new Intent(this, PatientProgressActivity.class);
            intent.putExtra("phoneNumber", phone);
            startActivity(intent);
        });
    }

    private void fetchAllPatients() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                patientNames.clear();
                patientPhones.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    String role = snap.child("role").getValue(String.class);
                    if ("Patient".equalsIgnoreCase(role)) {
                        String first = snap.child("firstName").getValue(String.class);
                        String last = snap.child("lastName").getValue(String.class);
                        String phone = snap.getKey();

                        String displayName = (first + " " + last).trim();
                        String combinedInfo = displayName + "\n📞 " + phone;

                        // Translate each item before adding to the list
                        translateAndAddPatient(combinedInfo, phone);
                    }
                }
            }

            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DoctorPatientListActivity.this, "Failed to load patients", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void translateAndAddPatient(String originalText, String phone) {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        TranslationHelper.translateText(originalText, langCode, translated -> {
            patientNames.add(translated);
            patientPhones.add(phone);
            adapter.notifyDataSetChanged();
        });
    }
}
