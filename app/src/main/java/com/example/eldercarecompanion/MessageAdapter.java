package com.example.eldercarecompanion;

import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    Context context;
    ArrayList<Message> messages;
    String currentPhone;

    public MessageAdapter(Context context, ArrayList<Message> messages, String currentPhone) {
        this.context = context;
        this.messages = messages;
        this.currentPhone = currentPhone;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message msg = messages.get(position);

        if (msg.text != null && !msg.text.isEmpty()) {
            holder.textView.setText(msg.text);
            holder.textView.setVisibility(View.VISIBLE);
        } else {
            holder.textView.setVisibility(View.GONE);
        }

        if (msg.imageUri != null && !msg.imageUri.isEmpty()) {
            holder.imageView.setVisibility(View.VISIBLE);
            Picasso.get().load(Uri.parse(msg.imageUri)).into(holder.imageView);
        } else {
            holder.imageView.setVisibility(View.GONE);
        }

        holder.senderText.setText(msg.senderPhone.equals(currentPhone) ? "You" : msg.senderPhone);

        // === LIKE BUTTON ===
        DatabaseReference likeRef = FirebaseDatabase.getInstance().getReference("Messages")
                .child(msg.messageId).child("likes").child(currentPhone);

        holder.likeBtn.setOnClickListener(v -> {
            likeRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        likeRef.removeValue(); // Unlike
                    } else {
                        likeRef.setValue(true); // Like
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });
        });

        DatabaseReference likeCountRef = FirebaseDatabase.getInstance().getReference("Messages")
                .child(msg.messageId).child("likes");

        likeCountRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long count = snapshot.getChildrenCount();
                holder.likeCount.setText(count + " likes");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        // === COMMENT BUTTON ===
        holder.commentBtn.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Add Comment");

            final EditText input = new EditText(context);
            input.setHint("Type your comment...");
            builder.setView(input);

            builder.setPositiveButton("Post", (dialog, which) -> {
                String commentText = input.getText().toString().trim();
                if (!commentText.isEmpty()) {
                    DatabaseReference commentRef = FirebaseDatabase.getInstance().getReference("Messages")
                            .child(msg.messageId).child("comments").push();

                    Comment comment = new Comment(commentText, currentPhone, System.currentTimeMillis());
                    commentRef.setValue(comment);
                }
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView textView, senderText, likeCount;
        ImageView imageView;
        Button likeBtn, commentBtn;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.msgText);
            senderText = itemView.findViewById(R.id.senderText);
            imageView = itemView.findViewById(R.id.msgImage);
            likeBtn = itemView.findViewById(R.id.likeBtn);
            commentBtn = itemView.findViewById(R.id.commentBtn);
            likeCount = itemView.findViewById(R.id.likeCount);
        }
    }
}
