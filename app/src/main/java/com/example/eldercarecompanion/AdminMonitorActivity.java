package com.example.eldercarecompanion;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import java.util.*;

public class AdminMonitorActivity extends AppCompatActivity {

    EditText etUsername;
    Spinner spinnerRole, spinnerDoctor, spinnerStatus;
    ListView listViewAppointments;

    ArrayList<Appointment> appointmentList = new ArrayList<>();
    ArrayAdapter<String> displayAdapter;
    private String Phone;
    Button  btnEmergency, btnLanguage;

    DatabaseReference ref;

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
        setContentView(R.layout.activity_admin_monitor);
        // 🔁 Retrieve phone number from Intent
        Phone = getIntent().getStringExtra("phoneNumber");

        // ✅ Handle missing phone number
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etUsername = findViewById(R.id.etUsername);
        spinnerRole = findViewById(R.id.spinnerRole);
        spinnerDoctor = findViewById(R.id.spinnerDoctor);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        listViewAppointments = findViewById(R.id.listViewAppointments);

        ref = FirebaseDatabase.getInstance().getReference("appointments_by_doctor");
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
        setupSpinners();
        setupSearchListener();
        fetchDoctors();  // Load doctors & appointments

        // ✅ Handle long click on item (update/delete)
        listViewAppointments.setOnItemLongClickListener((parent, view, position, id) -> {
            Appointment appt = appointmentList.get(position);
            showOptionsDialog(appt);
            return true;
        });
    }

    private void setupSpinners() {
        String[] roles = {"Doctor", "Patient", "Admin"};
        spinnerRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));

        String[] statuses = {"All", "Pending", "Confirmed", "Cancelled"};
        spinnerStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        spinnerRole.setOnItemSelectedListener(new FilterListener());
        spinnerStatus.setOnItemSelectedListener(new FilterListener());
        spinnerDoctor.setOnItemSelectedListener(new FilterListener());
    }

    private void setupSearchListener() {
        etUsername.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchDoctors() {
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Set<String> doctorNames = new HashSet<>();
                for (DataSnapshot docSnap : snapshot.getChildren()) {
                    for (DataSnapshot apptSnap : docSnap.getChildren()) {
                        String doc = apptSnap.child("doctor").getValue(String.class);
                        if (doc != null) doctorNames.add(doc);
                    }
                }

                List<String> list = new ArrayList<>(doctorNames);
                Collections.sort(list);
                list.add(0, "All Doctors");

                spinnerDoctor.setAdapter(new ArrayAdapter<>(AdminMonitorActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, list));

                fetchAppointments();  // Now load appointment data
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private void fetchAppointments() {
        appointmentList.clear();

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot doctorSnapshot) {
                for (DataSnapshot doctorSnap : doctorSnapshot.getChildren()) {
                    for (DataSnapshot apptSnap : doctorSnap.getChildren()) {
                        Appointment appt = apptSnap.getValue(Appointment.class);
                        if (appt != null) {
                            if (appt.status == null || appt.status.isEmpty()) appt.status = "Pending";
                            appointmentList.add(appt);
                        }
                    }
                }
                applyFilters();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private void applyFilters() {
        String role = spinnerRole.getSelectedItem() != null ? spinnerRole.getSelectedItem().toString() : "";
        String keyword = etUsername.getText().toString().trim().toLowerCase();
        String selectedDoctor = spinnerDoctor.getSelectedItem() != null ? spinnerDoctor.getSelectedItem().toString() : "";
        String selectedStatus = spinnerStatus.getSelectedItem() != null ? spinnerStatus.getSelectedItem().toString() : "";

        List<String> displayList = new ArrayList<>();

        for (Appointment a : appointmentList) {
            boolean matches = true;

            if (!keyword.isEmpty()) {
                boolean found = false;

                if (role.equals("Doctor") && a.doctor != null && a.doctor.toLowerCase().contains(keyword))
                    found = true;
                else if (role.equals("Patient") && a.name != null && a.name.toLowerCase().contains(keyword))
                    found = true;
                else if (a.phone != null && a.phone.contains(keyword))
                    found = true;

                if (!found) matches = false;
            }

            if (!selectedDoctor.equals("All Doctors") && (a.doctor == null || !a.doctor.equals(selectedDoctor)))
                matches = false;

            if (!selectedStatus.equals("All") && (a.status == null || !a.status.equalsIgnoreCase(selectedStatus)))
                matches = false;

            if (matches) {
                displayList.add(
                        "👨‍⚕ Doctor: " + (a.doctor != null ? a.doctor : "N/A") +
                                "\n🧑‍⚕ Patient: " + (a.name != null ? a.name : "N/A") +
                                "\n📞 Phone: " + (a.phone != null ? a.phone : "N/A") +
                                "\n📅 Date: " + (a.date != null ? a.date : "N/A") +
                                "  🕒 " + (a.time != null ? a.time : "N/A") +
                                "\n📌 Status: " + (a.status != null ? a.status : "N/A") +
                                "\n📍 Location: " + (a.location != null ? a.location : "N/A") +
                                "\n📝 Notes: " + (a.notes != null ? a.notes : "None") +
                                "\n🚨 Emergency: " + (a.emergency ? "Yes" : "No")
                );
            }
        }

        displayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewAppointments.setAdapter(displayAdapter);
    }

    // ✅ Show dialog with update/delete options
    private void showOptionsDialog(Appointment appt) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Manage Appointment")
                .setItems(new String[]{"Update Status", "Delete Appointment"}, (dialog, which) -> {
                    if (which == 0) {
                        showStatusDialog(appt);
                    } else if (which == 1) {
                        deleteAppointment(appt);
                    }
                })
                .show();
    }

    // ✅ Update appointment status
    private void showStatusDialog(Appointment appt) {
        String[] statuses = {"Pending", "Confirmed", "Cancelled"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Status")
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    DatabaseReference updateRef = FirebaseDatabase.getInstance()
                            .getReference("appointments_by_doctor")
                            .child(appt.doctor)
                            .child(appt.date + "_" + appt.time); // assumes key structure

                    // ✅ First update the status
                    updateRef.child("status").setValue(newStatus)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();

                                // ✅ Then remove the appointment
                                updateRef.removeValue()
                                        .addOnSuccessListener(aVoid2 ->
                                                Toast.makeText(this, "Appointment removed", Toast.LENGTH_SHORT).show());

                                // ✅ Refresh list
                                fetchAppointments();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .show();
    }


    // ✅ Delete appointment
    private void deleteAppointment(Appointment appt) {
        DatabaseReference deleteRef = FirebaseDatabase.getInstance()
                .getReference("appointments_by_doctor")
                .child(appt.doctor)
                .child(appt.date + "_" + appt.time); // assumes key structure
        deleteRef.removeValue();
        Toast.makeText(this, "Appointment deleted", Toast.LENGTH_SHORT).show();
        fetchAppointments();
    }

    private class FilterListener implements AdapterView.OnItemSelectedListener {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) { applyFilters(); }
        @Override public void onNothingSelected(AdapterView<?> parent) {}
    }
}
