package com.example.eldercarecompanion;

import static androidx.core.content.ContextCompat.getSystemService;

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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class patientDashboardActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_patientdashboard);
        titleDashboard = findViewById(R.id.titleDashboard);

        // Top AppBar Buttons
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);

        // Top Rectangle Buttons
        btnReminder = findViewById(R.id.btnReminder);
        FloatingActionButton btnCheckIn = findViewById(R.id.btnCheckIn);

        // Grid Buttons
        btnBox1 = findViewById(R.id.btnBox1); // Health Info
        btnBox2 = findViewById(R.id.btnBox2); // Chat
        btnBox3 = findViewById(R.id.btnBox3); // Reports
        btnBox4 = findViewById(R.id.btnBox4); // Doctors

        // Bottom Nav
        navHome = findViewById(R.id.nav_home);
        navMedicine = findViewById(R.id.nav_medicine);
        navCalendar = findViewById(R.id.nav_calendar);
        navUsers = findViewById(R.id.nav_users);
        navSettings = findViewById(R.id.nav_settings);

        // Get phone number from intent
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchUserNameFromFirebase();

        // Click Actions
        btnEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(this, SosActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(this, LanguageSelectionActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });//LanguageSelectionActivity   CheckInActivity

        btnReminder.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatBotActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnCheckIn.setOnClickListener(v -> {
            Intent intent = new Intent(this, HealthFormActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox1.setOnClickListener(v -> {
            Intent intent = new Intent(this, CaregiverReminderActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox2.setOnClickListener(v -> {
            Intent intent = new Intent(this, NutritionTipsActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox3.setOnClickListener(v -> {
            Intent intent = new Intent(this, ContactUsActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnBox4.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExercisePlansActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navHome.setOnClickListener(view -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
//patientDashboardActivity  patientDashboardActivity
        navMedicine.setOnClickListener(view -> {
            Intent intent = new Intent(this, MedicineReminderListActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navCalendar.setOnClickListener(view -> {
            Intent intent = new Intent(this, AppointmentListActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navUsers.setOnClickListener(view -> {
            Intent intent = new Intent(this, LifeNotesActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        navSettings.setOnClickListener(view -> {
            Intent intent = new Intent(this, AccountActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
    }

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
                Toast.makeText(patientDashboardActivity.this, "Unable to load name", Toast.LENGTH_SHORT).show();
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

