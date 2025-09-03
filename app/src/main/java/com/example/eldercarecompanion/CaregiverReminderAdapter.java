package com.example.eldercarecompanion;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class CaregiverReminderAdapter extends RecyclerView.Adapter<CaregiverReminderAdapter.ViewHolder> {
    private List<CaregiverReminder> reminders;

    public CaregiverReminderAdapter(List<CaregiverReminder> reminders) {
        this.reminders = reminders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CaregiverReminder r = reminders.get(position);
        holder.title.setText(r.task);
        holder.subtitle.setText("Time: " + r.time + " | Enabled: " + r.enabled);
    }

    @Override
    public int getItemCount() {
        return reminders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;

        ViewHolder(View view) {
            super(view);
            title = view.findViewById(android.R.id.text1);
            subtitle = view.findViewById(android.R.id.text2);
        }
    }
}
