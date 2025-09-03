package com.example.eldercarecompanion;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eldercarecompanion.TranslationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import java.util.*;

public class AppointmentListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAddAppointment;
    DatabaseReference appointmentsRef;
    String Phone;

    List<Appointment> appointmentList = new ArrayList<>();
    AppointmentAdapter adapter;
    String currentLangCode;
    Button btnEmergency, btnLanguage;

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
        setContentView(R.layout.activity_appointment_list);

        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        currentLangCode = prefs.getString("App_Lang", "en");

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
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
        recyclerView = findViewById(R.id.recyclerViewAppointments);
        fabAddAppointment = findViewById(R.id.fabAddAppointment);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(appointmentList);
        recyclerView.setAdapter(adapter);

        appointmentsRef = FirebaseDatabase.getInstance().getReference("appointments_by_user").child(Phone);

        loadAppointments();
        listenForAppointmentUpdates(Phone);

        fabAddAppointment.setOnClickListener(v -> {
            Intent intent = new Intent(AppointmentListActivity.this, NewAppointmentActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
    }

    private void loadAppointments() {
        appointmentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                appointmentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Appointment appointment = ds.getValue(Appointment.class);
                    if (appointment != null) {
                        appointmentList.add(appointment);
                    }
                }

                Collections.sort(appointmentList, (a1, a2) -> {
                    if (a1.emergency != a2.emergency)
                        return a1.emergency ? -1 : 1;
                    return 0;
                });

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AppointmentListActivity.this, "Failed to load appointments", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void listenForAppointmentUpdates(String userPhone) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("appointments_by_user").child(userPhone);
        ref.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String prev) {
                Appointment appt = snapshot.getValue(Appointment.class);
                if (appt != null && appt.status != null) {
                    showLocalNotification("Appointment Status", "Your appointment is now " + appt.status);
                }
            }
            @Override public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String prev) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String prev) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showLocalNotification(String title, String message) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "appt_status_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Appointment Status", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true);
        manager.notify(new Random().nextInt(), builder.build());
    }

    class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {
        List<Appointment> appointments;

        AppointmentAdapter(List<Appointment> list) {
            this.appointments = list;
        }

        @NonNull
        @Override
        public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, parent, false);
            return new AppointmentViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
            Appointment appt = appointments.get(position);

            String baseTitle = appt.name + " - " + appt.doctor;
            String baseDetail = "📅 " + appt.date + " at " + appt.time +
                    "\n📞 " + appt.phone +
                    "\nStatus: " + (appt.status != null ? appt.status : "Pending") +
                    (appt.emergency ? " | 🚨 Emergency" : "") +
                    (appt.reminder ? " | 🔔 Reminder ON" : "");

            TranslationHelper.translateText(baseTitle, currentLangCode, holder.text1::setText);
            TranslationHelper.translateText(baseDetail, currentLangCode, holder.text2::setText);

            if ("Confirmed".equalsIgnoreCase(appt.status)) {
                holder.text1.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else if ("Cancelled".equalsIgnoreCase(appt.status)) {
                holder.text1.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                holder.text1.setTextColor(getResources().getColor(android.R.color.black));
            }
        }

        @Override
        public int getItemCount() {
            return appointments.size();
        }

        class AppointmentViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;

            public AppointmentViewHolder(@NonNull View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
