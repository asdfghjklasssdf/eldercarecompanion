package com.example.eldercarecompanion;

import android.app.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.util.*;

public class CaregiverReminderActivity extends AppCompatActivity {

    private EditText etTask;
    private TextView tvTime;
    private Switch switchEnabled;
    private Button btnSave;
    private String selectedTime = "09:00";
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
        setContentView(R.layout.activity_add_caregiver_reminder);

        // 🔁 Get phone number from Intent
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etTask = findViewById(R.id.etTask);
        tvTime = findViewById(R.id.tvTime);
        switchEnabled = findViewById(R.id.switchEnabled);
        btnSave = findViewById(R.id.btnSaveReminder);

        tvTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime = String.format("%02d:%02d", hour, minute);
                tvTime.setText(selectedTime);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true);
            dialog.show();
        });

        btnSave.setOnClickListener(v -> saveReminder());
    }

    private void saveReminder() {
        String task = etTask.getText().toString().trim();
        boolean enabled = switchEnabled.isChecked();

        if (task.isEmpty()) {
            Toast.makeText(this, "Enter task", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = UUID.randomUUID().toString();
        CaregiverReminder reminder = new CaregiverReminder(id, task, selectedTime, enabled);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("caregiverReminders")
                .child(id);

        ref.setValue(reminder)
                .addOnSuccessListener(unused -> Toast.makeText(this, "Reminder Saved", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show());

        if (enabled)
            CaregiverAlarmUtils.setAlarm(this, reminder);
        else
            CaregiverAlarmUtils.cancelAlarm(this, reminder);

        finish();
    }
}
