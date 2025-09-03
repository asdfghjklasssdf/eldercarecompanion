package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ContactUsActivity extends AppCompatActivity {
    String Phone;
    EditText etName, etEmail, etMessage;
    Button btnSend;
    Button btnEmergency, btnLanguage;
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
        setContentView(R.layout.activity_contact_us); // make sure the name matches your XML file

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
        // Find views by ID
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        // Send button click
        btnSend.setOnClickListener(view -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String message = etMessage.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
                Toast.makeText(ContactUsActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create email intent
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:helpeldercare@gmail.com")); // must be a valid email
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Query from " + name);
            emailIntent.putExtra(Intent.EXTRA_TEXT,
                    "Name: " + name + "\n" +
                            "Email: " + email + "\n\n" +
                            "Message:\n" + message);

            try {
                startActivity(Intent.createChooser(emailIntent, "Send Email..."));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(ContactUsActivity.this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
