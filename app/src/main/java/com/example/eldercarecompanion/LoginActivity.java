package com.example.eldercarecompanion;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class LoginActivity extends AppCompatActivity {

    EditText etEmailLogin, etPasswordLogin;
    Spinner spinnerRoleLogin;
    Button btnLogin;
    TextView tvGoToSignup;

    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        spinnerRoleLogin = findViewById(R.id.spinnerRoleLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToSignup = findViewById(R.id.tvGoToSignup);

        // Spinner roles
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Doctor", "Patient", "Admin"});
        spinnerRoleLogin.setAdapter(roleAdapter);

        dbRef = FirebaseDatabase.getInstance("https://eldercarecompanion-default-rtdb.firebaseio.com/")
                .getReference("username");

        tvGoToSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmailLogin.getText().toString().trim();
        String password = etPasswordLogin.getText().toString().trim();
        String role = spinnerRoleLogin.getSelectedItem().toString().trim().toLowerCase(); // Lowercase for consistency

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String dbEmail = userSnapshot.child("email").getValue(String.class);
                    String dbPassword = userSnapshot.child("password").getValue(String.class);
                    String dbRole = userSnapshot.child("role").getValue(String.class);

                    if (dbEmail != null && dbEmail.equals(email)) {
                        found = true;
                        if (dbPassword != null && dbPassword.equals(password)) {
                            if (dbRole != null && dbRole.trim().toLowerCase().equals(role)) {

                                Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                                String phone = userSnapshot.getKey(); // Get phone as key

                                Intent intent;

                                // Normalize dbRole for switch-case
                                switch (dbRole.trim().toLowerCase()) {
                                    case "doctor":
                                        intent = new Intent(LoginActivity.this, DashboardActivity.class);
                                        break;
                                    case "patient":
                                        intent = new Intent(LoginActivity.this, patientDashboardActivity.class);
                                        break;
                                    case "admin":
                                        intent = new Intent(LoginActivity.this, caregiverDashboardActivity.class);
                                        break;
                                    default:
                                        Toast.makeText(LoginActivity.this, "Unknown role: " + dbRole, Toast.LENGTH_SHORT).show();
                                        return;
                                }

                                intent.putExtra("phoneNumber", phone);
                                startActivity(intent);
                                finish();
                                return;
                            } else {
                                Toast.makeText(LoginActivity.this, "Role mismatch", Toast.LENGTH_SHORT).show();
                                return;
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }

                if (!found) {
                    Toast.makeText(LoginActivity.this, "Email not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
