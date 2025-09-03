package com.example.eldercarecompanion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DoctorListAdapter extends RecyclerView.Adapter<DoctorListAdapter.ViewHolder> {

    List<String> phones;
    OnDoctorClickListener listener;

    interface OnDoctorClickListener {
        void onClick(String phone);
    }

    public DoctorListAdapter(List<String> phones, OnDoctorClickListener listener) {
        this.phones = phones;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String phone = phones.get(position);
        holder.tvPhone.setText("Doctor Phone: " + phone);
        holder.itemView.setOnClickListener(v -> listener.onClick(phone));
    }

    @Override
    public int getItemCount() {
        return phones.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPhone;
        ViewHolder(View itemView) {
            super(itemView);
            tvPhone = itemView.findViewById(android.R.id.text1);
        }
    }
}

