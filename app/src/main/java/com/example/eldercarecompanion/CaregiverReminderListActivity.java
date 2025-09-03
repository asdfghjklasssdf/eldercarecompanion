package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.firebase.database.*;
import java.util.*;

public class CaregiverReminderListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private List<CaregiverReminder> list;
    private CaregiverReminderAdapter adapter;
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
        setContentView(R.layout.activity_list_caregiver_reminders);

        // 🔁 Get phone number from Intent
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recyclerViewCaregiverReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new CaregiverReminderAdapter(list);
        recyclerView.setAdapter(adapter);

        loadFromFirebase();
    }

    private void loadFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("caregiverReminders");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    CaregiverReminder r = ds.getValue(CaregiverReminder.class);
                    if (r != null) list.add(r);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CaregiverReminderListActivity.this, "Error loading reminders", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
