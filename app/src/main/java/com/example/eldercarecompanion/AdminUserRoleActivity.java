package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.*;

import java.util.*;

public class AdminUserRoleActivity extends AppCompatActivity {

    ListView listViewUsers;
    ArrayAdapter<String> adapter;
    ArrayList<String> userDisplayList = new ArrayList<>();
    ArrayList<String> userKeys = new ArrayList<>();
    DatabaseReference usersRef;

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
        setContentView(R.layout.activity_admin_user_role);

        listViewUsers = findViewById(R.id.listViewUsers);
        usersRef = FirebaseDatabase.getInstance().getReference("username");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, userDisplayList);
        listViewUsers.setAdapter(adapter);

        fetchUsers();

        // When admin clicks a user → show role change dialog
        listViewUsers.setOnItemClickListener((parent, view, position, id) -> {
            String userKey = userKeys.get(position);
            showRoleDialog(userKey);
        });
    }

    private void fetchUsers() {
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userDisplayList.clear();
                userKeys.clear();

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String key = userSnap.getKey();
                    String name = userSnap.child("firstName").getValue(String.class);
                    String role = userSnap.child("role").getValue(String.class);

                    userDisplayList.add("👤 " + (name != null ? name : key) + "\nRole: " + (role != null ? role : "N/A"));
                    userKeys.add(key);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showRoleDialog(String userKey) {
        String[] roles = {"Doctor", "Patient", "Admin"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Role")
                .setItems(roles, (dialog, which) -> {
                    String newRole = roles[which];
                    usersRef.child(userKey).child("role").setValue(newRole)
                            .addOnSuccessListener(a -> Toast.makeText(this, "Role updated to " + newRole, Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .show();
    }
}
