package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class AccountActivity extends AppCompatActivity {

    private TextView tvFullName, tvAge, tvGender, tvEmail, tvPhone, tvRole,
            tvDisease, tvSOS, tvDoctor, tvBirthDate;
    Button  btnEmergency, btnLanguage;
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
        setContentView(R.layout.activity_account);

        // 🔁 Retrieve phone number from Intent
        Phone = getIntent().getStringExtra("phoneNumber");

        // ✅ Handle missing phone number
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔧 Bind views
        tvFullName = findViewById(R.id.tvFullName);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvRole = findViewById(R.id.tvRole);
        tvDisease = findViewById(R.id.tvDisease);
        tvSOS = findViewById(R.id.tvSOS);
        tvDoctor = findViewById(R.id.tvDoctor);
        tvBirthDate = findViewById(R.id.tvBirthDate);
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
        // 🔗 Firebase reference to user data
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone);

        // 🔄 Read user data once
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String firstName = getStringValue(snapshot, "firstName");
                    String lastName = getStringValue(snapshot, "lastName");

                    translateAndSetText(tvFullName, "Name: " + firstName + " " + lastName);
                    translateAndSetText(tvAge, "Age: " + getStringValue(snapshot, "age"));
                    translateAndSetText(tvGender, "Gender: " + getStringValue(snapshot, "gender"));
                    translateAndSetText(tvEmail, "Email: " + getStringValue(snapshot, "email"));
                    translateAndSetText(tvPhone, "Phone: " + getStringValue(snapshot, "phone"));
                    translateAndSetText(tvRole, "Role: " + getStringValue(snapshot, "role"));
                    translateAndSetText(tvDisease, "Diseases: " + getStringValue(snapshot, "diseases"));
                    translateAndSetText(tvSOS, "SOS Number: " + getStringValue(snapshot, "sos"));
                    translateAndSetText(tvDoctor, "Doctor Contact: " +
                            getStringValue(snapshot.child("sosContacts").child("doctor"), "number"));
                    translateAndSetText(tvBirthDate, "Birth Date: " + getStringValue(snapshot, "birthDate"));
                } else {
                    Toast.makeText(AccountActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AccountActivity.this, "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void translateAndSetText(TextView textView, String originalText) {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        TranslationHelper.translateText(originalText, langCode, translated -> {
            textView.setText(translated);
        });
    }


    // ✅ Safe value fetch: works for both String, Long, etc.
    private String getStringValue(DataSnapshot snapshot, String key) {
        Object value = snapshot.child(key).getValue();
        return value != null ? value.toString() : "N/A";
    }
}
