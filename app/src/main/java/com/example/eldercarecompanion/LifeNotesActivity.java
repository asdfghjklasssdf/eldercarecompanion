package com.example.eldercarecompanion;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import java.util.*;

public class LifeNotesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<LifeNote> notesList;
    private NotesAdapter adapter;
    private String Phone;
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
        setContentView(R.layout.activity_notes);

        recyclerView = findViewById(R.id.recyclerViewNotes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        notesList = new ArrayList<>();
        adapter = new NotesAdapter(notesList, this::deleteNote);
        recyclerView.setAdapter(adapter);

        Phone = getIntent().getStringExtra("phoneNumber");

        if (Phone == null || Phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if no phone is provided
            return;
        }


        fetchNotes();

        FloatingActionButton fab = findViewById(R.id.fabAddNote);
        fab.setOnClickListener(v -> showAddNoteDialog());
    }

    private void showAddNoteDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_note, null);
        EditText title = view.findViewById(R.id.edtNoteTitle);
        EditText content = view.findViewById(R.id.edtNoteContent);

        new AlertDialog.Builder(this)
                .setTitle("Add Note")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String t = title.getText().toString().trim();
                    String c = content.getText().toString().trim();

                    if (!t.isEmpty() && !c.isEmpty()) {
                        saveNote(t, c);
                    } else {
                        Toast.makeText(this, "Both fields required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveNote(String title, String content) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username").child(Phone).child("lifeNotes");

        String id = ref.push().getKey(); // Generate unique key
        LifeNote note = new LifeNote(id, title, content, System.currentTimeMillis());

        if (id != null) {
            ref.child(id).setValue(note)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show();
                        fetchNotes(); // Refresh list
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private void fetchNotes() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username").child(Phone).child("lifeNotes");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notesList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    LifeNote note = ds.getValue(LifeNote.class);
                    if (note != null) notesList.add(note);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LifeNotesActivity.this, "Error fetching notes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteNote(String noteId) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("username").child(Phone).child("lifeNotes").child(noteId);

        ref.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                    fetchNotes(); // Refresh list
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
