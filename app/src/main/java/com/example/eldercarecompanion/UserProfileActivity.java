package com.example.eldercarecompanion;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class UserProfileActivity extends AppCompatActivity {
    TextView profileText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        profileText = new TextView(this);
        profileText.setTextSize(20f);
        setContentView(profileText);

        String phone = getIntent().getStringExtra("phoneNumber");
        profileText.setText("Profile of: " + phone);
    }
}
