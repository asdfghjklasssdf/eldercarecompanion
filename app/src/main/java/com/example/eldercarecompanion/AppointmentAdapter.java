package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private final List<Appointment> appointmentList;

    public AppointmentAdapter(List<Appointment> appointmentList) {
        this.appointmentList = appointmentList;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appt = appointmentList.get(position);
        translateAndSet(holder.tvDoctor, "Doctor: " + appt.doctor);
        translateAndSet(holder.tvDateTime, "Date/Time: " + appt.date + " " + appt.time);
        translateAndSet(holder.tvPhone, "Phone: " + appt.phone);
        translateAndSet(holder.tvLocation, "Location: " + appt.location);
        translateAndSet(holder.tvNotes, "Notes: " + appt.notes);
        translateAndSet(holder.tvReminder, "Reminder: " + (appt.reminder ? "On" : "Off"));

    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {

        TextView tvDoctor, tvDateTime, tvPhone, tvLocation, tvNotes, tvReminder;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDoctor = itemView.findViewById(R.id.tvDoctor);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            tvReminder = itemView.findViewById(R.id.tvReminder);
        }
    }
    private void translateAndSet(TextView textView, String originalText) {
        SharedPreferences prefs = textView.getContext().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String langCode = prefs.getString("App_Lang", "en");

        TranslationHelper.translateText(originalText, langCode, translated -> {
            textView.setText(translated);
        });
    }

}
