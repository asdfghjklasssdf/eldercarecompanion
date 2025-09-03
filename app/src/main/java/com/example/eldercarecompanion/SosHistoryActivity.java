package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.*;

public class SosHistoryActivity extends AppCompatActivity {

    private ListView listSosHistory;
    private ArrayAdapter<String> adapter;
    private List<String> sosLogs = new ArrayList<>();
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
        setContentView(R.layout.activity_sos_history);

        Phone = getIntent().getStringExtra("phoneNumber");
        listSosHistory = findViewById(R.id.listSosHistory);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sosLogs);
        listSosHistory.setAdapter(adapter);

        loadSosLogs();
    }

    private void loadSosLogs() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("sos_logs");
        ref.orderByChild("patientPhone").equalTo(Phone)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        sosLogs.clear();
                        for (DataSnapshot logSnap : snapshot.getChildren()) {
                            SosLog log = logSnap.getValue(SosLog.class);
                            if (log != null) {
                                String time = DateFormat.format("dd-MM-yyyy hh:mm:ss a", log.timestamp).toString();
                                sosLogs.add("📅 " + time +
                                        "\n📞 Primary: " + log.primary +
                                        "\n📞 Secondary: " + log.secondary +
                                        "\n👨‍⚕️ Doctor: " + log.doctor +
                                        "\n🚨 Emergency: " + log.emergency);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle error
                    }
                });
    }
}
