package com.example.eldercarecompanion;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.*;

public class NewAppointmentActivity extends AppCompatActivity {

    Spinner spinnerDisease, spinnerDoctors;
    EditText etName, etDate, etTime, etPhone, etLocation, etNotes;
    Switch switchReminder, switchEmergency;
    Button btnSave;
    LinearLayout step1Layout, step2Layout, step3Layout;

    DatabaseReference rootRef, doctorsRef;
    String Phone;
    List<Doctor> filteredDoctors = new ArrayList<>();

    String[] diseases = {
            "Diabetes", "Hypertension", "Asthma", "Depression", "Heart Disease"
    };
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
        setContentView(R.layout.activity_new_appointment);

        spinnerDisease = findViewById(R.id.spinnerDisease);
        spinnerDoctors = findViewById(R.id.spinnerDoctors);
        etName = findViewById(R.id.etName);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etPhone = findViewById(R.id.etPhone);
        etLocation = findViewById(R.id.etLocation);
        etNotes = findViewById(R.id.etNotes);
        switchReminder = findViewById(R.id.switchReminder);
        switchEmergency = findViewById(R.id.switchEmergency);
        btnSave = findViewById(R.id.btnSaveAppointment);
        step1Layout = findViewById(R.id.step1Layout);
        step2Layout = findViewById(R.id.step2Layout);
        step3Layout = findViewById(R.id.step3Layout);

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        rootRef = FirebaseDatabase.getInstance().getReference();
        doctorsRef = rootRef.child("username").child(Phone).child("doctors");

        ArrayAdapter<String> diseaseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, diseases);
        spinnerDisease.setAdapter(diseaseAdapter);

        spinnerDisease.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    step2Layout.setVisibility(View.GONE);
                    step3Layout.setVisibility(View.GONE);
                } else {
                    step2Layout.setVisibility(View.VISIBLE);
                    step3Layout.setVisibility(View.GONE);
                    loadDoctorsByDisease(diseases[position]);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerDoctors.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < filteredDoctors.size()) {
                    step3Layout.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveAppointment());
    }

    private void loadDoctorsByDisease(String disease) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("username");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                filteredDoctors.clear();
                List<String> displayNames = new ArrayList<>();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String role = ds.child("role").getValue(String.class);
                    if (!"Doctor".equals(role)) continue;

                    String diseaseTreated = ds.child("details").child("disease").getValue(String.class);
                    if (diseaseTreated != null && diseaseTreated.equalsIgnoreCase(disease)) {
                        Doctor doctor = new Doctor();
                        doctor.name = ds.child("firstName").getValue(String.class) + " " +
                                ds.child("lastName").getValue(String.class);
                        doctor.phone = ds.getKey(); // doctor ID (phone number)
                        doctor.disease = diseaseTreated;
                        filteredDoctors.add(doctor);
                        displayNames.add("Dr. " + doctor.name);
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(NewAppointmentActivity.this,
                        android.R.layout.simple_spinner_item, displayNames);
                spinnerDoctors.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(NewAppointmentActivity.this, "Failed to load doctors", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> etDate.setText(d + "/" + (m + 1) + "/" + y),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, h, m) -> etTime.setText(String.format("%02d:%02d", h, m)),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void saveAppointment() {
        int doctorIndex = spinnerDoctors.getSelectedItemPosition();
        if (doctorIndex < 0 || doctorIndex >= filteredDoctors.size()) {
            Toast.makeText(this, "Please select a valid doctor", Toast.LENGTH_SHORT).show();
            return;
        }

        Doctor selectedDoctor = filteredDoctors.get(doctorIndex);
        String doctorName = selectedDoctor.name;
        String doctorPhone = selectedDoctor.phone;

        String name = etName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        boolean reminder = switchReminder.isChecked();
        boolean emergency = switchEmergency.isChecked();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(date) || TextUtils.isEmpty(time) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String key = rootRef.push().getKey();
        Map<String, Object> appointment = new HashMap<>();
        appointment.put("name", name);
        appointment.put("doctor", doctorName);
        appointment.put("date", date);
        appointment.put("time", time);
        appointment.put("phone", phone);
        appointment.put("reminder", reminder);
        appointment.put("location", location);
        appointment.put("notes", notes);
        appointment.put("emergency", emergency);

        Map<String, Object> updates = new HashMap<>();
        updates.put("/appointments_by_user/" + Phone + "/" + key, appointment);
        updates.put("/appointments_by_doctor/" + doctorPhone + "/" + key, appointment);

        rootRef.updateChildren(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Appointment saved successfully", Toast.LENGTH_SHORT).show();

                // ✅ Local Reminder
                if (reminder) {
                    Calendar cal = Calendar.getInstance();
                    try {
                        String[] dateParts = date.split("/");
                        String[] timeParts = time.split(":");

                        int day = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]) - 1;
                        int year = Integer.parseInt(dateParts[2]);
                        int hour = Integer.parseInt(timeParts[0]);
                        int minute = Integer.parseInt(timeParts[1]);

                        cal.set(year, month, day, hour, minute, 0);
                        long triggerMillis = cal.getTimeInMillis();

                        ReminderUtils.scheduleLocalReminder(this, triggerMillis, doctorName);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // ✅ Save FCM Token
                FirebaseMessaging.getInstance().getToken().addOnCompleteListener(tokenTask -> {
                    if (tokenTask.isSuccessful()) {
                        String token = tokenTask.getResult();
                        FirebaseDatabase.getInstance().getReference()
                                .child("tokens")
                                .child(phone)
                                .child("fcmToken")
                                .setValue(token);
                    }
                 });

                finish();
            } else {
                Toast.makeText(this, "Failed to save appointment", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
