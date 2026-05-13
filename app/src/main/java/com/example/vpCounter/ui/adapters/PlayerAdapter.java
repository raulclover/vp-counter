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

    public interface OnColorClickListener {
        void onColorClick(int index);
    }

    private List<String> players = new ArrayList<>();
    private List<Integer> colorIndices = new ArrayList<>();
    private final OnRemoveListener removeListener;
    private final OnColorClickListener colorListener;

    public PlayerAdapter(OnRemoveListener removeListener, OnColorClickListener colorListener) {
        this.removeListener = removeListener;
        this.colorListener = colorListener;
    }

    public void updateList(List<String> newList, List<Integer> newColorIndices) {
        players = new ArrayList<>(newList);
        colorIndices = new ArrayList<>(newColorIndices);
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
        holder.number.setText(String.format("%02d", position + 1));
        int colorIdx = position < colorIndices.size() ? colorIndices.get(position) : position;
        int color = PlayerColorUtil.getColor(holder.itemView.getContext(), colorIdx);
        holder.colorDot.getBackground().setTint(color);
        holder.name.setText(name);

        holder.colorDot.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) colorListener.onColorClick(pos);
        });

        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) removeListener.onRemove(pos);
        });
    }

    @Override
    public int getItemCount() { return players.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView number, name;
        View colorDot;
        ImageButton btnDelete;

        ViewHolder(View v) {
            super(v);
            number = v.findViewById(R.id.tv_number);
            colorDot = v.findViewById(R.id.view_color_dot);
            name = v.findViewById(R.id.tv_name);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
