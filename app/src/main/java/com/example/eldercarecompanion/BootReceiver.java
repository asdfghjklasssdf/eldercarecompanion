package com.example.eldercarecompanion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED)) {
            String userPhone = "1234567890"; // Replace with actual login logic

            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("username")
                    .child(userPhone)
                    .child("caregiverReminders");

            ref.get().addOnSuccessListener(snapshot -> {
                for (DataSnapshot ds : snapshot.getChildren()) {
                    CaregiverReminder reminder = ds.getValue(CaregiverReminder.class);
                    if (reminder != null && reminder.isEnabled()) {
                        CaregiverAlarmUtils.setAlarm(context, reminder);
                    }
                }
            });
        }
    }
}
