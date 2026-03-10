package com.appsilencer.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appsilencer.app.R;

import java.util.List;

public class SilencedNumberAdapter extends RecyclerView.Adapter<SilencedNumberAdapter.ViewHolder> {

    public interface OnRemoveListener {
        void onRemove(String number);
    }

    private List<String> numbers;
    private final OnRemoveListener listener;

    public SilencedNumberAdapter(List<String> numbers, OnRemoveListener listener) {
        this.numbers = numbers;
        this.listener = listener;
    }

    public void updateList(List<String> newNumbers) {
        this.numbers = newNumbers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_silenced_number, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String number = numbers.get(position);
        holder.tvNumber.setText(number);
        holder.btnRemove.setOnClickListener(v -> listener.onRemove(number));
    }

    @Override
    public int getItemCount() {
        return numbers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber;
        ImageButton btnRemove;

        ViewHolder(View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tv_number);
            btnRemove = itemView.findViewById(R.id.btn_remove);
        }
    }
}
