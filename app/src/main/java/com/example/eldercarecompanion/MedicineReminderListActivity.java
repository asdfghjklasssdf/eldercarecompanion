package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicineReminderListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<MedicineReminder> reminderList;
    private MedicineAdapter adapter;
    private String Phone; // ✅ Declare without hardcoding
    Button btnEmergency, btnLanguage;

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
        setContentView(R.layout.activity_medicine_reminder_list);

        // ✅ Get phone number from intent
        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone number is missing", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);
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
        recyclerView = findViewById(R.id.recyclerViewReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        reminderList = new ArrayList<>();
        adapter = new MedicineAdapter(reminderList, this, Phone); // ✅ correc
        recyclerView.setAdapter(adapter);

        findViewById(R.id.fabAddReminder).setOnClickListener(v -> {
            Intent intent = new Intent(this, MedicineReminderActivity.class);
            intent.putExtra("phoneNumber", Phone); // Optional: pass phone to next activity
            startActivity(intent);
        });

        fetchRemindersFromFirebase();
    }


    private void fetchRemindersFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("medicineReminders");

        ref.addValueEventListener(new ValueEventListener() {  // Using continuous listener to update list on changes
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reminderList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    MedicineReminder reminder = ds.getValue(MedicineReminder.class);
                    if (reminder != null) {
                        reminderList.add(reminder);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MedicineReminderListActivity.this, "Error loading reminders", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchRemindersFromFirebase();
    }
}
