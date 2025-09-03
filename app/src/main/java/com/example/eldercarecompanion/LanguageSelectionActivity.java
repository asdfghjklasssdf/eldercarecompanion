package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class LanguageSelectionActivity extends AppCompatActivity {

    private String Phone;
    Button  btnEmergency, btnLanguage;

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
        setContentView(R.layout.activity_language_selection);

        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);
        Button btnHindi = findViewById(R.id.btnHindi);
        Button btnGujarati = findViewById(R.id.btnGujarati);
        Button btnEnglish = findViewById(R.id.btnEnglish);

        btnHindi.setOnClickListener(v -> setLanguage("hi"));
        btnGujarati.setOnClickListener(v -> setLanguage("gu"));
        btnEnglish.setOnClickListener(v -> setLanguage("en"));
        btnEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(this, SosActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

        btnLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatBotActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });

    }

    private void setLanguage(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getBaseContext().getResources().updateConfiguration(config,
                getBaseContext().getResources().getDisplayMetrics());

        SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
        editor.putString("App_Lang", langCode);
        editor.apply();

        Intent intent = new Intent(this, patientDashboardActivity.class);
        intent.putExtra("phoneNumber", Phone);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }//DashboardActivity
}
