package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminManageUsersActivity extends AppCompatActivity {
    private ListView listView;
    private List<UserModel> userList = new ArrayList<>();
    private List<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    Button btnEmergency, btnLanguage;
    private String Phone;
    @Override
    public void attachBaseContext(Context base) {
        SharedPreferences prefs = base.getSharedPreferences("Settings", MODE_PRIVATE);
        String lang = prefs.getString("App_Lang", "en");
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
        setContentView(R.layout.activity_admin_manage_users);
        Phone = getIntent().getStringExtra("phoneNumber");

        // ✅ Handle missing phone number
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        listView = findViewById(R.id.listViewUsers);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listView.setAdapter(adapter);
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

        loadUsers();
    }

    private void loadUsers() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("username");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                displayList.clear();
                adapter.notifyDataSetChanged();

                if (snapshot.exists()) {
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        UserModel user = userSnap.getValue(UserModel.class);
                        if (user != null) {
                            userList.add(user);
                        }
                    }
                    updateUI();
                } else {
                    Toast.makeText(AdminManageUsersActivity.this, "No users found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminManageUsersActivity.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        displayList.clear();

        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        for (UserModel u : userList) {
            StringBuilder info = new StringBuilder();
            info.append("👤 Name: ").append(u.name)
                    .append("\n📞 Phone: ").append(u.phone)
                    .append("\n🔖 Role: ").append(u.role)
                    .append("\n✅ Active: ").append(u.isActive)
                    .append("\n🚫 Blocked: ").append(u.blocked);

            if ("Doctor".equalsIgnoreCase(u.role)) {
                info.append("\n📆 Availability: ")
                        .append(u.availability != null ? u.availability : "N/A");
            }

            String originalText = info.toString();

            // Translate text and display
            TranslationHelper.translateText(originalText, langCode, translated -> {
                displayList.add(translated);
                adapter.notifyDataSetChanged();
            });
        }

        listView.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos < userList.size()) {
                showOptions(userList.get(pos));
            }
        });
    }

    private void showOptions(UserModel user) {
        String[] options = {"Change Role", "Toggle Block", "Toggle Active"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Actions for " + user.name);
        builder.setItems(options, (dialog, which) -> {
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("username").child(user.phone);
            switch (which) {
                case 0: // Change Role
                    String newRole = user.role.equals("Doctor") ? "User" : "Doctor";
                    userRef.child("role").setValue(newRole);
                    break;
                case 1: // Toggle Block
                    userRef.child("blocked").setValue(!user.blocked);
                    break;
                case 2: // Toggle Active
                    userRef.child("active").setValue(!user.isActive);
                    break;
            }
            loadUsers(); // Refresh
        });
        builder.show();
    }
}
