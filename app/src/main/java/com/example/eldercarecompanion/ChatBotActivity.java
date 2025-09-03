package com.example.eldercarecompanion;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.webkit.*;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ChatBotActivity extends AppCompatActivity {

    private WebView botpressWebView;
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
        setContentView(R.layout.activity_chat_bot);

        botpressWebView = findViewById(R.id.botpressWebView);

        WebSettings webSettings = botpressWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        Button btnVoicePage = findViewById(R.id.btnVoicePage);
        btnVoicePage.setOnClickListener(v -> {
            Intent intent = new Intent(ChatBotActivity.this, VoiceBotActivity.class);
            startActivity(intent);
        });

        botpressWebView.setWebViewClient(new WebViewClient());
        botpressWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d("BotpressConsole", consoleMessage.message());
                return true;
            }
        });

        // ✅ Use your new working shareable link here
        String botUrl = "https://cdn.botpress.cloud/webchat/v3.0/shareable.html?configUrl=https://files.bpcontent.cloud/2025/06/27/18/20250627184521-UQO8UG33.json";

        botpressWebView.loadUrl(botUrl);
    }
}
