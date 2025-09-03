package com.example.eldercarecompanion;

import com.google.mlkit.nl.translate.*;

import java.util.HashMap;
import java.util.Map;

public class TranslationHelper {

    private static final Map<String, String> LANGUAGE_MAP = new HashMap<>();

    static {
        LANGUAGE_MAP.put("hi", TranslateLanguage.HINDI);
        LANGUAGE_MAP.put("gu", TranslateLanguage.GUJARATI);
        LANGUAGE_MAP.put("en", TranslateLanguage.ENGLISH);
        // Add more if needed
    }

    public static String getMlKitLangCode(String langCode) {
        return LANGUAGE_MAP.getOrDefault(langCode, TranslateLanguage.ENGLISH);
    }

    public static void translateText(String text, String targetLangCode, TranslationCallback callback) {
        if (targetLangCode.equals("en")) {
            callback.onTranslated(text); // No translation needed
            return;
        }

        String target = getMlKitLangCode(targetLangCode);
        TranslatorOptions options = new TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(target)
                .build();

        Translator translator = Translation.getClient(options);
        translator.downloadModelIfNeeded()
                .addOnSuccessListener(unused -> translator.translate(text)
                        .addOnSuccessListener(callback::onTranslated)
                        .addOnFailureListener(e -> callback.onTranslated(text))) // fallback
                .addOnFailureListener(e -> callback.onTranslated(text));
    }

    public interface TranslationCallback {
        void onTranslated(String translatedText);
    }
}
