package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.*;

public class TranslationUtils {

    public static Task<String> translate(Context context, String sourceText) {
        SharedPreferences prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String targetLang = prefs.getString("App_Lang", "en");

        TranslatorOptions options = new TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(getMlKitLangCode(targetLang))
                .build();

        final Translator translator = Translation.getClient(options);
        DownloadConditions conditions = new DownloadConditions.Builder().requireWifi().build();

        return translator.downloadModelIfNeeded(conditions)
                .continueWithTask(task -> translator.translate(sourceText));
    }

    private static String getMlKitLangCode(String locale) {
        switch (locale) {
            case "hi": return TranslateLanguage.HINDI;
            case "mr": return TranslateLanguage.MARATHI;
            case "gu": return TranslateLanguage.GUJARATI;
            case "ta": return TranslateLanguage.TAMIL;
            case "te": return TranslateLanguage.TELUGU;
            case "bn": return TranslateLanguage.BENGALI;
            default: return TranslateLanguage.ENGLISH;
        }
    }
}
