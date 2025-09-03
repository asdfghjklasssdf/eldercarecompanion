package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercarecompanion.TranslationHelper;
import com.google.firebase.database.*;

import java.util.Locale;

public class PatientProgressActivity extends AppCompatActivity {

    TextView tvAppointment, tvCheckin, tvVitals, tvNotes, tvMedications;
    DatabaseReference rootRef;
    String patientPhone;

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
        setContentView(R.layout.activity_patient_progress);

        tvAppointment = findViewById(R.id.tvAppointment);
        tvCheckin = findViewById(R.id.tvCheckin);
        tvVitals = findViewById(R.id.tvVitals);
        tvNotes = findViewById(R.id.tvNotes);
        tvMedications = findViewById(R.id.tvMedications);

        patientPhone = getIntent().getStringExtra("phoneNumber");
        rootRef = FirebaseDatabase.getInstance().getReference();

        loadAppointmentInfo();
        loadCheckinInfo();
        loadLifeNotes();
        loadMedications();
        loadDiseaseInfo();
        loadBasicInfo();
        loadCaregiverTasks();
    }

    // 🔁 Utility to translate and set text
    private void translateAndSetText(TextView textView, String originalText) {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        TranslationHelper.translateText(originalText, langCode, translated -> {
            textView.setText(translated);
        });
    }

    private void loadAppointmentInfo() {
        rootRef.child("username").child(patientPhone).child("appointments")
                .limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String date = snap.child("date").getValue(String.class);
                            String time = snap.child("time").getValue(String.class);
                            String location = snap.child("location").getValue(String.class);
                            Boolean reminder = snap.child("reminder").getValue(Boolean.class);

                            String info = "📅 Date: " + date + "\n⏰ Time: " + time +
                                    "\n📍 Location: " + location + "\n🔔 Reminder: " + (reminder != null && reminder ? "ON" : "OFF");

                            translateAndSetText(tvAppointment, info);
                        }
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadCheckinInfo() {
        rootRef.child("username").child(patientPhone).child("checkins")
                .limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String bp = snap.child("bloodPressure").getValue(String.class);
                            String sugar = snap.child("sugarLevel").getValue(String.class);
                            String mood = snap.child("mood").getValue(String.class);
                            String pain = snap.child("bodyPain").getValue(String.class);
                            String notes = snap.child("notes").getValue(String.class);

                            String checkin = "🩺 Check-in:\nBP: " + bp + " | Sugar: " + sugar;
                            String vitals = "Mood: " + mood + " | Pain: " + pain;
                            String notesInfo = "📝 Check-in Notes: " + notes;

                            translateAndSetText(tvCheckin, checkin);
                            translateAndSetText(tvVitals, vitals);
                            translateAndSetText(tvNotes, notesInfo);
                        }
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadLifeNotes() {
        rootRef.child("username").child(patientPhone).child("lifeNotes")
                .limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String title = snap.child("title").getValue(String.class);
                            String content = snap.child("content").getValue(String.class);

                            String lifeNote = "\n📘 Life Note:\nTitle: " + title + "\nContent: " + content;
                            translateAndSetText(tvNotes, tvNotes.getText() + "\n" + lifeNote);
                        }
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadMedications() {
        rootRef.child("username").child(patientPhone).child("medications")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        StringBuilder builder = new StringBuilder();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String name = snap.child("medicineName").getValue(String.class);
                            String dose = snap.child("dose").getValue(String.class);
                            String time = snap.child("time").getValue(String.class);
                            String days = snap.child("days").getValue(String.class);
                            Boolean reminder = snap.child("reminderEnabled").getValue(Boolean.class);

                            builder.append("💊 ")
                                    .append(name).append(" | Dose: ").append(dose)
                                    .append(" | Time: ").append(time)
                                    .append(" | Days: ").append(days)
                                    .append(" | Reminder: ").append(reminder != null && reminder ? "✅" : "❌")
                                    .append("\n\n");
                        }
                        translateAndSetText(tvMedications, builder.toString());
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadDiseaseInfo() {
        rootRef.child("username").child(patientPhone).child("diseases")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String disease = snapshot.getValue(String.class);
                        if (disease != null) {
                            String diseaseText = tvVitals.getText() + "\n🦠 Disease: " + disease;
                            translateAndSetText(tvVitals, diseaseText);
                        }
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadBasicInfo() {
        rootRef.child("username").child(patientPhone)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String gender = snapshot.child("gender").getValue(String.class);
                        String age = snapshot.child("age").getValue(String.class);

                        String basicInfo = tvAppointment.getText() + "\n👤 Gender: " + gender + " | Age: " + age;
                        translateAndSetText(tvAppointment, basicInfo);
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadCaregiverTasks() {
        rootRef.child("username").child(patientPhone).child("caregiverReminders")
                .limitToLast(2)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        StringBuilder builder = new StringBuilder("🧑‍⚕️ Caregiver Tasks:\n");
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String task = snap.child("task").getValue(String.class);
                            String time = snap.child("time").getValue(String.class);
                            Boolean enabled = snap.child("enabled").getValue(Boolean.class);

                            builder.append("• ").append(task)
                                    .append(" at ").append(time)
                                    .append(enabled != null && enabled ? " ✅\n" : " ❌\n");
                        }

                        translateAndSetText(tvMedications, tvMedications.getText() + "\n" + builder);
                    }

                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
