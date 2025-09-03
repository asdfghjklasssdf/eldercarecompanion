package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ExercisePlansActivity extends AppCompatActivity {

    EditText etGoalMinutes;
    TextView tvProgress, tvWorkoutSuggestions;
    Button btnSetGoal, btnAddProgress;
    String Phone;

    Button  btnEmergency, btnLanguage;
    int goal = 0;
    int progress = 0;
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
        setContentView(R.layout.activity_exercise_plans);
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);
        // Bind UI components
        etGoalMinutes = findViewById(R.id.etGoalMinutes);
        tvProgress = findViewById(R.id.tvProgress);
        btnSetGoal = findViewById(R.id.btnSetGoal);
        btnAddProgress = findViewById(R.id.btnAddProgress);
        tvWorkoutSuggestions = findViewById(R.id.tvWorkoutSuggestions);

        // Set workout text (you can also load from Firebase)
        tvWorkoutSuggestions.setText("• Chair Yoga\n• Light Walking\n• Arm Raises\n• Seated Leg Lifts");
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Set goal logic
        btnSetGoal.setOnClickListener(v -> {
            String goalStr = etGoalMinutes.getText().toString().trim();
            if (TextUtils.isEmpty(goalStr)) {
                Toast.makeText(this, "Please enter your daily goal.", Toast.LENGTH_SHORT).show();
                return;
            }
            goal = Integer.parseInt(goalStr);
            progress = 0;
            updateProgressText();
        });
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
        // Track 10 min progress
        btnAddProgress.setOnClickListener(v -> {
            if (goal == 0) {
                Toast.makeText(this, "Set a goal first!", Toast.LENGTH_SHORT).show();
                return;
            }

            progress += 10;
            if (progress > goal) progress = goal;

            updateProgressText();
        });
    }

    private void updateProgressText() {
        tvProgress.setText("Progress: " + progress + "/" + goal + " minutes");
    }
}
