package com.example.eldercarecompanion;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    Button btnSOS, btnEmergency, btnLanguage;
    Button btnReminder, btnCheckIn;
    Button btnBox1, btnBox2, btnBox3, btnBox4;
    ImageView navHome, navMedicine, navCalendar, navUsers, navSettings;
    String Phone;
    String userPhoneNo;
    TextView titleDashboard;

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
        setContentView(R.layout.activity_dashboard);

        // Top AppBar Views
        titleDashboard = findViewById(R.id.titleDashboard);
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);

        // Main Buttons
        btnReminder = findViewById(R.id.btnReminder);

        btnBox1 = findViewById(R.id.btnBox1);
        btnBox2 = findViewById(R.id.btnBox2);
        btnBox3 = findViewById(R.id.btnBox3);
        btnBox4 = findViewById(R.id.btnBox4);
        FloatingActionButton btnCheckIn = findViewById(R.id.btnCheckIn);

        // Bottom Navigation
        navHome = findViewById(R.id.nav_home);
        navMedicine = findViewById(R.id.nav_medicine);
        navCalendar = findViewById(R.id.nav_calendar);
        navUsers = findViewById(R.id.nav_users);
        navSettings = findViewById(R.id.nav_settings);

        // Get phone number
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔸 Load user's name to AppBar
        fetchUserNameFromFirebase();

        // Emergency Button
        btnEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(this, SosActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        // Language Button
        btnLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        // Rectangle buttons
        btnReminder.setOnClickListener(v -> {
            Intent intent = new Intent(this, MedicineReminderListActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnCheckIn.setOnClickListener(v -> {
            Intent intent = new Intent(this, HealthFormActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });//CheckInActivity,HealthPredictorActivity

        // Grid cards
        btnBox1.setOnClickListener(v -> {
            Intent intent = new Intent(this, SosHistoryActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox2.setOnClickListener(v -> {
            Intent intent = new Intent(this, LifeNotesActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox3.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorPatientListActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox4.setOnClickListener(v -> {
            Intent intent = new Intent(this, HealthPredictorActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
//ChatActivity AdminSosLogsActivity
        // Bottom Nav
        navHome.setOnClickListener(view -> {
            Intent intent = new Intent(this, DoctorProfileActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navMedicine.setOnClickListener(view -> {
            Intent intent = new Intent(this, AllDoctorAppointmentsActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navCalendar.setOnClickListener(view -> {
            Intent intent = new Intent(this, AppointmentListActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navUsers.setOnClickListener(view -> {
            Intent intent = new Intent(this, LanguageSelectionActivity.class);
            intent.putExtra("phoneNumber", Phone);  // ✅ Correct
            startActivity(intent);
        });//   LifeNotesActivity ChatActivity

        navSettings.setOnClickListener(view -> {
            Intent intent = new Intent(this, AccountActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
    }


    // 🔹 Fetch full name and show in title bar
    private void fetchUserNameFromFirebase() {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String firstName = snapshot.child("firstName").getValue(String.class);
                    if (firstName != null && !firstName.trim().isEmpty()) {
                        titleDashboard.setText("Welcome, " + firstName.trim() + "!");
                    } else {
                        titleDashboard.setText("Welcome!");
                    }
                } else {
                    titleDashboard.setText("Welcome!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                titleDashboard.setText("Welcome!");
                Toast.makeText(DashboardActivity.this, "Unable to load name", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "med_channel",
                    "Medicine Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
}
