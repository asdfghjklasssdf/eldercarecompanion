package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllDoctorAppointmentsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<String> doctorPhones = new ArrayList<>();
    DoctorListAdapter adapter;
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
        setContentView(R.layout.activity_all_doctors_appointments2);

        recyclerView = findViewById(R.id.recyclerViewDoctors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new DoctorListAdapter(doctorPhones, this::openDoctorAppointments);
        recyclerView.setAdapter(adapter);

        loadDoctors();
    }

    private void loadDoctors() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username");

        ref.orderByChild("role").equalTo("Doctor").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                doctorPhones.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    doctorPhones.add(ds.getKey()); // phone number
                }
                adapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AllDoctorAppointmentsActivity.this, "Error loading doctors", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openDoctorAppointments(String doctorPhone) {
        Intent intent = new Intent(this, DoctorAppointmentListActivity.class);
        intent.putExtra("phoneNumber", doctorPhone);  // 🔁 dynamic pass
        startActivity(intent);
    }
}
