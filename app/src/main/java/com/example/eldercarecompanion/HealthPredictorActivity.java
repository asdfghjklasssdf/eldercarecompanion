package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;
import org.tensorflow.lite.Interpreter;
import java.io.*;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

public class HealthPredictorActivity extends AppCompatActivity {

    EditText etGlucose, etBMI, etAge, etBP, etCholesterol;
    Button btnLoad, btnSave, btnPredict;
    TextView tvResult;
    Interpreter tflite;
    String phone;
    DatabaseReference db;
    Button  btnEmergency, btnLanguage;
    String Phone;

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
        setContentView(R.layout.activity_health_predictor);

        phone = getIntent().getStringExtra("phoneNumber");
        btnEmergency = findViewById(R.id.btnEmergency);
        btnLanguage = findViewById(R.id.btnLanguage);
        etGlucose = findViewById(R.id.et_glucose);
        etBMI = findViewById(R.id.et_bmi);
        etAge = findViewById(R.id.et_age);
        etBP = findViewById(R.id.et_bp);
        etCholesterol = findViewById(R.id.et_cholesterol);
        btnLoad = findViewById(R.id.btn_load);
        btnSave = findViewById(R.id.btn_save);
        btnPredict = findViewById(R.id.btn_predict);
        tvResult = findViewById(R.id.tv_result);

        db = FirebaseDatabase.getInstance().getReference("HealthUsers");

        try {
            tflite = new Interpreter(loadModelFile());
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Model not loaded", Toast.LENGTH_SHORT).show();
        }

        btnLoad.setOnClickListener(v -> loadData());
        btnSave.setOnClickListener(v -> saveData());
        btnPredict.setOnClickListener(v -> predictRisk());
        btnEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(this, SosActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Language Button
        btnLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
    }

    private void loadData() {
        db.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    etGlucose.setText(String.valueOf(snapshot.child("glucose").getValue()));
                    etBMI.setText(String.valueOf(snapshot.child("bmi").getValue()));
                    etAge.setText(String.valueOf(snapshot.child("age").getValue()));
                    etBP.setText(String.valueOf(snapshot.child("bp").getValue()));
                    etCholesterol.setText(String.valueOf(snapshot.child("cholesterol").getValue()));
                    Toast.makeText(HealthPredictorActivity.this, "Data loaded", Toast.LENGTH_SHORT).show();
                }
            }
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HealthPredictorActivity.this, "Load failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveData() {
        float glucose = Float.parseFloat(etGlucose.getText().toString());
        float bmi = Float.parseFloat(etBMI.getText().toString());
        float age = Float.parseFloat(etAge.getText().toString());
        float bp = Float.parseFloat(etBP.getText().toString());
        float cholesterol = Float.parseFloat(etCholesterol.getText().toString());

        db.child(phone).setValue(new HealthData(glucose, bmi, age, bp, cholesterol))
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show());
    }

    private void predictRisk() {
        float[] input = new float[]{
                Float.parseFloat(etGlucose.getText().toString()),
                Float.parseFloat(etBMI.getText().toString()),
                Float.parseFloat(etAge.getText().toString()),
                Float.parseFloat(etBP.getText().toString()),
                Float.parseFloat(etCholesterol.getText().toString())
        };
        float[][] output = new float[1][1];
        tflite.run(input, output);
        float risk = output[0][0];
        tvResult.setText(risk > 0.5 ? "⚠️ High Risk" : "✅ Low Risk");
    }

    private MappedByteBuffer loadModelFile() throws IOException {
        AssetFileDescriptor fileDescriptor = this.getAssets().openFd("health_model.tflite");
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.getStartOffset(), fileDescriptor.getDeclaredLength());
    }

    // Helper class to send Firebase data
    public static class HealthData {
        public float glucose, bmi, age, bp, cholesterol;
        public HealthData() {}
        public HealthData(float g, float b, float a, float bp, float c) {
            this.glucose = g; this.bmi = b; this.age = a; this.bp = bp; this.cholesterol = c;
        }
    }
}
