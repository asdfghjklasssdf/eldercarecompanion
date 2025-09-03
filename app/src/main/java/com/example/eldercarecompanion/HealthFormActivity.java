package com.example.eldercarecompanion;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

public class HealthFormActivity extends AppCompatActivity {

    EditText inputGlucose, inputBMI, inputBP, inputCholesterol, inputAge, inputWeight;
    EditText inputSleep, inputActivity, inputDiet, inputFamilyHistory;
    TextView textPrediction;
    View viewRiskLevel;
    Button btnSave;

    DatabaseReference healthRef;
    String phone;
    Interpreter tflite;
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
        setContentView(R.layout.activity_health_form);

        // Get phone
        phone = getIntent().getStringExtra("phoneNumber");
        if (phone == null || phone.isEmpty()) {
            Toast.makeText(this, "Phone number missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Link views
        inputGlucose = findViewById(R.id.inputGlucose);
        inputBMI = findViewById(R.id.inputBMI);
        inputBP = findViewById(R.id.inputBP);
        inputCholesterol = findViewById(R.id.inputCholesterol);
        inputAge = findViewById(R.id.inputAge);
        inputWeight = findViewById(R.id.inputWeight);
        inputSleep = findViewById(R.id.inputSleep);
        inputActivity = findViewById(R.id.inputActivity);
        inputDiet = findViewById(R.id.inputDiet);
        inputFamilyHistory = findViewById(R.id.inputFamilyHistory);
        textPrediction = findViewById(R.id.textPrediction);
        viewRiskLevel = findViewById(R.id.viewRiskLevel);
        btnSave = findViewById(R.id.btnSave);

        // Firebase DB
        healthRef = FirebaseDatabase.getInstance().getReference("HealthUsers");

        // Load ML model
        try {
            tflite = new Interpreter(loadModelFile());
        } catch (IOException e) {
            e.printStackTrace();
        }

        btnSave.setOnClickListener(v -> {
            try {
                float glucose = Float.parseFloat(inputGlucose.getText().toString());
                float bmi = Float.parseFloat(inputBMI.getText().toString());
                float bp = Float.parseFloat(inputBP.getText().toString());
                float cholesterol = Float.parseFloat(inputCholesterol.getText().toString());
                float age = Float.parseFloat(inputAge.getText().toString());
                float weight = Float.parseFloat(inputWeight.getText().toString());
                float sleep = Float.parseFloat(inputSleep.getText().toString());
                float activity = Float.parseFloat(inputActivity.getText().toString());
                String diet = inputDiet.getText().toString();
                String familyHistory = inputFamilyHistory.getText().toString();

                HealthUser user = new HealthUser(phone, glucose, bmi, bp, cholesterol,
                        age, weight, sleep, activity, diet, familyHistory);

                healthRef.child(phone).setValue(user)
                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());

                // Run Prediction
                float[] inputs = {glucose, bmi, bp, cholesterol, age, weight, sleep, activity};
                runModel(inputs);

            } catch (Exception e) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private MappedByteBuffer loadModelFile() throws IOException {
        AssetFileDescriptor fileDescriptor = getAssets().openFd("health_model.tflite");
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private void runModel(float[] inputValues) {
        float[][] output = new float[1][12]; // 10 illness + 1 wellness + 1 risk
        tflite.run(inputValues, output);

        int illnessId = getMaxIndex(output[0]); // max index among 0–9
        String illness = getIllnessName(illnessId);

        float confidence = output[0][illnessId];   // model confidence for illness
        float wellness = output[0][10];            // output[0][10] = wellness_score
        float risk = output[0][11];                // output[0][11] = risk_level

        textPrediction.setText(String.format("Prediction: %s\nConfidence: %s%%\nWellness Score: %s", illness, String.format("%.2f", confidence * 100), String.format("%.2f", wellness)));

        viewRiskLevel.setBackgroundColor(getRiskColor(risk));
    }


    private int getMaxIndex(float[] array) {
        int index = 0;
        float max = array[0];
        // ✅ Only check first 10 elements (0 to 9) for illness prediction
        for (int i = 1; i < 10; i++) {
            if (array[i] > max) {
                max = array[i];
                index = i;
            }
        }
        return index;
    }



    private String getIllnessName(int id) {
        switch (id) {
            case 0: return "Healthy";
            case 1: return "Type 2 Diabetes";
            case 2: return "Hypertension";
            case 3: return "Coronary Artery Disease";
            case 4: return "Chronic Kidney Disease";
            case 5: return "Obesity";
            case 6: return "Depression";
            case 7: return "Asthma";
            case 8: return "Osteoporosis";
            case 9: return "Fatty Liver Disease";
            default: return "Unknown";
        }
    }


    private int getRiskColor(float risk) {
        if (risk < 0.33) return Color.GREEN;
        else if (risk < 0.66) return Color.YELLOW;
        else return Color.RED;
    }
}
