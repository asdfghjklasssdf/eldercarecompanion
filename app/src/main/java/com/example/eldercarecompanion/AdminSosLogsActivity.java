package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class AdminSosLogsActivity extends AppCompatActivity {

    private LinearLayout tableSosLogs;
    private String Phone;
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
        setContentView(R.layout.activity_admin_sos_logs);

        tableSosLogs = findViewById(R.id.tableSosLogs); // This is a LinearLayout in your XML
        Phone = getIntent().getStringExtra("phoneNumber");

        // ✅ Handle missing phone number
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
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("sos_logs");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot logSnap : snapshot.getChildren()) {
                    SosLog log = logSnap.getValue(SosLog.class);
                    if (log != null) {
                        addLogCard(log);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error if needed
            }
        });
    }

    private void addLogCard(SosLog log) {
        CardView cardView = new CardView(this);
        cardView.setCardElevation(8);
        cardView.setRadius(12);
        cardView.setUseCompatPadding(true);
        cardView.setCardBackgroundColor(Color.WHITE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32); // in pixels

        // Get selected language from preferences
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        // Format content
        String time = DateFormat.format("dd-MM-yyyy hh:mm:ss a", log.timestamp).toString();
        String dateText = "📅 Date: " + time;
        String patientText = "📱 Patient: " + log.patientPhone;
        String contactsText = "☎️ Contact: P: " + log.primary + ", S: " + log.secondary + ", D: " + log.doctor + ", E: " + log.emergency;

        // Translate and add views dynamically
        translateAndAdd(layout, dateText, true, langCode);
        translateAndAdd(layout, patientText, false, langCode);
        translateAndAdd(layout, contactsText, false, langCode);

        cardView.addView(layout);
        tableSosLogs.addView(cardView);
    }

    private void translateAndAdd(LinearLayout layout, String originalText, boolean isBold, String langCode) {
        TranslationHelper.translateText(originalText, langCode, translated -> {
            TextView tv = createCell(translated, isBold);
            layout.addView(tv);
        });
    }


    private TextView createCell(String text, boolean isBold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.BLACK);
        tv.setPadding(0, 12, 0, 12);
        if (isBold) tv.setTextSize(16);
        return tv;
    }
}
