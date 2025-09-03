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

public class NutritionTipsActivity extends AppCompatActivity {

    // UI elements
    private EditText etHealthCondition, etFood, etCalories;
    private TextView tvMealSuggestions, tvTotalCalories, tvRecipes;
    private Button btnGetMeals, btnAddFood;
    private String Phone; // ✅ Declare without hardcoding
    Button btnEmergency, btnLanguage;
    // Nutrition tracker state
    private int totalCalories = 0;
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
        setContentView(R.layout.activity_nutrition_tips);
        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "User phone number is missing", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI components
        initViews();

        // Setup listeners
        setupMealSuggestionButton();
        setupNutritionTrackerButton();

        // Load default healthy recipes
        loadHealthyRecipes();
    }

    // Method to bind views
    private void initViews() {
        etHealthCondition = findViewById(R.id.etHealthCondition);
        etFood = findViewById(R.id.etFood);
        etCalories = findViewById(R.id.etCalories);
        tvMealSuggestions = findViewById(R.id.tvMealSuggestions);
        tvTotalCalories = findViewById(R.id.tvTotalCalories);
        tvRecipes = findViewById(R.id.tvRecipes);
        btnGetMeals = findViewById(R.id.btnGetMeals);
        btnAddFood = findViewById(R.id.btnAddFood);
    }

    // Meal suggestion logic
    private void setupMealSuggestionButton() {
        btnGetMeals.setOnClickListener(v -> {
            String condition = etHealthCondition.getText().toString().trim().toLowerCase();

            if (TextUtils.isEmpty(condition)) {
                Toast.makeText(this, "Please enter a health condition.", Toast.LENGTH_SHORT).show();
                return;
            }

            switch (condition) {
                case "diabetes":
                    tvMealSuggestions.setText("• Oatmeal with cinnamon\n• Grilled vegetables\n• Brown rice and tofu");
                    break;
                case "bp":
                case "blood pressure":
                    tvMealSuggestions.setText("• Banana smoothie\n• Low-sodium soup\n• Leafy greens");
                    break;
                case "cholesterol":
                    tvMealSuggestions.setText("• Oats\n• Avocado toast\n• Almonds and walnuts");
                    break;
                default:
                    tvMealSuggestions.setText("• Whole grains\n• Fruits and veggies\n• Lean proteins");
                    break;
            }
        });
    }

    // Nutrition tracking logic
    private void setupNutritionTrackerButton() {
        btnAddFood.setOnClickListener(v -> {
            String foodName = etFood.getText().toString().trim();
            String calStr = etCalories.getText().toString().trim();

            if (TextUtils.isEmpty(foodName) || TextUtils.isEmpty(calStr)) {
                Toast.makeText(this, "Please enter both food and calorie information.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int calories = Integer.parseInt(calStr);
                totalCalories += calories;
                tvTotalCalories.setText("Total Calories: " + totalCalories);

                // Clear inputs after adding
                etFood.setText("");
                etCalories.setText("");

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Calories must be a number.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Static healthy recipes
    private void loadHealthyRecipes() {
        StringBuilder builder = new StringBuilder();
        builder.append("• Oats with banana and chia\n");
        builder.append("• Grilled chicken salad\n");
        builder.append("• Quinoa with veggies\n");
        builder.append("• Steamed broccoli with garlic\n");
        builder.append("• Baked salmon with lemon");

        tvRecipes.setText(builder.toString());
    }
}
