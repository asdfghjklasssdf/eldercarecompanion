package com.example.eldercarecompanion;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.squareup.picasso.Picasso;

import java.util.*;

public class ChatActivity extends AppCompatActivity {

    private static final int IMAGE_PICK_CODE = 101;
    EditText messageInput;
    Button sendBtn, imageBtn;
    RecyclerView recyclerView;
    Uri imageUri = null;
    String phone;

    DatabaseReference messagesRef;
    ArrayList<Message> messageList;
    MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messageInput = findViewById(R.id.messageInput);
        sendBtn = findViewById(R.id.sendBtn);
        imageBtn = findViewById(R.id.imageBtn);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        phone = getIntent().getStringExtra("phoneNumber");
        if (phone == null || phone.isEmpty()) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        messagesRef = FirebaseDatabase.getInstance().getReference("Messages");

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(this, messageList, phone);
        recyclerView.setAdapter(adapter);

        sendBtn.setOnClickListener(v -> sendMessage());
        imageBtn.setOnClickListener(v -> pickImage());

        loadMessages();
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
        }
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty() && imageUri == null) return;

        DatabaseReference newMsgRef = messagesRef.push();
        String msgId = newMsgRef.getKey();

        Map<String, Object> msg = new HashMap<>();
        msg.put("text", text);
        msg.put("senderPhone", phone);
        msg.put("timestamp", System.currentTimeMillis());

        if (imageUri != null) {
            msg.put("imageUri", imageUri.toString());
            imageUri = null;
        }

        newMsgRef.setValue(msg);
        messageInput.setText("");
    }

    private void loadMessages() {
        messagesRef.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Message msg = ds.getValue(Message.class);
                    if (msg != null) {
                        msg.messageId = ds.getKey(); // 🔥 Set messageId here
                        messageList.add(msg);
                    }
                }
                adapter.notifyDataSetChanged();
                recyclerView.scrollToPosition(messageList.size() - 1);
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });
    }
}
