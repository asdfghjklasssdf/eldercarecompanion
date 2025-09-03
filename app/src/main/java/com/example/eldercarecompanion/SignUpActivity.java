package com.example.eldercarecompanion;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;

public class SignUpActivity extends AppCompatActivity {

    EditText etFirstName, etLastName, etEmail, etPassword, etPhone, etAge, etDiseases, etBirthDate;
    Spinner spinnerGender, spinnerRole;
    Button btnRegister;

    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Views
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        etAge = findViewById(R.id.etAge);
        etDiseases = findViewById(R.id.etDiseases);
        etBirthDate = findViewById(R.id.etBirthDate);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnRegister = findViewById(R.id.btnRegister);

        // Firebase DB Reference
        dbRef = FirebaseDatabase.getInstance("https://eldercarecompanion-default-rtdb.firebaseio.com/")
                .getReference("username");

        // Gender Spinner
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Male", "Female", "Other"});
        spinnerGender.setAdapter(genderAdapter);

        // Role Spinner
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Doctor", "Patient", "admin" });
        spinnerRole.setAdapter(roleAdapter);

        // Date Picker for Birth Date
        etBirthDate.setOnClickListener(v -> showDatePicker());

        btnRegister.setOnClickListener(view -> registerUser());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR), month = calendar.get(Calendar.MONTH), day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(SignUpActivity.this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String birthDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    etBirthDate.setText(birthDate);
                }, year, month, day);
        dialog.show();
    }

    private void registerUser() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String diseases = etDiseases.getText().toString().trim();
        String birthDate = etBirthDate.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString();
        String role = spinnerRole.getSelectedItem().toString();

        // Basic validation
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty() ||
                phone.isEmpty() || age.isEmpty() || birthDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Structure user data
        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("firstName", firstName);
        userMap.put("lastName", lastName);
        userMap.put("email", email);
        userMap.put("password", password);
        userMap.put("phone", phone);
        userMap.put("age", age);
        userMap.put("gender", gender);
        userMap.put("diseases", diseases);
        userMap.put("birthDate", birthDate);
        userMap.put("role", role);

        // Store using phone number as key
        dbRef.child(phone).setValue(userMap)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(SignUpActivity.this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SignUpActivity.this, "Failed to register: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
