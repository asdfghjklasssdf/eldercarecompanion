package com.example.eldercarecompanion;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    public interface NoteDeleteListener {
        void onDelete(String noteId);
    }

    private final List<LifeNote> list;
    private final NoteDeleteListener listener;

    public NotesAdapter(List<LifeNote> list, NoteDeleteListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        LifeNote note = list.get(position);

        // Display original text first
        holder.title.setText(note.title);
        holder.subtitle.setText(note.content);

        // Get preferred language from SharedPreferences
        String langCode = holder.itemView.getContext()
                .getSharedPreferences("Settings", Context.MODE_PRIVATE)
                .getString("App_Lang", "en");

        // Translate title
        TranslationHelper.translateText(note.title, langCode, translated -> {
            holder.title.setText(translated);
        });

        // Translate content
        TranslationHelper.translateText(note.content, langCode, translated -> {
            holder.subtitle.setText(translated);
        });

        holder.itemView.setOnLongClickListener(v -> {
            listener.onDelete(note.id);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
