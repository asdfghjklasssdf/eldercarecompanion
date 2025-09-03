package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class CheckInActivity extends AppCompatActivity {

    private EditText etMood, etSugar, etBP, etPain, etNotes;
    private Button btnSubmit;
    private String Phone;  // ✅ removed hardcoded value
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
        setContentView(R.layout.activity_checkin);

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        etMood = findViewById(R.id.etMood);
        etSugar = findViewById(R.id.etSugar);
        etBP = findViewById(R.id.etBP);
        etPain = findViewById(R.id.etPain);
        etNotes = findViewById(R.id.etNotes);
        btnSubmit = findViewById(R.id.btnSubmitCheckin);

        btnSubmit.setOnClickListener(v -> submitCheckIn());
    }

    private void submitCheckIn() {
        String mood = etMood.getText().toString().trim();
        String sugar = etSugar.getText().toString().trim();
        String bp = etBP.getText().toString().trim();
        String pain = etPain.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (mood.isEmpty() || sugar.isEmpty() || bp.isEmpty()) {
            Toast.makeText(this, "Please fill mood, sugar, and BP fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        HashMap<String, Object> data = new HashMap<>();
        data.put("mood", mood);
        data.put("sugarLevel", sugar);
        data.put("bloodPressure", bp);
        data.put("bodyPain", pain);
        data.put("notes", notes);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("username")
                .child(Phone)
                .child("checkins")
                .child(currentDate);

        ref.setValue(data).addOnSuccessListener(unused ->
                Toast.makeText(this, "Check-In Saved", Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }
}
