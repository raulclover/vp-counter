package com.example.vpCounter.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vpCounter.R;
import com.example.vpCounter.ui.PlayerColorUtil;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.ViewHolder> {

    public interface OnRemoveListener {
        void onRemove(int index);
    }

    private List<String> players = new ArrayList<>();
    private final OnRemoveListener listener;

    public PlayerAdapter(OnRemoveListener listener) {
        this.listener = listener;
    }

    public void updateList(List<String> newList) {
        players = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String name = players.get(position);
        holder.number.setText(String.valueOf(position + 1));
        holder.number.getBackground().setTint(PlayerColorUtil.getColor(position));
        holder.name.setText(name);
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) listener.onRemove(pos);
        });
    }

    @Override
    public int getItemCount() { return players.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView number, name;
        ImageButton btnDelete;
        ViewHolder(View v) {
            super(v);
            number = v.findViewById(R.id.tv_number);
            name = v.findViewById(R.id.tv_name);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
