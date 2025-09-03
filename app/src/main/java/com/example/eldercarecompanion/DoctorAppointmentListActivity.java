package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.*;

public class DoctorAppointmentListActivity extends AppCompatActivity {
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
    RecyclerView recyclerView;
    String doctorPhone;
    DatabaseReference appointmentsRef;
    List<Appointment> appointmentList = new ArrayList<>();
    DoctorAppointmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_list);

        doctorPhone = getIntent().getStringExtra("phoneNumber");
        if (doctorPhone == null || doctorPhone.isEmpty()) {
            Toast.makeText(this, "Doctor ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recyclerViewAppointments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DoctorAppointmentAdapter(appointmentList, this);
        recyclerView.setAdapter(adapter);

        appointmentsRef = FirebaseDatabase.getInstance()
                .getReference("appointments_by_doctor")
                .child(doctorPhone);

        loadAppointments();
    }

    private void loadAppointments() {
        appointmentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                appointmentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Appointment appt = ds.getValue(Appointment.class);
                    if (appt != null && appt.name != null && appt.date != null && appt.time != null && appt.phone != null) {

                        // ✅ Optional: Skip cancelled appointments from display
                        if ("Cancelled".equalsIgnoreCase(appt.status)) continue;

                        appointmentList.add(appt);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DoctorAppointmentListActivity.this, "Failed to load appointments", Toast.LENGTH_SHORT).show();
            }
        });
    }

    class DoctorAppointmentAdapter extends RecyclerView.Adapter<DoctorAppointmentAdapter.ViewHolder> {
        List<Appointment> appointments;
        Context context;

        DoctorAppointmentAdapter(List<Appointment> list, Context ctx) {
            this.appointments = list;
            this.context = ctx;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_appointment_doctor, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Appointment appt = appointments.get(position);

            if (appt == null || appt.name == null || appt.phone == null || appt.date == null || appt.time == null) {
                return;
            }

            String statusText = (appt.status != null) ? appt.status : "Pending";
            String titleText = appt.name + " - " + appt.phone;
            String detailsText = "📅 " + appt.date + " at " + appt.time + "\n📍 " + appt.location;
            String statusFullText = "Status: " + statusText;

            translateAndSet(holder.tvTitle, titleText);
            translateAndSet(holder.tvDetails, detailsText);
            translateAndSet(holder.tvStatus, statusFullText);

            // Translate button labels
            if ("Pending".equalsIgnoreCase(statusText)) {
                holder.btnConfirm.setVisibility(View.VISIBLE);
                holder.btnCancel.setVisibility(View.VISIBLE);

                translateAndSet(holder.btnConfirm, "Confirm");
                translateAndSet(holder.btnCancel, "Cancel");
            } else {
                holder.btnConfirm.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.GONE);
            }

            // Strike-through for cancelled
            if ("Cancelled".equalsIgnoreCase(statusText)) {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            holder.btnConfirm.setOnClickListener(v -> updateStatus(appt, "Confirmed", position));
            holder.btnCancel.setOnClickListener(v -> updateStatus(appt, "Cancelled", position));
        }
        private void translateAndSet(TextView view, String text) {
            SharedPreferences prefs = context.getSharedPreferences("Settings", MODE_PRIVATE);
            String langCode = prefs.getString("App_Lang", "en");

            TranslationHelper.translateText(text, langCode, translated -> view.setText(translated));
        }

        private void translateAndSet(Button button, String text) {
            SharedPreferences prefs = context.getSharedPreferences("Settings", MODE_PRIVATE);
            String langCode = prefs.getString("App_Lang", "en");

            TranslationHelper.translateText(text, langCode, translated -> button.setText(translated));
        }

        private void updateStatus(Appointment appt, String newStatus, int position) {
            String appointmentId = appt.name + "_" + appt.date.replace("/", "-") + "_" + appt.time.replace(":", "-");

            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("appointments_by_user")
                    .child(appt.phone)
                    .child(appointmentId);

            DatabaseReference doctorRef = FirebaseDatabase.getInstance()
                    .getReference("appointments_by_doctor")
                    .child(doctorPhone)
                    .child(appointmentId);

            if ("Cancelled".equalsIgnoreCase(newStatus)) {
                // ❌ Remove appointment completely
                userRef.removeValue();
                doctorRef.removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        appointments.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Appointment Cancelled & Deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Cancel failed", Toast.LENGTH_SHORT).show();
                    }
                });

            } else if ("Confirmed".equalsIgnoreCase(newStatus)) {
                // ✅ First update status
                Map<String, Object> updates = new HashMap<>();
                updates.put("status", "Confirmed");

                userRef.updateChildren(updates);
                doctorRef.updateChildren(updates).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // ✅ Then remove from list after confirming
                        appointments.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Appointment Confirmed & Removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Confirm failed", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            // Send notification/email to patient
            notifyPatient(appt.phone, newStatus, appt);
        }


        private void notifyPatient(String phone, String status, Appointment appt) {
            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("username")
                    .child(phone);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String email = snapshot.child("email").getValue(String.class);
                    String name = snapshot.child("firstName").getValue(String.class);

                    if (email != null && !email.isEmpty()) {
                        new Thread(() -> EmailSender.sendEmail(email, name, status, appt)).start();
                    }

                    sendFCM(phone, "Appointment " + status,
                            "Your appointment on " + appt.date + " at " + appt.time + " has been " + status);
                }

                @Override public void onCancelled(@NonNull DatabaseError error) {}
            });
        }

        private void sendFCM(String phone, String title, String message) {
            DatabaseReference tokenRef = FirebaseDatabase.getInstance().getReference("tokens").child(phone);
            tokenRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String token = snapshot.child("fcmToken").getValue(String.class);
                    if (token != null) {
                        Toast.makeText(context, "FCM would be sent to: " + token, Toast.LENGTH_SHORT).show();
                        // Trigger FCM from backend or Firebase Cloud Function
                    }
                }

                @Override public void onCancelled(@NonNull DatabaseError error) {}
            });
        }

        @Override
        public int getItemCount() {
            return appointments.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDetails, tvStatus;
            Button btnConfirm, btnCancel;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvApptTitle);
                tvDetails = itemView.findViewById(R.id.tvApptDetails);
                tvStatus = itemView.findViewById(R.id.tvApptStatus);
                btnConfirm = itemView.findViewById(R.id.btnConfirm);
                btnCancel = itemView.findViewById(R.id.btnCancel);
            }
        }
    }
}
