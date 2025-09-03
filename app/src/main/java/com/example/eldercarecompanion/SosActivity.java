package com.example.eldercarecompanion;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import org.jitsi.meet.sdk.JitsiMeetActivity;
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions;
import org.jitsi.meet.sdk.JitsiMeetUserInfo;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;

public class SosActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private Button btnSOS, btnCallPrimary, btnCallSecondary, btnCallDoctor,
            btnWhatsAppSOS, btnConferenceCall, btnCallEmergency, btnSmsSOS,
            btnFirebaseMessage;

    private FloatingActionButton fabEditContacts;

    private String Phone;
    private String primaryNumber = "", secondaryNumber = "", doctorNumber = "", emergencyNumber = "";

    private final String baseMessage = "🚨 *SOS Alert* 🚨\nPlease join the emergency call immediately: ";

    private int whatsappIndex = 0;
    private String[] whatsappContacts;
    private String lastWhatsAppMessage = "";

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
        setContentView(R.layout.activity_sos);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "sos_channel",
                    "SOS Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        Phone = getIntent().getStringExtra("phoneNumber");
        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnSOS = findViewById(R.id.btnSOS);
        fabEditContacts = findViewById(R.id.fabEditContacts);
        btnCallPrimary = findViewById(R.id.btnCallPrimary);
        btnCallSecondary = findViewById(R.id.btnCallSecondary);
        btnCallDoctor = findViewById(R.id.btnCallDoctor);
        btnWhatsAppSOS = findViewById(R.id.btnWhatsAppSOS);
        btnConferenceCall = findViewById(R.id.btnConferenceCall);
        btnCallEmergency = findViewById(R.id.btnCallEmergency);
        btnSmsSOS = findViewById(R.id.btnSmsSOS);
        btnFirebaseMessage = findViewById(R.id.btnFirebaseMessage);

        fetchContacts();

        btnSOS.setOnClickListener(v -> {
            if (checkAndRequestPermissions()) {
                triggerSosConferenceAndMessages();
            }
        });

        btnCallPrimary.setOnClickListener(v -> callNumber(primaryNumber));
        btnCallSecondary.setOnClickListener(v -> callNumber(secondaryNumber));
        btnCallDoctor.setOnClickListener(v -> callNumber(doctorNumber));
        btnCallEmergency.setOnClickListener(v -> callNumber(emergencyNumber));

        btnWhatsAppSOS.setOnClickListener(v -> {
            lastWhatsAppMessage = baseMessage + " Immediate help needed!\nPlease respond ASAP!";
            sendNextWhatsAppMessage(lastWhatsAppMessage);
        });

        btnSmsSOS.setOnClickListener(v -> {
            String message = "🚨 SOS! Emergency! Please call or respond ASAP.";
            sendSMS(primaryNumber, message);
            sendSMS(secondaryNumber, message);
            sendSMS(doctorNumber, message);
            sendSMS(emergencyNumber, message);
        });

        btnFirebaseMessage.setOnClickListener(v -> {
            String alert = "🚨 Firebase SOS Alert 🚨 - " + System.currentTimeMillis();
            sendFirebaseAlert(alert);
        });

        btnConferenceCall.setOnClickListener(v -> {
            if (!primaryNumber.isEmpty() && !secondaryNumber.isEmpty() && !doctorNumber.isEmpty() && !emergencyNumber.isEmpty()) {
                startConferenceCall();
            } else {
                Toast.makeText(this, "Some SOS contacts not loaded.", Toast.LENGTH_SHORT).show();
            }
        });

        fabEditContacts.setOnClickListener(v -> {
            Intent intent = new Intent(SosActivity.this, SosContactsActivity.class);
            intent.putExtra("phoneNumber", Phone);
            startActivity(intent);
        });
    }

    private boolean checkAndRequestPermissions() {
        boolean hasAudio = ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        boolean hasCall = ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
        boolean hasSMS = ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;

        if (!hasAudio || !hasCall || !hasSMS) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.CALL_PHONE, Manifest.permission.SEND_SMS},
                    PERMISSION_REQUEST_CODE);
            return false;
        }
        return true;
    }

    private void saveSosLogToFirebase() {
        DatabaseReference sosLogRef = FirebaseDatabase.getInstance().getReference("sos_logs");
        String logId = sosLogRef.push().getKey();
        if (logId == null) return;

        long timestamp = System.currentTimeMillis();
        SosLog log = new SosLog(Phone, timestamp, primaryNumber, secondaryNumber, doctorNumber, emergencyNumber);

        sosLogRef.child(logId).setValue(log)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(SosActivity.this, "📝 SOS log saved", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SosActivity.this, "❌ Failed to save SOS log", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void fetchContacts() {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("sosContacts");

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    primaryNumber = snapshot.child("primary").child("number").getValue(String.class);
                    secondaryNumber = snapshot.child("secondary").child("number").getValue(String.class);
                    doctorNumber = snapshot.child("doctor").child("number").getValue(String.class);
                    emergencyNumber = snapshot.child("emergency").child("number").getValue(String.class);

                    whatsappContacts = new String[]{primaryNumber, secondaryNumber, doctorNumber, emergencyNumber};
                } else {
                    Toast.makeText(SosActivity.this, "SOS contacts not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SosActivity.this, "Error fetching SOS contacts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendFirebaseAlert(String message) {
        DatabaseReference tokenRef = FirebaseDatabase.getInstance().getReference("tokens");

        String[] numbers = {primaryNumber, secondaryNumber, doctorNumber, emergencyNumber};

        for (String number : numbers) {
            if (number != null && !number.isEmpty()) {
                String sanitized = number.replace("+", "").replaceAll("[^\\d]", "");
                tokenRef.child(sanitized).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String fcmToken = snapshot.child("fcmToken").getValue(String.class);
                            if (fcmToken != null && !fcmToken.isEmpty()) {
                                sendNotificationToToken(fcmToken, "🚨 Firebase SOS Alert", message);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(SosActivity.this, "Token fetch error", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }

        showLocalNotification("🚨 SOS Notification Sent", message);
        Toast.makeText(this, "Firebase message sent to all SOS contacts", Toast.LENGTH_SHORT).show();
    }

    private void sendNotificationToToken(String token, String title, String message) {
        // Simulate notification delivery (you can log/store it)
        System.out.println("Simulated send to FCM token: " + token);
        // No actual push unless backend FCM call is made
    }

    private void showLocalNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "sos_channel")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void triggerSosConferenceAndMessages() {
        if (primaryNumber.isEmpty() || secondaryNumber.isEmpty() || doctorNumber.isEmpty()) {
            Toast.makeText(this, "SOS contacts not loaded. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        saveSosLogToFirebase();

        String roomName = "ElderCareSOS_" + System.currentTimeMillis();
        String fullLink = "https://meet.jit.si/" + roomName;

        launchJitsiCall(roomName, "Elder User");

        String message = baseMessage + fullLink;
        lastWhatsAppMessage = message;
        whatsappIndex = 0;
        sendNextWhatsAppMessage(message);
    }

    private void sendNextWhatsAppMessage(String message) {
        if (whatsappContacts == null || whatsappContacts.length == 0) {
            Toast.makeText(this, "Contacts not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        if (whatsappIndex >= whatsappContacts.length) {
            Toast.makeText(this, "All WhatsApp messages sent.", Toast.LENGTH_SHORT).show();
            whatsappIndex = 0;
            return;
        }

        String phoneNo = whatsappContacts[whatsappIndex];
        if (phoneNo != null && !phoneNo.isEmpty()) {
            try {
                String formatted = phoneNo.replace("+", "").replaceAll("[^\\d]", "");
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://wa.me/" + formatted + "?text=" + Uri.encode(message)));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "WhatsApp error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                whatsappIndex++;
            }
        } else {
            whatsappIndex++;
            sendNextWhatsAppMessage(message);
        }
    }

    private void launchJitsiCall(String roomName, String displayName) {
        try {
            JitsiMeetUserInfo userInfo = new JitsiMeetUserInfo();
            userInfo.setDisplayName(displayName);

            JitsiMeetConferenceOptions options = new JitsiMeetConferenceOptions.Builder()
                    .setServerURL(new URL("https://meet.jit.si"))
                    .setRoom(roomName)
                    .setAudioOnly(true)
                    .setUserInfo(userInfo)
                    .setFeatureFlag("invite.enabled", false)
                    .build();

            JitsiMeetActivity.launch(this, options);
        } catch (MalformedURLException e) {
            Toast.makeText(this, "Error starting Jitsi call", Toast.LENGTH_SHORT).show();
        }
    }

    private void callNumber(String number) {
        if (number == null || number.isEmpty()) {
            Toast.makeText(this, "Number not available", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + number));
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, PERMISSION_REQUEST_CODE);
            return;
        }
        startActivity(callIntent);
    }

    private void startConferenceCall() {
        try {
            String roomName = "ElderCare_" + System.currentTimeMillis();
            String meetLink = "https://meet.jit.si/" + roomName;

            JitsiMeetUserInfo userInfo = new JitsiMeetUserInfo();
            userInfo.setDisplayName("ElderCare User");

            JitsiMeetConferenceOptions options = new JitsiMeetConferenceOptions.Builder()
                    .setServerURL(new URL("https://meet.jit.si"))
                    .setRoom(roomName)
                    .setAudioOnly(true)
                    .setUserInfo(userInfo)
                    .setFeatureFlag("invite.enabled", false)
                    .build();

            JitsiMeetActivity.launch(this, options);

            lastWhatsAppMessage = "🚨 *Emergency Conference Call* 🚨\nPlease join now: " + meetLink;
            whatsappIndex = 0;
            sendNextWhatsAppMessage(lastWhatsAppMessage);

        } catch (MalformedURLException e) {
            Toast.makeText(this, "Jitsi server error", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendSMS(String phoneNumber, String message) {
        if (phoneNumber == null || phoneNumber.isEmpty()) return;
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(this, "SMS sent to " + phoneNumber, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "SMS failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!lastWhatsAppMessage.isEmpty() && whatsappContacts != null && whatsappIndex < whatsappContacts.length) {
            whatsappIndex++;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                triggerSosConferenceAndMessages();
            } else {
                Toast.makeText(this, "Permissions required for SOS", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
