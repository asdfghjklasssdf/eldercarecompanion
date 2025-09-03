package com.example.eldercarecompanion;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class MedicineReminderActivity extends AppCompatActivity {

    private EditText edtMedicineName, edtBrand, edtForm, edtDisease, edtDose, edtDays;
    private TextView txtTime;
    private Switch switchReminder;
    private Button btnSave;

    private String Phone; // Replace with actual user phone
    private String reminderId;
    private AlarmManager alarmManager;

    private int hour = 9, minute = 0; // Default time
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
        setContentView(R.layout.activity_medicine_reminder);

        edtMedicineName = findViewById(R.id.edtMedicineName);
        edtBrand = findViewById(R.id.edtBrand);
        edtForm = findViewById(R.id.edtForm);
        edtDisease = findViewById(R.id.edtDisease);
        edtDose = findViewById(R.id.edtDose);
        edtDays = findViewById(R.id.edtDays);
        txtTime = findViewById(R.id.txtTime);
        switchReminder = findViewById(R.id.switchReminder);
        btnSave = findViewById(R.id.btnSave);

        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // ✅ Get userPhone from intent
        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone number is missing", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        reminderId = getIntent().getStringExtra("reminderId");

        if (reminderId != null) {
            loadExistingReminder(reminderId);
        }

        txtTime.setOnClickListener(v -> showTimePicker());

        btnSave.setOnClickListener(v -> saveReminder());

        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            txtTime.setEnabled(isChecked);
        });
    }

    private void loadExistingReminder(String id) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("medicineReminders")
                .child(id);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                MedicineReminder reminder = snapshot.getValue(MedicineReminder.class);
                if (reminder != null) {
                    edtMedicineName.setText(reminder.medicineName);
                    edtBrand.setText(reminder.brand);
                    edtForm.setText(reminder.form);
                    edtDisease.setText(reminder.disease);
                    edtDose.setText(reminder.dose);
                    edtDays.setText(String.valueOf(reminder.numberOfDays));
                    txtTime.setText(reminder.time);
                    switchReminder.setChecked(reminder.reminderEnabled);

                    String[] timeParts = reminder.time.split(":");
                    if (timeParts.length == 2) {
                        hour = Integer.parseInt(timeParts[0]);
                        minute = Integer.parseInt(timeParts[1]);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MedicineReminderActivity.this, "Failed to load reminder", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showTimePicker() {
        TimePickerDialog picker = new TimePickerDialog(this, (TimePicker view, int h, int m) -> {
            hour = h;
            minute = m;
            String timeString = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            txtTime.setText(timeString);
        }, hour, minute, true);
        picker.show();
    }

    private void saveReminder() {
        String medicineName = edtMedicineName.getText().toString().trim();
        String brand = edtBrand.getText().toString().trim();
        String form = edtForm.getText().toString().trim();
        String disease = edtDisease.getText().toString().trim();
        String dose = edtDose.getText().toString().trim();
        String daysStr = edtDays.getText().toString().trim();
        String time = txtTime.getText().toString();

        if (medicineName.isEmpty()) {
            edtMedicineName.setError("Enter medicine name");
            edtMedicineName.requestFocus();
            return;
        }
        if (daysStr.isEmpty()) {
            edtDays.setError("Enter number of days");
            edtDays.requestFocus();
            return;
        }

        int numberOfDays;
        try {
            numberOfDays = Integer.parseInt(daysStr);
        } catch (NumberFormatException e) {
            edtDays.setError("Invalid number");
            edtDays.requestFocus();
            return;
        }

        boolean reminderEnabled = switchReminder.isChecked();

        String id = reminderId != null ? reminderId : UUID.randomUUID().toString();

        MedicineReminder reminder = new MedicineReminder(id, medicineName, brand, form, disease, dose, numberOfDays, time, reminderEnabled);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("medicineReminders")
                .child(id);

        ref.setValue(reminder).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show();

            if (reminderEnabled) {
                setAlarm(reminder);
            } else {
                cancelAlarm(reminder);
            }

            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show();
        });
    }

    private void setAlarm(MedicineReminder reminder) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("medicineName", reminder.medicineName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, reminder.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1); // Set for next day if time passed
        }

        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pendingIntent);
    }

    private void cancelAlarm(MedicineReminder reminder) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, reminder.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }
}
