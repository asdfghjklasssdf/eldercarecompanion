// SplashScreen.java
package com.example.eldercarecompanion;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen extends AppCompatActivity {

    private static final int SPLASH_TIME = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImageView logo = findViewById(R.id.logo);
        setContentView(R.layout.activity_splash);
        Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
        logo.startAnimation(bounce);
        // After delay, move to Login screen
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashScreen.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, SPLASH_TIME);
    }
}
