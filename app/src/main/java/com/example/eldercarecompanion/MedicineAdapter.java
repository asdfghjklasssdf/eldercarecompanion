package com.example.eldercarecompanion;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedViewHolder> {

    private List<MedicineReminder> list;
    private Context context;
    private String Phone; // User's phone number

    public MedicineAdapter(List<MedicineReminder> list, Context context, String phone) {
        this.list = list;
        this.context = context;
        this.Phone = phone;

        if (this.Phone == null || this.Phone.isEmpty()) {
            Toast.makeText(context, "User phone number is missing", Toast.LENGTH_LONG).show();
        }
    }

    @NonNull
    @Override
    public MedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new MedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedViewHolder holder, int position) {
        MedicineReminder reminder = list.get(position);

        // Get selected language
        SharedPreferences prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        // Original English texts
        String originalTitle = reminder.medicineName + " (" + reminder.form + ")";
        String originalSubtitle = "Time: " + reminder.time + " | Days: " + reminder.numberOfDays;

        // Translate title
        TranslationHelper.translateText(originalTitle, langCode, translated -> {
            holder.title.setText(translated);
        });

        // Translate subtitle
        TranslationHelper.translateText(originalSubtitle, langCode, translated -> {
            holder.subtitle.setText(translated);
        });

        holder.itemView.setOnClickListener(v -> showOptionsDialog(reminder));
    }

    private void showOptionsDialog(MedicineReminder reminder) {
        String[] options = {"Edit", "Delete"}; // Optional: make this translatable too
        new AlertDialog.Builder(context)
                .setTitle("Choose an action")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(context, MedicineReminderActivity.class);
                        intent.putExtra("reminderId", reminder.id);
                        context.startActivity(intent);
                    } else {
                        deleteReminder(reminder);
                    }
                })
                .show();
    }

    private void deleteReminder(MedicineReminder reminder) {
        FirebaseDatabase.getInstance()
                .getReference("username")
                .child(Phone)
                .child("medicineReminders")
                .child(reminder.id)
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    cancelAlarm(reminder);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void cancelAlarm(MedicineReminder reminder) {
        android.app.AlarmManager alarmManager = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        android.content.Intent intent = new android.content.Intent(context, AlarmReceiver.class);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(context, reminder.id.hashCode(), intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class MedViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;

        public MedViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
